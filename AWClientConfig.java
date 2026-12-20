package com.annoyingworld.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client configuration: annoyingworld-client.toml */
public final class AWClientConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue SHOW_HUD;
    public static final ForgeConfigSpec.BooleanValue REDUCED_EFFECTS;
    public static final ForgeConfigSpec.DoubleValue SHAKE_STRENGTH;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Annoying World - client settings").push("client");
        SHOW_HUD = b.comment("Show the list of currently active events in the corner.")
                .define("showHud", true);
        REDUCED_EFFECTS = b.comment("Accessibility: turns off flashing/strobing effects (glitch, shadow flashes, upside-down screen).")
                .define("reducedEffects", false);
        SHAKE_STRENGTH = b.comment("Multiplier for screen shake.")
                .defineInRange("shakeStrength", 1.0D, 0.0D, 3.0D);
        b.pop();
        SPEC = b.build();
    }

    private AWClientConfig() {
    }
}
