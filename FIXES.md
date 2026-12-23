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
