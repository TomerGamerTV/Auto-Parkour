# Fixes

## FIX-001 - Action bar accessor targets the wrong class

Status: Fixed on 26.2, 26.3 and 26.4.1

### Symptoms

The build passes, but the game crashes at startup with `InvalidAccessorException: No candidates were found matching overlayMessageString`.

### Root Cause

`overlayMessageString` and `overlayMessageTime` are in `net.minecraft.client.gui.Hud`, but `GuiAccessor` targeted `Gui`. The crash was reproduced on 26.2 at commit 3c19d89.

### Fix

Replaced `GuiAccessor` with `HudAccessor`, which targets `Hud` and is used through `client.gui.hud`.

### Validation

Client run: the mod's message is drawn above an existing action bar message.

## FIX-002 - Automatic jump and sprint were not sent as input

Status: Fixed on 26.2, 26.3 and 26.4.1. Not yet confirmed on a multiplayer server.

### Symptoms

On a multiplayer server, the player was teleported back to the edge after an automatic jump and then fell.

### Root Cause

The mod called `player.jumpFromGround()` and `player.setSprinting(true)` directly. The input sent to the server said that jump and sprint were not pressed, so it did not match the movement. That the server's anti-cheat rejected the jump for this reason is inferred, not confirmed.

### Fix

`KeyboardInputMixin` adds jump and sprint to the input at the end of `KeyboardInput.tick`, before the player moves. Minecraft then performs the jump and sprint and sends the matching input.

### Failed approach

Calling `input.makeJump()` at the end of the client tick does not work, because the next `KeyboardInput.tick` replaces the input before it is used.

### Validation

See `TESTING.md`. The old 26.3 code fails the same checks.
