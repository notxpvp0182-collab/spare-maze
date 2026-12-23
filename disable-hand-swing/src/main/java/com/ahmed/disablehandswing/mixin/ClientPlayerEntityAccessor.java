package com.ahmed.disablehandswing.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The smoothed camera angles vanilla uses to make the held item lag behind camera rotation. */
@Mixin(ClientPlayerEntity.class)
public interface ClientPlayerEntityAccessor {
    @Accessor("renderPitch")
    void disablehandswing$setRenderPitch(float value);

    @Accessor("renderYaw")
    void disablehandswing$setRenderYaw(float value);

    @Accessor("lastRenderPitch")
    void disablehandswing$setLastRenderPitch(float value);

    @Accessor("lastRenderYaw")
    void disablehandswing$setLastRenderYaw(float value);
}
