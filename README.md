# ExPDA patches

[Morphe](https://morphe.software) patches that harden **ProPDA** (a ForPDA fork, `ru.forpdateam.forpda.parallel`) against the data collection and remote control found in its release APK. Compatible with Morphe; not affiliated with or authored by the Morphe project.

**Tested target:** ProPDA 4.9.3 (version code 409030) from github.com/lenox108/ProPDA. Other versions are untested.

## Patches

| Patch | Default | What it does |
|---|---|---|
| Disable crash report upload | on | The app builds a crash report with the nickname, device model, Android version and integrity data and posts it to a URL taken from remotely synced rules. This stops the upload. Reports stay on the device. |
| Disable remote rules sync | on | The app downloads signed "rules" from the developer (allow list, mode, minimum version, crash relay URL, tags, ...). This stops the download. **Experimental:** what the app does with no rules was not verified on a device. |
| Harden manifest | on | `allowBackup=false`, `usesCleartextTraffic=false`, removes launcher-badge permissions of five vendors and the leftover RuStore metrics job service. |
| Remove ProPDA notices from QMS | on | Hides the "ProPDA" row on top of the QMS dialog list (a chat with the developer) and answers every request to the developer's notices server locally with an error, so nothing is sent: no chat, unread checks, attachments or notifications. |
| Disable Google and Huawei push | on | No push-token request to Google Play services, FCM/Huawei receivers disabled. The sender of those pushes is 4PDA's server, so UnifiedPush is not possible; notifications then use the instant channel and the background check. |
| Disable third-party channel provisioning | on | Stops the download of fallback hosts for the 4PDA instant channel from a third party's gist (it could redirect the channel and its login key). |
| Disable update check | off | Stops the GitHub releases lookup. A patched app has another signing key, so upstream releases cannot be installed over it. |

## What these patches do not cover (yet)

Found in the APK but not patched: the `pro_license` / purchase code. Its paid features (offline reading, push, instant-channel extras) are left locked on purpose, these patches do not bypass the author's key check. The local tamper check (signature, root, Xposed flags) still runs, its results are no longer sent anywhere. The server the crash relay URL points to is not stored in the APK, so it is unknown.
Analysis was static, only on the APK. Nothing was tested on a device.

## Build

```
./gradlew :patches:buildAndroid
```
The patches file is written to `patches/build/libs/`. Add it to Morphe Manager or Morphe CLI as a local patches file.

## Licence

GPLv3 with the additional terms of the Morphe patches template, see `LICENSE` and `NOTICE`.
