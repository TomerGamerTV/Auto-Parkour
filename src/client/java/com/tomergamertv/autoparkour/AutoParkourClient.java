package com.tomergamertv.autoparkour;

import com.tomergamertv.autoparkour.config.ModConfig;
import com.tomergamertv.autoparkour.mixin.HudAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class AutoParkourClient implements ClientModInitializer {
    public static KeyMapping toggleKey;
    private int jumpCooldown = 0;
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

            // Auto Sprint
            if (ModConfig.INSTANCE.autoSprintEnabled && !player.isCrouching() && !player.isSprinting() && player.input.hasForwardImpulse() && !player.isInWater() && !player.isFallFlying()) {
                player.setSprinting(true);
            }

            if (jumpCooldown > 0) {
                jumpCooldown--;
                if (player.onGround()) {
                    currentMessage = Component.literal("§eAuto Parkour Cooldown: " + String.format("%.1f", jumpCooldown / 20.0) + "s");
                    messageTicks = 5;
                }
            } else if (messageTicks > 0) {
                messageTicks--;
            }

            // Auto Parkour: simulate a jump if we're falling off the edge
            if (ModConfig.INSTANCE.autoParkourEnabled && player.onGround() && !player.input.keyPresses.jump() && jumpCooldown <= 0 && (ModConfig.INSTANCE.jumpWhileSneaking || !player.isCrouching())) {
                if (player.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
                    checkAndJump(player, client);
                }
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

    private void checkAndJump(LocalPlayer player, Minecraft client) {
        Vec3 velocity = player.getDeltaMovement();
        if (velocity.horizontalDistanceSqr() < 0.00001) return;

        Vec3 horizontalVec = new Vec3(velocity.x, 0, velocity.z);
        Vec3 direction = horizontalVec.normalize();
        Vec3 offset = direction.scale(ModConfig.INSTANCE.edgeDistance);
        
        Vec3 totalOffset = new Vec3(velocity.x, 0, velocity.z).add(offset);

        AABB currentBox = player.getBoundingBox();
        AABB aheadBox = currentBox.move(totalOffset.x, 0, totalOffset.z);
        // Check for collisions below the predicted box, stretching down to the minimum depth
        AABB dropBox = aheadBox.move(0, -0.05, 0).expandTowards(0, -ModConfig.INSTANCE.minDepth, 0);

        if (client.level != null && !client.level.getBlockCollisions(player, dropBox).iterator().hasNext()) {
            player.jumpFromGround();
            jumpCooldown = ModConfig.INSTANCE.minimumJumpCooldown;
        }
    }
}
