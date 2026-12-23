package com.tomergamertv.autoparkour;

import com.tomergamertv.autoparkour.config.ModConfig;
import com.tomergamertv.autoparkour.mixin.HudAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class AutoParkourClient implements ClientModInitializer {
    public static KeyMapping toggleKey;
    private static int jumpCooldown = 0;
    private int messageTicks = 0;
    private Component currentMessage = null;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autoparkour.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autoparkour", "autoparkour"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                ModConfig.INSTANCE.autoParkourEnabled = !ModConfig.INSTANCE.autoParkourEnabled;
                ModConfig.save();
                
                if (client.player != null) {
                    currentMessage = Component.translatable(
                            ModConfig.INSTANCE.autoParkourEnabled ? "message.autoparkour.enabled" : "message.autoparkour.disabled"
                    );
                    messageTicks = 60;
                }
            }

            LocalPlayer player = client.player;
            if (player == null) return;

            if (jumpCooldown > 0) {
                jumpCooldown--;
                if (player.onGround()) {
                    currentMessage = Component.literal("§eAuto Parkour Cooldown: " + String.format("%.1f", jumpCooldown / 20.0) + "s");
                    messageTicks = 5;
                }
            } else if (messageTicks > 0) {
                messageTicks--;
            }
        });

        // Register HUD element using new HudElementRegistry API
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("autoparkour", "overlay"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player != null && messageTicks > 0 && currentMessage != null) {
                        int width = client.getWindow().getGuiScaledWidth();
                        int height = client.getWindow().getGuiScaledHeight();
                        int y = height - 68;

                        if (client.player.experienceLevel > 0) {
                            y -= 6;
                        }

                        HudAccessor hud = (HudAccessor) client.gui.hud;
                        if (hud.getOverlayMessageTime() > 0 && hud.getOverlayMessageString() != null) {
                            y -= 15; // Offset above the existing active actionbar
                        }

                        int textWidth = client.font.width(currentMessage);
                        graphics.text(client.font, currentMessage, (width - textWidth) / 2, y, 0xFFFFFFFF, true);
                    }
                }
        );
    }

    /**
     * Adds the automatic jump and sprint to this tick's input before the player moves, so the
     * game handles them like key presses and the server is told about them.
     */
    public static Input applyAutomaticInput(ClientInput source, Input input) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || client.level == null || player.input != source) return input;

        boolean sprint = input.sprint() || shouldSprint(player, input);
        boolean jump = input.jump();
        if (!jump && shouldJump(player, client)) {
            jump = true;
            jumpCooldown = ModConfig.INSTANCE.minimumJumpCooldown;
        }

        return new Input(input.forward(), input.backward(), input.left(), input.right(), jump, input.shift(), sprint);
    }

    private static boolean shouldSprint(LocalPlayer player, Input input) {
        return ModConfig.INSTANCE.autoSprintEnabled && input.forward() && !input.backward()
                && !player.isCrouching() && !player.isInWater() && !player.isFallFlying();
    }

    private static boolean shouldJump(LocalPlayer player, Minecraft client) {
        if (!ModConfig.INSTANCE.autoParkourEnabled || jumpCooldown > 0 || !player.onGround() || player.isPassenger()) return false;
        if (player.isCrouching() && !ModConfig.INSTANCE.jumpWhileSneaking) return false;

        Vec3 velocity = player.getDeltaMovement();
        if (velocity.horizontalDistanceSqr() <= 0.001) return false;

        Vec3 horizontal = new Vec3(velocity.x, 0, velocity.z);
        Vec3 ahead = horizontal.add(horizontal.normalize().scale(ModConfig.INSTANCE.edgeDistance));

        // Check for collisions below the predicted box, stretching down to the minimum depth
        AABB dropBox = player.getBoundingBox().move(ahead.x, -0.05, ahead.z).expandTowards(0, -ModConfig.INSTANCE.minDepth, 0);
        return !client.level.getBlockCollisions(player, dropBox).iterator().hasNext();
    }
}
