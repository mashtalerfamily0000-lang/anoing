package com.annoyingworld.registry;

import com.annoyingworld.AnnoyingWorld;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, AnnoyingWorld.MODID);

    public static final RegistryObject<SoundEvent> ANNOUNCE_COMMON = reg("announce_common");
    public static final RegistryObject<SoundEvent> ANNOUNCE_UNCOMMON = reg("announce_uncommon");
    public static final RegistryObject<SoundEvent> ANNOUNCE_RARE = reg("announce_rare");
    public static final RegistryObject<SoundEvent> ANNOUNCE_LEGENDARY = reg("announce_legendary");
    public static final RegistryObject<SoundEvent> WHOOSH = reg("whoosh");
    public static final RegistryObject<SoundEvent> HONK = reg("honk");
    public static final RegistryObject<SoundEvent> GLITCH = reg("glitch");
    public static final RegistryObject<SoundEvent> BREATH = reg("breath");
    public static final RegistryObject<SoundEvent> SCREAM_DISTANT = reg("scream_distant");
    public static final RegistryObject<SoundEvent> STATIC = reg("static");
    public static final RegistryObject<SoundEvent> HEARTBEAT = reg("heartbeat");
    public static final RegistryObject<SoundEvent> BOING = reg("boing");
    public static final RegistryObject<SoundEvent> CLOWN = reg("clown");
    public static final RegistryObject<SoundEvent> BOOM_DEEP = reg("boom_deep");
    public static final RegistryObject<SoundEvent> CHIME = reg("chime");
    public static final RegistryObject<SoundEvent> WHISPER = reg("whisper");
    public static final RegistryObject<SoundEvent> DRONE = reg("drone");
    public static final RegistryObject<SoundEvent> TICK = reg("tick");

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(AnnoyingWorld.MODID, name)));
    }

    private ModSounds() {
    }
}
