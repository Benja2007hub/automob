package com.ben.automob;

/** Mobs Auto Mob can attack, matched by registry id. The flag is whether they are on by default. */
public enum MobTarget {
    // Generated spawners: dungeons, mineshafts, strongholds, fortresses, bastions
    ZOMBIE("zombie", "Zombie", true),
    SKELETON("skeleton", "Skeleton", true),
    SPIDER("spider", "Spider", true),
    CAVE_SPIDER("cave_spider", "Cave Spider", true),
    SILVERFISH("silverfish", "Silverfish", true),
    BLAZE("blaze", "Blaze", true),
    MAGMA_CUBE("magma_cube", "Magma Cube", true),
    // Trial spawners
    HUSK("husk", "Husk", true),
    STRAY("stray", "Stray", true),
    BOGGED("bogged", "Bogged", true),
    SLIME("slime", "Slime", true),
    BREEZE("breeze", "Breeze", true),
    // Zombie variants the mod has always attacked
    ZOMBIE_VILLAGER("zombie_villager", "Zombie Villager", true),
    DROWNED("drowned", "Drowned", true),
    // Only from custom or server spawners; some are neutral or farm animals, so off by default
    CREEPER("creeper", "Creeper", false),
    WITCH("witch", "Witch", false),
    WITHER_SKELETON("wither_skeleton", "Wither Skeleton", false),
    ENDERMAN("enderman", "Enderman", false),
    ZOMBIFIED_PIGLIN("zombified_piglin", "Zombie Piglin", false),
    IRON_GOLEM("iron_golem", "Iron Golem", false),
    COW("cow", "Cow", false),
    PIG("pig", "Pig", false),
    SHEEP("sheep", "Sheep", false),
    CHICKEN("chicken", "Chicken", false);

    final String id;
    final String label;
    final boolean onByDefault;

    MobTarget(String id, String label, boolean onByDefault) {
        this.id = id;
        this.label = label;
        this.onByDefault = onByDefault;
    }
}
