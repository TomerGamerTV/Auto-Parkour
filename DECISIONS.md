# Decisions

## DEC-001 - One branch per Minecraft version

Date: 2026-12-23
Status: Accepted

26.3 and 26.4.1 have incompatible `HudElement` signatures in Fabric API, so one source file cannot compile for both. This continues the existing `26.1.2` and `26.2` branch layout.

## DEC-002 - Use Mod Menu 20.0.5

Date: 2026-12-23
Status: Accepted

The previous version, 18.0.0-beta.1, targets 26.1 and crashes on the 26.2 title screen in the development client.

## DEC-003 - Automatic actions go through player input

Date: 2026-12-23
Status: Accepted

Automatic jump and sprint are added to `ClientInput.keyPresses` instead of changing the player's movement directly. The server then receives input that matches the movement, and Minecraft applies its own rules, such as the hunger limit for sprinting.
