package com.somnathgiri.lifeseriesmod.powerup;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Registry of all power-ups available in the mod.
 * Add new enum entries here to extend the power-up pool.
 */
public enum PowerUp {
    CRYSTAL_THROW("crystal_throw", "Crystal Throw", 20 * 15, Items.END_CRYSTAL, false),
    HEALTH_VISION("health_vision", "Health Vision", 0, Items.ENDER_EYE, true),
    SWORD_THROW("sword_throw", "Sword Throw", 20 * 10, Items.DIAMOND_SWORD, false),
    AXE_THROW("axe_throw", "Axe Throw", 20 * 12, Items.DIAMOND_AXE, false),
    INVISIBILITY("invisibility", "Invisibility", 20 * 15, Items.PHANTOM_MEMBRANE, false);

    private static final Random RANDOM = new Random();

    private final String id;
    private final String displayName;
    private final int cooldownTicks;
    private final Item iconItem;
    private final boolean passive;

    PowerUp(String id, String displayName, int cooldownTicks, Item iconItem, boolean passive) {
        this.id = id;
        this.displayName = displayName;
        this.cooldownTicks = cooldownTicks;
        this.iconItem = iconItem;
        this.passive = passive;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public Item getIconItem() {
        return iconItem;
    }

    public boolean isPassive() {
        return passive;
    }

    @Nullable
    public static PowerUp byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (PowerUp powerUp : values()) {
            if (powerUp.id.equalsIgnoreCase(id)) {
                return powerUp;
            }
        }
        return null;
    }

    public static PowerUp random() {
        PowerUp[] all = values();
        return all[RANDOM.nextInt(all.length)];
    }

    public static List<String> allIds() {
        return Arrays.stream(values())
                .map(PowerUp::getId)
                .collect(Collectors.toList());
    }
}
