package com.annoyingworld.client.render;

import com.annoyingworld.entity.TinyBossChickenEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TinyBossChickenRenderer extends MobRenderer<TinyBossChickenEntity, ChickenModel<TinyBossChickenEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/chicken.png");

    public TinyBossChickenRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChickenModel<>(ctx.bakeLayer(ModelLayers.CHICKEN)), 0.2F);
    }

    @Override
    protected void scale(TinyBossChickenEntity entity, PoseStack stack, float partialTick) {
        stack.scale(0.65F, 0.65F, 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(TinyBossChickenEntity entity) {
        return TEXTURE;
    }
}
