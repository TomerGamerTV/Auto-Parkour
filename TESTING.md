# Testing

## 2026-12-23 - Minecraft 26.3

Platform: Linux x86_64, OpenJDK 27.0.1.1, Fabric Loader 0.20.1, Fabric API 0.170.0+26.3, Mod Menu 21.0.3, Cloth Config 26.3.172+fabric.

- `./gradlew build`: passed. The project has no unit tests.
- Client checks: 5 of 5 passed in a development client, using a temporary Fabric client game test that is not in the repository. SDL used its offscreen video driver.

| Check | Observed |
| --- | --- |
| Walk off a ledge with the mod on | Jumped, highest Y 101.25 from a floor at 100 |
| Press P | Mod turned off and message shown above the action bar message |
| Walk off a ledge with the mod off | No jump, highest Y 100.0 |
| Auto sprint on, walk forward | Player sprinted |
| Open the settings screen | Opened |

Not tested: the built jar in a normal launcher install, multiplayer, Windows and macOS.
