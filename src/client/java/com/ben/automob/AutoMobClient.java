package com.ben.automob;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AutoMobClient implements ClientModInitializer {
    private static final int EAT_AT = 14;      // hunger points out of 20

    private static AutoMobClient instance;

    private AutoMobConfig config;
    private KeyMapping toggle;
    private KeyMapping openMenu;
    private boolean enabled;
    private boolean eating;
    private int slotBeforeEating;

    @Override
    public void onInitializeClient() {
        instance = this;
        config = AutoMobConfig.load();
        toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.automob.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, KeyMapping.Category.MISC));
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.automob.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    public static boolean isRunning() {
        return instance != null && instance.enabled;
    }

    AutoMobConfig config() {
        return config;
    }

    boolean isEnabled() {
        return enabled;
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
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
        while (openMenu.consumeClick()) {
            if (mc.gui.screen() == null) mc.gui.setScreen(new AutoMobScreen(this));
        }
        if (!enabled || !canActBehind(mc.gui.screen()) || mc.isPaused() || !player.isAlive()) {
            stopEating(mc);
            return;
        }
        if (handleEating(mc, player)) return;
        attack(mc, player);
    }

    /** The pause menu and chat don't stop the mod, so the mouse can be freed before tabbing out. */
    private boolean canActBehind(Screen screen) {
        return screen == null || screen instanceof PauseScreen || screen instanceof ChatScreen;
    }

    private void eat(Minecraft mc, LocalPlayer player) {
        mc.options.keyUse.setDown(true);
        // The game ignores held keys while a screen is open, so use the item directly.
        if (mc.gui.screen() != null && !player.isUsingItem()) {
            mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        }
    }

    private boolean handleEating(Minecraft mc, LocalPlayer player) {
        int hunger = player.getFoodData().getFoodLevel();
        if (eating) {
            // keep going until fed or the food stack runs out
            if (config.autoEat && hunger < 18 && isFood(player.getMainHandItem())) {
                eat(mc, player);
                return true;
            }
            stopEating(mc);
            return false;
        }
        if (!config.autoEat || hunger > EAT_AT) return false;

        for (int slot = 0; slot < 9; slot++) {
            if (isFood(player.getInventory().getItem(slot))) {
                slotBeforeEating = player.getInventory().getSelectedSlot();
                player.getInventory().setSelectedSlot(slot);
                eat(mc, player);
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
        if (mc.player == null) return;
        if (mc.gameMode != null && mc.player.isUsingItem()) mc.gameMode.releaseUsingItem(mc.player);
        mc.player.getInventory().setSelectedSlot(slotBeforeEating);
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
        Vec3 eye = player.getEyePosition();
        double reach = player.entityInteractionRange();
        double nearest = reach * reach;
        Entity target = null;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity mob) || !mob.isAlive() || !isTarget(e)) continue;
            double distance = e.getBoundingBox().distanceToSqr(eye);
            if (distance <= nearest && canHit(mc, player, eye, e.getBoundingBox(), reach)) {
                nearest = distance;
                target = e;
            }
        }
        if (target != null) mc.gameMode.attack(player, target);
    }

    private boolean isTarget(Entity e) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        return id.getNamespace().equals("minecraft") && config.targets(id.getPath());
    }

    /** True if any part of the hitbox is in the open, so mobs showing only their feet in a grinder count. */
    private boolean canHit(Minecraft mc, LocalPlayer player, Vec3 eye, AABB box, double reach) {
        Vec3 center = box.getCenter();
        Vec3 closest = new Vec3(
                Math.clamp(eye.x, box.minX, box.maxX),
                Math.clamp(eye.y, box.minY, box.maxY),
                Math.clamp(eye.z, box.minZ, box.maxZ));
        Vec3[] points = {
                closest, center,
                new Vec3(closest.x, box.minY + 0.1, closest.z),
                new Vec3(closest.x, center.y, closest.z),
                new Vec3(closest.x, box.maxY - 0.1, closest.z)
        };
        for (Vec3 point : points) {
            if (eye.distanceToSqr(point) > reach * reach) continue;
            HitResult hit = mc.level.clip(new ClipContext(
                    eye, point, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            if (hit.getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }
}
