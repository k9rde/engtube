package com.newtube.mobile.ui.common;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import com.liskovsoft.smartyoutubetv2.tv.R;

/** EngTube's launcher alias and the matching brand mark used in the app, widgets and notifications. */
public final class AppIcon {
    /**
     * The single enabled launcher alias.
     */
    public static final String DEFAULT = "Default";
    private static final String[] ICONS = {DEFAULT};
    // Per alias: launcher icon and brand-pill mark.
    private static final int[] LAUNCHERS = {R.drawable.ic_engtube_launcher};
    private static final int[] MARKS = {R.drawable.ic_engtube_mark};
    /**
     * The launcher no longer exposes selectable icon backgrounds.
     */
    public static final String[] BACKGROUNDS = {""};
    private static final int PLAIN = 1;
    private static final String[] ALIASES = new String[ICONS.length + PLAIN * (BACKGROUNDS.length - 1)];
    static {
        int n = 0;
        for (String icon : ICONS) {
            ALIASES[n++] = icon;
        }
        for (int i = 0; i < PLAIN; i++) {
            for (int b = 1; b < BACKGROUNDS.length; b++) {
                ALIASES[n++] = ICONS[i] + BACKGROUNDS[b];
            }
        }
    }
    private static final String PREFIX = "com.newtube.mobile.icon.";
    private static final String PREFS = "engtube_app_icon";
    private static final String KEY_PENDING = "pending";
    private static final String KEY_BACKGROUND = "background";
    /** Long enough for the relaunch to replace the old task's root before its alias goes. */
    private static final long DISABLE_DELAY_MS = 1_000;

    private AppIcon() {
    }

    /** The enabled launcher alias. */
    public static String current(Context context) {
        return base(currentAlias(context));
    }

    private static String currentAlias(Context context) {
        String pending = prefs(context).getString(KEY_PENDING, null);
        return pending != null ? pending : enabled(context);
    }

    /** A stored background value, normalized to the only supported choice. */
    public static String background(Context context) {
        String background = prefs(context).getString(KEY_BACKGROUND, "");
        return java.util.Arrays.asList(BACKGROUNDS).contains(background) ? background : "";
    }

    public static void setBackground(Context context, String background) {
        if (!java.util.Arrays.asList(BACKGROUNDS).contains(background)) {
            background = "";
        }
        prefs(context).edit().putString(KEY_BACKGROUND, background).apply();
        setAlias(context, alias(current(context), background));
    }

    /** False for the full-picture icons, which have no background to change. */
    public static boolean hasBackground(Context context) {
        return index(current(context)) < PLAIN;
    }

    /** The picked icon as a launcher (adaptive) icon. */
    @DrawableRes
    public static int launcherIcon(Context context) {
        String alias = currentAlias(context);
        String bg = alias.substring(base(alias).length());
        int base = launcherIcon(base(alias));
        if (bg.isEmpty()) {
            return base;
        }
        Context app = context.getApplicationContext();
        return app.getResources().getIdentifier(app.getResources().getResourceEntryName(base) + "_"
                + bg.toLowerCase(java.util.Locale.ROOT), "mipmap", app.getPackageName());
    }

    @DrawableRes
    public static int launcherIcon(String icon) {
        return LAUNCHERS[index(icon)];
    }

    /** The picked icon's mark: the logo alone, without the launcher icon's square (widgets). */
    @DrawableRes
    public static int mark(Context context) {
        return MARKS[index(current(context))];
    }

    /**
     * The picked icon's mark, no background, as a notification's small icon. Stock Android draws its
     * outline in one colour; phones that draw small icons in colour show the mark itself.
     */
    public static androidx.core.graphics.drawable.IconCompat notificationIcon(Context context) {
        return androidx.core.graphics.drawable.IconCompat.createWithBitmap(android.graphics.BitmapFactory
                .decodeResource(context.getApplicationContext().getResources(), mark(context)));
    }

    /** Puts the picked icon in {@code view}: its mark ({@code mark}, the brand pill) or the launcher icon. */
    public static void show(ImageView view, boolean mark) {
        int i = index(current(view.getContext()));
        view.setImageResource(mark ? MARKS[i] : launcherIcon(view.getContext()));
    }

    public static void set(Context context, String icon) {
        setAlias(context, alias(exists(icon) ? icon : DEFAULT, background(context)));
    }

    private static void setAlias(Context context, String icon) {
        if (icon.equals(currentAlias(context))) {
            return;
        }
        String pending = icon.equals(enabled(context)) ? null : icon;
        prefs(context).edit().putString(KEY_PENDING, pending).apply();
        if (context instanceof Activity) {
            syncTask((Activity) context);
        }
        if (pending != null && context instanceof Activity) {
            MobileSnackbar.show(context, context.getString(R.string.mobile_app_icon_pending),
                    context.getString(R.string.mobile_settings_restart), () -> restart((Activity) context));
        }
    }

    /**
     * Reopens the app through the picked alias and then disables the others. The relaunch must be
     * a NEW task rooted at the new alias: a task cleared and reused (CLEAR_TASK) keeps the old
     * alias as its origin, and the disable then closes it ("disabled-package").
     */
    public static void restart(Activity context) {
        String icon = prefs(context).getString(KEY_PENDING, null);
        if (icon == null) {
            return;
        }
        prefs(context).edit().remove(KEY_PENDING).apply();
        sEnabled = icon;
        PackageManager pm = context.getPackageManager();
        pm.setComponentEnabledSetting(component(context, icon),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        context.startActivity(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(component(context, icon))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
        context.finishAndRemoveTask();
        Context app = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).postDelayed(() -> disableOthers(app, icon), DISABLE_DELAY_MS);
    }

    /** Enables the picked alias first, then disables the other, so a launcher entry always exists. */
    public static void applyPending(Context context) {
        String icon = prefs(context).getString(KEY_PENDING, null);
        if (icon == null) {
            syncCar(context, enabled(context)); // an icon picked before the car followed it
            return;
        }
        prefs(context).edit().remove(KEY_PENDING).apply();
        sEnabled = icon;
        context.getPackageManager().setComponentEnabledSetting(component(context, icon),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        disableOthers(context, icon);
    }

    private static void disableOthers(Context context, String icon) {
        PackageManager pm = context.getPackageManager();
        for (String other : ALIASES) {
            if (!other.equals(icon)) {
                pm.setComponentEnabledSetting(component(context, other),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            }
        }
        syncCar(context, icon);
    }

    /**
     * Android Auto shows the car service's own icon (stmobile AndroidManifest, CarMediaService.*), so
     * the service copy with the picked icon is enabled and the rest disabled. The default icon keeps
     * MeeTune's; the car shows a full-colour icon without the picked background.
     */
    private static void syncCar(Context context, String alias) {
        int pick = index(base(alias));
        PackageManager pm = context.getPackageManager();
        int state = pm.getComponentEnabledSetting(car(context, pick));
        if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                || (pick == 0 && state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)) {
            return;
        }
        pm.setComponentEnabledSetting(car(context, pick),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        for (int i = 0; i < ICONS.length; i++) {
            if (i != pick) {
                pm.setComponentEnabledSetting(car(context, i),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            }
        }
    }

    private static ComponentName car(Context context, int icon) {
        String service = com.newtube.mobile.car.CarMediaService.class.getName();
        return new ComponentName(context.getPackageName(), icon == 0 ? service : service + "$" + ICONS[icon]);
    }

    /**
     * Recents and the task switcher show the picked icon. Without this they take the manifest's
     * application icon - the default one - for every task not started from the launcher alias.
     */
    @SuppressWarnings("deprecation")
    public static void syncTask(Activity activity) {
        if (Build.VERSION.SDK_INT >= 28) {
            activity.setTaskDescription(new ActivityManager.TaskDescription(null, launcherIcon(activity)));
        }
    }

    /** True for one of the built-in icons (an imported settings file names one). */
    public static boolean exists(String icon) {
        return java.util.Arrays.asList(ICONS).contains(icon);
    }

    /** {@code icon}'s place in ICONS; an unknown name (a pick from a later version) is the default. */
    private static int index(String icon) {
        for (int i = 0; i < ICONS.length; i++) {
            if (ICONS[i].equals(icon)) {
                return i;
            }
        }
        return 0;
    }

    /** {@code icon}'s alias on {@code background}; a full-picture icon has only its own. */
    private static String alias(String icon, String background) {
        return index(icon) < PLAIN && exists(icon) ? icon + background : icon;
    }

    /** The icon an alias shows, without its background suffix. */
    private static String base(String alias) {
        for (int b = 1; b < BACKGROUNDS.length; b++) {
            String rest = alias.endsWith(BACKGROUNDS[b])
                    ? alias.substring(0, alias.length() - BACKGROUNDS[b].length()) : null;
            if (rest != null && exists(rest)) {
                return rest;
            }
        }
        return alias;
    }

    /**
     * MEETUBE: the enabled alias, asked once per process. Each ask was a binder call per alias, ~200 ms
     * of the main thread in every activity's onCreate (the player's too, as a song opened).
     */
    private static volatile String sEnabled;

    private static String enabled(Context context) {
        if (sEnabled != null) {
            return sEnabled;
        }
        PackageManager pm = context.getPackageManager();
        for (String icon : ALIASES) {
            int state = pm.getComponentEnabledSetting(component(context, icon));
            if (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT ? DEFAULT.equals(icon)
                    : state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return sEnabled = icon;
            }
        }
        return sEnabled = DEFAULT;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static ComponentName component(Context context, String icon) {
        return new ComponentName(context.getPackageName(), PREFIX + icon);
    }
}
