package com.ben.automob;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoMobClient implements ClientModInitializer {
    private static final int EAT_AT = 14;      // hunger points out of 20
    private static final float REACH = 3.0f;   // blocks

    private KeyMapping toggle;
    private boolean enabled;
    private boolean eating;
    private int slotBeforeEating;

    @Override
    public void onInitializeClient() {
        toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.automob.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.gameMode == null) {
            enabled = false;
            stopEating(mc);
            return;
        }
        while (toggle.consumeClick()) {
            enabled = !enabled;
            player.sendOverlayMessage(Component.literal("Auto Mob: " + (enabled ? "ON" : "OFF")));
        }
        if (!enabled || mc.gui.screen() != null || !player.isAlive()) {
            stopEating(mc);
            return;
        }
        if (handleEating(mc, player)) return;
        attack(mc, player);
    }

    private boolean handleEating(Minecraft mc, LocalPlayer player) {
        int hunger = player.getFoodData().getFoodLevel();
        if (eating) {
            // keep going until fed or the food stack runs out
            if (hunger < 18 && isFood(player.getMainHandItem())) {
                mc.options.keyUse.setDown(true);
                return true;
            }
            stopEating(mc);
            return false;
        }
        if (hunger > EAT_AT) return false;

        for (int slot = 0; slot < 9; slot++) {
            if (isFood(player.getInventory().getItem(slot))) {
                slotBeforeEating = player.getInventory().getSelectedSlot();
                player.getInventory().setSelectedSlot(slot);
                mc.options.keyUse.setDown(true);
                eating = true;
                return true;
            }
        }
        return false; // no food in the hotbar
    }

    private void stopEating(Minecraft mc) {
        if (!eating) return;
        eating = false;
        mc.options.keyUse.setDown(false);
        if (mc.player != null) mc.player.getInventory().setSelectedSlot(slotBeforeEating);
    }

    private boolean isFood(ItemStack stack) {
        return stack.has(DataComponents.FOOD)
                && !stack.is(Items.ROTTEN_FLESH) && !stack.is(Items.SPIDER_EYE)
                && !stack.is(Items.POISONOUS_POTATO) && !stack.is(Items.PUFFERFISH)
                && !stack.is(Items.CHICKEN) && !stack.is(Items.CHORUS_FRUIT)
                && !stack.is(Items.GOLDEN_APPLE) && !stack.is(Items.ENCHANTED_GOLDEN_APPLE);
    }

    private void attack(Minecraft mc, LocalPlayer player) {
        if (player.getAttackStrengthScale(0.0f) < 1.0f) return; // wait for full damage
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof Zombie zombie && !(e instanceof ZombifiedPiglin)
                    && zombie.isAlive() && player.distanceTo(zombie) <= REACH
                    && player.hasLineOfSight(zombie)) {
                mc.gameMode.attack(player, zombie);
                player.swing(InteractionHand.MAIN_HAND);
                return;
            }
        }
    }
}
