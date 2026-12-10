# Android phone runtime E2E evidence

Screenshots for nuphos/nuphos#6431, #6432 and #6434. Pixel 8 (Android 16), debug build
with `PhoneRuntime.ENABLED = true` set locally (not committed), signed in to a local
non-production backend with a test account and test data. Status bar in demo mode.

## Final heads: #6431 3c86f84e and #6434 6f57d756

Taken on a local merge of these two heads, from a fresh install.

| File | State |
| --- | --- |
| 01-off-unregistered.png | Fresh install, phone not registered yet: phone group shows Off and "Use this phone" |
| 08a-connecting-before-recovery.png | Started while the backend was unreachable: Connecting, with Stop |
| 08-recovered-online.png | Backend reachable again: back to Online about 27 seconds later, Codex row signed out |

## Codex on the CI bundle for #6431 3c86f84e

Debug APK built with the `android-phone-bundle` artifact of the "Android runtime
executables" run on 3c86f84e (bundle sha256
`1d420c96cbbf94bfaa06a9aac08fb85abfdf86ac913fc9ec84ec0e2d9d7b6934`) and the pinned
runtime executables. Fresh install of a separate test package.

| File | State |
| --- | --- |
| 10-codex-signed-out.png | Runtime Online, Codex row "Signed out" before sign-in |
| 11-codex-signed-in.png | After signing in through the runtime's Codex sign-in sheet: the row no longer says Signed out |
| 12-codex-turn-shell.png | Codex turns on the phone runtime that ran shell commands. The second prompt "Run uname -m and echo e2e6431" returned `aarch64` and `e2e6431`. The first prompt lost characters while typing over adb, and Codex still ran `date` and `echo` |

The sign-in sheet itself is not captured because the screenshot comes out blank. The
Codex sign-in was removed from the device by uninstalling the test package afterwards.

## Earlier head: #6434 fb4a0af with #6431 merged locally

| File | State |
| --- | --- |
| 04-running.png | Started: registered device group with the phone icon, Online, "sign in to Codex below", no duplicate group |
| 05-stopped.png | Stopped again: the registered group shows Off with "Use this phone" |
| 06-offline-retrying.png | Backend unreachable at start: Connecting (retrying), foreground service kept |
| 07-offline-still-connecting.png | About 2.5 minutes later: still Connecting, not Couldn't start |

The previous 08 was byte-identical to 04. Both showed the same Online state and the demo
mode clock is fixed, so the recovered screen rendered exactly like the first start. 08 is
now retaken on the final heads after a real Connecting to Online recovery (08a shows the
Connecting state just before it).

The other "Nuphos · Pixel 8" rows are stale registrations from earlier test installs on
the same backend.

This branch only holds evidence. It is not a PR branch.
