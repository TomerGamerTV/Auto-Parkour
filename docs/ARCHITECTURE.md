# Architecture

Client-only Fabric mod. Code is in `src/client`; metadata and assets are in `src/main/resources`.

- `AutoParkourClient`: registers the toggle key, a client tick handler (toggle and cooldown), the edge check, the automatic input and a HUD element for messages. In 26.2 the HUD callback receives the graphics extractor and a delta tracker.
- `config/ModConfig`: settings stored as JSON in `config/autoparkour.json`.
- `config/ModMenuIntegration`: builds the Cloth Config settings screen opened from Mod Menu.
- `mixin/KeyboardInputMixin`: adds the automatic jump and sprint to the player's input before movement runs.
- `mixin/HudAccessor`: reads the current action bar message from `Hud`, so the mod's message can be placed above it.

The edge check moves the player's bounding box ahead by the current velocity plus the edge distance, then looks for block collisions down to the minimum depth. If there are none, it adds a jump to that tick's input.
