# EngTube

An Android video and music client with a touch-first interface, background playback,
downloads, casting, and optional music features.

EngTube is a modified version of MeeTube, which builds on SmartTube and NewTube.
The original copyright notices and third-party attributions remain in the source.
EngTube-specific code and branding changes are Copyright (C) 2026 k9rde.

## Build

Requirements: JDK 17 and Android SDK 37. Clone with the pinned submodules:

```bash
git clone --recurse-submodules https://github.com/k9rde/engtube.git
cd engtube
./gradlew :mobile:assembleStmobileDebug
```

The app ID is `io.github.k9rde.engtube`. The debug APK is written under
`mobile/build/outputs/renamed_apks/stmobileDebug/`.

More detail is in [docs/BUILDING.md](docs/BUILDING.md). EngTube is licensed under
GPLv3; see [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
Because this is a GPLv3 derivative, redistributed source and builds must retain
the applicable license and attribution notices.

## Source acknowledgements

EngTube retains the SmartTube and NewTube source credits, along with notices for
the libraries and data services it uses. This rebrand does not transfer ownership
of their original code or assets to EngTube.
