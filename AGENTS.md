# Agent instructions

- Read `SYSTEM_PROMPT.md` first, then `STATUS.md` and `TASKS.md`.
- One Git branch per Minecraft version, named after that version. `mod_version` equals the Minecraft version.
- All versions are set in `gradle.properties`. Also update the `depends` block in `src/main/resources/fabric.mod.json` and the README requirements.
- Build: `./gradlew build` (JDK 25; the wrapper version on this branch does not run on Java 27). CI runs the same command on every push.
- A successful build does not check mixin targets. When porting, confirm every `@Accessor` field exists in the target class and start the client (see `TESTING.md`).
- Tracked files use LF line endings. Do not commit line-ending-only changes.
