package com.ahmed.sparemaze.mixin;

import com.ahmed.sparemaze.controls.KeybindManager;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientFrameMixin {
    @Inject(method = "render(Z)V", at = @At("HEAD"))
    private void sparemace$pollKeybinds(boolean tick, CallbackInfo ci) {
        KeybindManager.pollFrame((MinecraftClient) (Object) this);
    }
}
