# Android phone runtime E2E evidence

Screenshots for nuphos/nuphos#6432 and #6434. Pixel 8 (Android 16), debug build with
`PhoneRuntime.ENABLED = true` set locally (not committed), signed in to a local backend
with a test account and test data. Base: #6434 head fb4a0af with #6431 merged locally.
Status bar in demo mode.

| File | State |
| --- | --- |
| 01-off-unregistered.png | Phone not registered yet: phone group shows Off and "Use this phone" |
| 04-running.png | Started: registered device group with the phone icon, Online, "sign in to Codex below", no duplicate group |
| 05-stopped.png | Stopped again: the registered group shows Off with "Use this phone" |
| 06-offline-retrying.png | Backend unreachable at start: Connecting (retrying), foreground service kept |
| 07-offline-still-connecting.png | About 2.5 minutes later: still Connecting, not Couldn't start |
| 08-recovered-online.png | Backend reachable again: back to Online within about 20 seconds |

This branch only holds evidence. It is not a PR branch.
