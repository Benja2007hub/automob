package com.ben.automob.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    /** The game's normal left click: hit, swing and cooldown. */
    @Invoker("startAttack")
    boolean automob$startAttack();

    @Accessor("missTime")
    void automob$setMissTime(int ticks);
}
