package com.annoyingworld.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/** Server/common configuration: annoyingworld-common.toml */
public final class AWConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue INTERVAL_SECONDS;
    public static final ForgeConfigSpec.BooleanValue AFFECT_ALL_PLAYERS;
    public static final ForgeConfigSpec.BooleanValue ANNOUNCE;
    public static final ForgeConfigSpec.BooleanValue ANNOUNCE_IN_CHAT;
    public static final ForgeConfigSpec.DoubleValue LEGENDARY_CHANCE;
    public static final ForgeConfigSpec.IntValue REPEAT_AVOID;
    public static final ForgeConfigSpec.IntValue WEIGHT_COMMON;
    public static final ForgeConfigSpec.IntValue WEIGHT_UNCOMMON;
    public static final ForgeConfigSpec.IntValue WEIGHT_RARE;
    public static final ForgeConfigSpec.BooleanValue ALLOW_HOSTILE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DISABLED_EVENTS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Annoying World - server settings").push("general");
        ENABLED = b.comment("Master switch. When false no event is ever triggered automatically.")
                .define("enabled", true);
        INTERVAL_SECONDS = b.comment("Seconds between automatic events (default 120 = every 2 minutes).")
                .defineInRange("intervalSeconds", 120, 5, 86400);
        AFFECT_ALL_PLAYERS = b.comment("true: every online player is affected by each event. false: one random player per event.")
                .define("affectAllPlayers", true);
        ANNOUNCE = b.comment("Show the banner and play the announcement sound when an event starts.")
                .define("announceEvents", true);
        ANNOUNCE_IN_CHAT = b.comment("Also print the event name in chat (useful for the history).")
                .define("announceInChat", false);
        ALLOW_HOSTILE = b.comment("Allow events that spawn dangerous hostile mobs (zombie waves, bees, boss).")
                .define("allowHostileMobs", true);
        b.pop();

        b.comment("Event selection").push("selection");
        LEGENDARY_CHANCE = b.comment("Chance (0.0 - 1.0) that an automatic trigger picks a Legendary event. 0.01 = 1%.")
                .defineInRange("legendaryChance", 0.01D, 0.0D, 1.0D);
        REPEAT_AVOID = b.comment("An event cannot be picked again until this many other events happened.")
                .defineInRange("avoidRepeatCount", 12, 0, 60);
        WEIGHT_COMMON = b.defineInRange("weightCommon", 100, 0, 10000);
        WEIGHT_UNCOMMON = b.defineInRange("weightUncommon", 45, 0, 10000);
        WEIGHT_RARE = b.defineInRange("weightRare", 18, 0, 10000);
        DISABLED_EVENTS = b.comment("Event ids that must never trigger, e.g. [\"hostile_wave\", \"giant_slime\"]. Use /annoying list for ids.")
                .defineListAllowEmpty("disabledEvents", List.<String>of(), o -> o instanceof String);
        b.pop();

        SPEC = b.build();
    }

    private AWConfig() {
    }
}
