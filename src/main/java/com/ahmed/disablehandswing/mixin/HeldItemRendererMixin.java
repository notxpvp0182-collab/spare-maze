package com.ahmed.disablehandswing.mixin;

import com.ahmed.disablehandswing.DisableHandSwingConfig;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    /**
     * Vanilla rotates the first-person hands by (camera angle - smoothed camera angle) * 0.1, which is the
     * sway you see while turning. Making the smoothed angle equal to the current camera angle for this frame
     * zeroes only that term. Swing, mining, placing, eating and equip animations use other values and are not touched.
     */
    @Inject(
        method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
        at = @At("HEAD")
    )
    private void disablehandswing$stabilize(float tickProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, ClientPlayerEntity player, int light, CallbackInfo ci) {
        if (!DisableHandSwingConfig.isEnabled()) {
            return;
        }
        ClientPlayerEntityAccessor accessor = (ClientPlayerEntityAccessor) player;
        float pitch = player.getPitch(tickProgress);
        float yaw = player.getYaw(tickProgress);
        accessor.disablehandswing$setRenderPitch(pitch);
        accessor.disablehandswing$setLastRenderPitch(pitch);
        accessor.disablehandswing$setRenderYaw(yaw);
        accessor.disablehandswing$setLastRenderYaw(yaw);
    }
}
