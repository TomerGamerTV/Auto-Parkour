package com.tomergamertv.autoparkour;

import com.tomergamertv.autoparkour.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.DrawContext;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.tomergamertv.autoparkour.mixin.InGameHudAccessor;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class AutoParkourClient implements ClientModInitializer {
    public static KeyBinding toggleKey;
    private int jumpCooldown = 0;
    private int messageTicks = 0;
    private Text currentMessage = null;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoparkour.toggle",
                GLFW.GLFW_KEY_P,
                KeyBinding.Category.create(net.minecraft.util.Identifier.of("autoparkour", "autoparkour"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                ModConfig.INSTANCE.autoParkourEnabled = !ModConfig.INSTANCE.autoParkourEnabled;
                ModConfig.save();
                
                if (client.player != null) {
                    currentMessage = Text.translatable(
                            ModConfig.INSTANCE.autoParkourEnabled ? "message.autoparkour.enabled" : "message.autoparkour.disabled"
                    );
                    messageTicks = 60;
                }
            }

            ClientPlayerEntity player = client.player;
            if (player == null) return;

            // Auto Sprint
            if (ModConfig.INSTANCE.autoSprintEnabled && !player.isSneaking() && !player.isSprinting() && player.input.hasForwardMovement() && !player.isSubmergedInWater() && !player.isGliding()) {
                player.setSprinting(true);
            }

            if (jumpCooldown > 0) {
                jumpCooldown--;
                if (player.isOnGround()) {
                    currentMessage = Text.literal("§eAuto Parkour Cooldown: " + String.format("%.1f", jumpCooldown / 20.0) + "s");
                    messageTicks = 5;
                }
            } else if (messageTicks > 0) {
                messageTicks--;
            }

            // Auto Parkour: simulate a jump if we're falling off the edge
            if (ModConfig.INSTANCE.autoParkourEnabled && player.isOnGround() && !player.input.playerInput.jump() && jumpCooldown <= 0 && (ModConfig.INSTANCE.jumpWhileSneaking || !player.isSneaking())) {
                if (player.getVelocity().horizontalLengthSquared() > 0.001) {
                    checkAndJump(player, client);
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, pass) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && messageTicks > 0 && currentMessage != null) {
                int width = client.getWindow().getScaledWidth();
                int height = client.getWindow().getScaledHeight();
                int y = height - 68;

                if (client.player.experienceLevel > 0) {
                    y -= 6;
                }

                InGameHudAccessor hudAccessor = (InGameHudAccessor) client.inGameHud;
                if (hudAccessor.getOverlayRemaining() > 0 && hudAccessor.getOverlayMessage() != null) {
                    y -= 15; // Offset above the existing active actionbar
                }

                int textWidth = client.textRenderer.getWidth(currentMessage);
                drawContext.drawTextWithShadow(client.textRenderer, currentMessage, (width - textWidth) / 2, y, 0xFFFFFF);
            }
        });
    }

    private void checkAndJump(ClientPlayerEntity player, MinecraftClient client) {
        Vec3d velocity = player.getVelocity();
        Vec3d horizontalVec = new Vec3d(velocity.x, 0, velocity.z);
        if (horizontalVec.lengthSquared() < 0.00001) return;

        Vec3d direction = horizontalVec.normalize();
        Vec3d offset = direction.multiply(ModConfig.INSTANCE.edgeDistance);
        
        Vec3d totalOffset = new Vec3d(velocity.x, 0, velocity.z).add(offset);

        Box currentBox = player.getBoundingBox();
        Box aheadBox = currentBox.offset(totalOffset.x, 0, totalOffset.z);
        // Check for collisions below the predicted box, stretching down to the minimum depth
        Box dropBox = aheadBox.offset(0, -0.05, 0).stretch(0, -ModConfig.INSTANCE.minDepth, 0);

        if (client.world != null && !client.world.getBlockCollisions(player, dropBox).iterator().hasNext()) {
            player.jump();
            jumpCooldown = ModConfig.INSTANCE.minimumJumpCooldown;
        }
    }
}
