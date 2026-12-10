package fr.crystalium;

import net.minecraftforge.common.ForgeConfigSpec;

/** Configuration serveur (world/serverconfig/crystalium-server.toml), synchronisée aux clients. */
public final class Config {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue HAMMER_ENABLED;
    public static final ForgeConfigSpec.DoubleValue HAMMER_HARDNESS_RATIO;
    public static final ForgeConfigSpec.BooleanValue ARMOR_SET_BONUS;
    public static final ForgeConfigSpec.IntValue APPLE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue OBSIDIAN_HITS_VANILLA;
    public static final ForgeConfigSpec.IntValue OBSIDIAN_HITS_CRYSTALIUM_TNT;
    public static final ForgeConfigSpec.BooleanValue BACKPACK_ENABLED;
    public static final ForgeConfigSpec.IntValue COLLECTOR_RADIUS;
    public static final ForgeConfigSpec.BooleanValue COLLECTOR_SAME_CHUNK;
    public static final ForgeConfigSpec.IntValue XP_BUSH_XP;
    public static final ForgeConfigSpec.DoubleValue XP_BUSH_SEED_CHANCE;
    public static final ForgeConfigSpec.IntValue XBLOCK_RADIUS;
    public static final ForgeConfigSpec.IntValue XBLOCK_SECONDS;
    public static final ForgeConfigSpec.BooleanValue STARTER_BOOKS;

    static {
        B.push("hammer");
        HAMMER_ENABLED = B.comment("Active le minage 3x3 du marteau en Crystalium.")
                .define("enabled", true);
        HAMMER_HARDNESS_RATIO = B.comment("Un bloc autour du centre n'est cassé que si sa dureté <= dureté du centre * ce ratio.",
                        "Empêche de casser de l'obsidienne en visant de la terre.")
                .defineInRange("hardnessRatio", 2.0D, 1.0D, 10.0D);
        B.pop();

        B.push("armor");
        ARMOR_SET_BONUS = B.comment("Armure complète en Crystalium : Célérité I + Vitesse I.")
                .define("setBonus", true);
        B.pop();

        B.push("apple");
        APPLE_COOLDOWN_SECONDS = B.comment("Cooldown (secondes) de la pomme en Crystalium.")
                .defineInRange("cooldownSeconds", 30, 0, 3600);
        B.pop();

        B.push("raid");
        OBSIDIAN_HITS_VANILLA = B.comment("Dégâts infligés à l'obsidienne renforcée par une explosion normale (TNT, creeper...).",
                        "L'obsidienne renforcée casse au 4e point de dégât.")
                .defineInRange("vanillaExplosionHits", 1, 0, 4);
        OBSIDIAN_HITS_CRYSTALIUM_TNT = B.comment("Dégâts infligés par la TNT en Crystalium.")
                .defineInRange("crystaliumTntHits", 2, 0, 4);
        B.pop();

        B.push("backpack");
        BACKPACK_ENABLED = B.comment("Autorise l'ouverture des sacoches (mettre à false en urgence si un problème est détecté).")
                .define("enabled", true);
        B.pop();

        B.push("collector");
        COLLECTOR_RADIUS = B.comment("Rayon de collecte du collecteur (en blocs).")
                .defineInRange("radius", 4, 1, 8);
        COLLECTOR_SAME_CHUNK = B.comment("Limite la collecte au chunk du collecteur.",
                        "Empêche de voler les drops d'une base voisine (claim) à travers un mur.")
                .define("sameChunkOnly", true);
        B.pop();

        B.push("xpBush");
        XP_BUSH_XP = B.comment("XP donnée par récolte d'un bush mûr. 3 = 60 % des 5 XP d'un zombie.")
                .defineInRange("xpPerHarvest", 3, 0, 100);
        XP_BUSH_SEED_CHANCE = B.comment("Chance qu'une récolte donne un bush d'XP en plus (0 = jamais).")
                .defineInRange("extraBushChance", 0.05D, 0.0D, 1.0D);
        B.pop();

        B.push("xBlock");
        XBLOCK_RADIUS = B.comment("Rayon (blocs) dans lequel le X-block révèle les minerais.")
                .defineInRange("radius", 12, 4, 24);
        XBLOCK_SECONDS = B.comment("Durée de l'effet (secondes) avant que le X-block se désintègre.")
                .defineInRange("seconds", 30, 5, 300);
        B.pop();

        B.push("books");
        STARTER_BOOKS = B.comment("Donne le livre d'introduction et le livre de recettes à la première connexion.")
                .define("giveOnFirstJoin", true);
        B.pop();
    }

    public static final ForgeConfigSpec SPEC = B.build();

    private Config() {}
}
