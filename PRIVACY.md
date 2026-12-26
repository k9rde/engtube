# EngTube Privacy Policy

**Last updated:** December 25, 2026

EngTube is an unofficial, open-source Android client derived from MeeTube,
NewTube, and SmartTube. Its package ID is `io.github.k9rde.engtube`. EngTube is
not affiliated with Google, YouTube, or the upstream projects.

This policy describes the EngTube build and its optional features. Network
requests to third-party services expose your IP address to those services.

## 1. Data collected by EngTube

EngTube has no account service or analytics backend of its own. The app does not
include advertising, analytics, crash-reporting, or telemetry SDKs. Authentication
tokens and app settings are stored on your device. Android cloud backup and
device-to-device transfer exclude the sign-in tokens.

## 2. YouTube and Google

- You can use EngTube without signing in. Optional sign-in uses Google's device
  authorization flow; your password is entered on Google's page, not in EngTube.
- Video, search, account, and music requests go from your device to YouTube or
  Google. Their services are governed by Google's and YouTube's own policies.
- The optional **Ask about this video** feature uses a Gemini API key you provide.
  When you ask a question, EngTube sends the video's title and description plus
  its transcript, or the YouTube video link when captions are unavailable, to
  Google's Gemini API. Google receives the request and the API key.

## 3. Optional community and translation services

When enabled, these features send video identifiers to retrieve community data:

- SponsorBlock (`sponsor.ajay.app`) for segment timestamps.
- DeArrow (`sponsor.ajay.app` and `dearrow-thumb.ajay.app`) for titles and thumbnails.
- Return YouTube Dislike (`returnyoutubedislikeapi.com`) for estimated dislike counts.

The optional voice-translation feature contacts Yandex Browser's translation
service (`api.browser.yandex.ru`). It sends the video URL and, when requested,
audio chunks from the video so Yandex can prepare a dubbed track. Yandex's own
privacy terms apply.

## 4. Watching together

Party sessions use the existing MeeTube relay at
`party.meetubeapp.workers.dev`, which is operated by the upstream project, not
by EngTube. When you start or join a party, the relay receives the party name,
the video's or song's ID/title/artist, playback position, speed, and play state.
Other party members can see this information. The relay also receives your IP
address to provide the connection and limit abuse. No EngTube account token is
sent to the relay. Its retention and deletion are controlled by its operator.

## 5. Updates and optional downloads

EngTube's in-app update checker uses the EngTube GitHub Releases feed. Optional
add-ons or feature assets may also be downloaded from their configured GitHub
release or source URLs. Those requests expose your IP address to GitHub; the
destination and downloaded item depend on the feature you choose.

## 6. No advertising or payments

EngTube does not show ads, use in-app purchases, or ask for donations in this
build. There is no profiling or analytics.

## 7. Contact

For EngTube-specific questions, use the project repository at
`https://github.com/k9rde/engtube`. EngTube retains the applicable upstream
copyright and license notices; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
