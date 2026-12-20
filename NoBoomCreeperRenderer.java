package com.annoyingworld.client.render;

import com.annoyingworld.entity.NoBoomCreeperEntity;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Vanilla creeper model and texture for the creeper that never goes off. */
public class NoBoomCreeperRenderer extends MobRenderer<NoBoomCreeperEntity, CreeperModel<NoBoomCreeperEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/creeper/creeper.png");

    public NoBoomCreeperRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CreeperModel<>(ctx.bakeLayer(ModelLayers.CREEPER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(NoBoomCreeperEntity entity) {
        return TEXTURE;
    }
}
