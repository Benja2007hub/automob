package com.ben.automob.mixin;

import com.ben.automob.AutoMobClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    /** Tabbing out normally opens the pause menu; skip that while Auto Mob is on. */
    @Inject(method = "pauseIfInactive", at = @At("HEAD"), cancellable = true)
    private void automob$keepRunning(CallbackInfo ci) {
        if (AutoMobClient.isRunning()) ci.cancel();
    }
}
