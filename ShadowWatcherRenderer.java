package com.annoyingworld.client.render;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.entity.ShadowWatcherEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the shadow figure with the player model and a black skin with pale eyes. */
public class ShadowWatcherRenderer extends HumanoidMobRenderer<ShadowWatcherEntity, HumanoidModel<ShadowWatcherEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(AnnoyingWorld.MODID, "textures/entity/shadow_watcher.png");

    public ShadowWatcherRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(ShadowWatcherEntity entity) {
        return TEXTURE;
    }
}
