# Embedded Live TV

This Android library is compiled into M3 Home. It is not a separately installed app.
The launcher's Live tab opens its channel list, programme guide, search and favourites.
JioTV playback requires the user's own sign-in and entitlement; own M3U/Xtream playlists
can be used without JioTV sign-in. Authentication, channel fetching and playback retain
the upstream implementations.

Source: [F-e-n-y-x/JioTV-AndroidTV-](https://github.com/F-e-n-y-x/JioTV-AndroidTV-),
commit `98c7e83a519ad52248adeb2e2c1613d05a687795`.
The vendored code is Apache-2.0; see [LICENSE](LICENSE) and [NOTICE](NOTICE).
Bundled Anek font licences are in [third_party/fonts](third_party/fonts).

Changes in this fork:

- Shared Material 3 palette, system typography, shapes, tonal buttons, navigation pills,
  channel cards, settings switches, fields, dialogs and player panels.
- Private internal activity: no second app icon, launcher or Home declaration.
- Isolated `live_tv_settings` DataStore and logo cache; initialization is deferred until
  the user enters Live TV. LAN discovery stops when that screen stops.
- The standalone JTV updater, crash-upload initialization, boot receiver and standby
  watcher are not started. M3 Home owns its update and Home behavior.
- Entry routes from the launcher's Live tab are applied after sign-in/source setup.
- Colliding resource names are prefixed so they cannot replace M3 Home's label/icons.
- Debug builds include an offline component catalog; release/general builds do not.

Build from `launcher/` using JDK 17 or newer and Android SDK 37.1:

```powershell
.\gradlew.bat :app:assembleGeneral :app:testDebugUnitTest :live-tv:testDebugUnitTest
```

This feature adds Media3 and Compose, so the combined APK exceeds the original
lightweight launcher's upstream size budget. The upstream size gate is unchanged.
No credentials, device backups, generated APKs or signing keys belong in this module.

AGP 9.5.3's K2 lint analyzer crashes on the imported `MainScreen`; the root Gradle
properties select the alternate UAST analyzer. Lint checks remain enabled.
