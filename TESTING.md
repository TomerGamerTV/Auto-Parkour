# Testing

## 2026-12-23 - Minecraft 26.4.1

Platform: Linux x86_64, OpenJDK 27.0.1.1, Fabric Loader 0.20.1, Fabric API 0.170.1+26.4.1, Mod Menu 22.0.0-rc.3, Cloth Config 26.4.173+fabric.

- `./gradlew build`: passed. The project has no unit tests.
- Client checks: 5 of 5 passed in a development client, using a temporary Fabric client game test that is not in the repository. SDL used its offscreen video driver. The game was forced to OpenGL (`--graphicsBackend opengl`), because its default Vulkan backend cannot create a surface on the SDL offscreen driver. The mod has not been run on Vulkan.

| Check | Observed |
| --- | --- |
| Walk off a ledge with the mod on | Jumped, highest Y 101.25 from a floor at 100 |
| Press P | Mod turned off and message shown above the action bar message |
| Walk off a ledge with the mod off | No jump, highest Y 100.0 |
| Auto sprint on, walk forward | Player sprinted |
| Open the settings screen | Opened |

Not tested: the built jar in a normal launcher install, multiplayer, Windows and macOS.

## 2026-12-23 - Input check for FIX-002, Minecraft 26.4.1

Same setup as above, in a singleplayer world. A temporary test read the last input received by the integrated server on every server tick. All 18 checks passed.

- 10 automatic jumps, 5 walking and 5 sprinting, from different start positions: the server received the jump input on the same tick that the player rose.
- 5 automatic sprints: the server received the sprint input on the same tick that sprinting started.
- With the mod off there was no automatic jump, and holding space repeated jumps.
- The settings screen opened.

The previous 26.3 code failed all 15 input checks. Not tested on a multiplayer server or with an anti-cheat.
