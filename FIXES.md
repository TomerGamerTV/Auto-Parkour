# Fixes

## FIX-001 - Action bar accessor targets the wrong class

Status: Fixed on this branch, open on 26.2

### Symptoms

None at build time. The accessor fields cannot be resolved when the game loads the target class.

### Root Cause

`overlayMessageString` and `overlayMessageTime` are in `net.minecraft.client.gui.Hud`, but `GuiAccessor` targeted `Gui`. Class inspection shows the fields are also in `Hud` in 26.2. The resulting failure on 26.2 was not reproduced by running it.

### Fix

Replaced `GuiAccessor` with `HudAccessor`, which targets `Hud` and is used through `client.gui.hud`.

### Validation

Client run: the mod's message is drawn above an existing action bar message.
