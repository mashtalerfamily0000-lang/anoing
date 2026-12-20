package com.annoyingworld.client;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.client.render.AnnoyingOverlordRenderer;
import com.annoyingworld.client.render.NoBoomCreeperRenderer;
import com.annoyingworld.client.render.ShadowWatcherRenderer;
import com.annoyingworld.client.render.TinyBossChickenRenderer;
import com.annoyingworld.registry.ModEntities;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Mod-bus client setup: renderers, key binding, HUD layers and the water colour handler. */
@Mod.EventBusSubscriber(modid = AnnoyingWorld.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    public static final KeyMapping HISTORY_KEY = new KeyMapping("key.annoyingworld.history",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.annoyingworld");

    @SubscribeEvent
    public static void onKeys(RegisterKeyMappingsEvent e) {
        e.register(HISTORY_KEY);
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.SHADOW_WATCHER.get(), ShadowWatcherRenderer::new);
        e.registerEntityRenderer(ModEntities.NO_BOOM_CREEPER.get(), NoBoomCreeperRenderer::new);
        e.registerEntityRenderer(ModEntities.TINY_BOSS_CHICKEN.get(), TinyBossChickenRenderer::new);
        e.registerEntityRenderer(ModEntities.ANNOYING_OVERLORD.get(), AnnoyingOverlordRenderer::new);
    }

    @SubscribeEvent
    public static void onOverlays(RegisterGuiOverlaysEvent e) {
        e.registerBelowAll("darkness", (gui, g, partial, w, h) -> ClientHud.renderBelow(g, w, h));
        e.registerAboveAll("hud", (gui, g, partial, w, h) -> ClientHud.renderAbove(g, w, h));
    }

    /** Replaces vanilla's water tint so the "Technicolor Water" event can recolour water. Same result when inactive. */
    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block e) {
        e.register((state, level, pos, tint) -> {
            if (ClientFx.has("water_tint")) {
                return ClientFx.waterColor();
            }
            return level != null && pos != null ? BiomeColors.getAverageWaterColor(level, pos) : -1;
        }, Blocks.WATER, Blocks.BUBBLE_COLUMN, Blocks.WATER_CAULDRON);
    }

    private ClientModEvents() {
    }
}
