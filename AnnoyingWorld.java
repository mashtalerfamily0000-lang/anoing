package com.annoyingworld;

import com.annoyingworld.config.AWClientConfig;
import com.annoyingworld.config.AWConfig;
import com.annoyingworld.event.EventRegistry;
import com.annoyingworld.network.NetworkHandler;
import com.annoyingworld.registry.ModEntities;
import com.annoyingworld.registry.ModItems;
import com.annoyingworld.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(AnnoyingWorld.MODID)
public class AnnoyingWorld {
    public static final String MODID = "annoyingworld";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AnnoyingWorld() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModSounds.SOUNDS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(ModEntities::registerAttributes);
        modBus.addListener(this::addCreative);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, AWConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, AWClientConfig.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            NetworkHandler.register();
            EventRegistry.registerAll();
            LOGGER.info("Annoying World loaded with {} events. Good luck.", EventRegistry.all().size());
        });
    }

    private void addCreative(final BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.FAKE_DIAMOND);
            event.accept(ModItems.USELESS_ROCK);
        }
    }
}
