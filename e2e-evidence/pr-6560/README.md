# nuphos/nuphos#6560 E2E evidence

Head: eb22d694f1a8d295d10ea03057c7fba5ca7083d4. Physical Android 16 phone, debug builds with a separate
application id suffix, talking only to a local backend (http://127.0.0.1:3000 over adb reverse).

| File | Build | What it shows |
|---|---|---|
| 01-on-entry-light.png | debug, -PnuphosRuntimeExecutables=true | Entry shown before enabling: "This phone · Off", "Use this phone" |
| 02-on-online-light.png | same | Enabled: "This phone · Online · sign in to Codex below" |
| 03-on-online-dark.png | same | Same, dark theme |
| 04-on-off-dark.png | same | Stopped again: "This phone · Off", "Use this phone" |
| 05-on-off-light.png | same | Same, light theme |
| 06-off-no-entry-light.png | debug, without the property | Fresh install, new account: no phone entry, "No runtimes" |
| 07-off-no-entry-dark.png | same | Same, dark theme |

The UI is in Traditional Chinese (device locale). No visual change from the screens approved in #6553.
