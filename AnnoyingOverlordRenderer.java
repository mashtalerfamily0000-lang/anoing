package com.annoyingworld.client.render;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.entity.AnnoyingOverlordEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class AnnoyingOverlordRenderer extends HumanoidMobRenderer<AnnoyingOverlordEntity, HumanoidModel<AnnoyingOverlordEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(AnnoyingWorld.MODID, "textures/entity/annoying_overlord.png");

    public AnnoyingOverlordRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.6F);
    }

    @Override
    protected void scale(AnnoyingOverlordEntity entity, PoseStack stack, float partialTick) {
        stack.scale(1.25F, 1.25F, 1.25F);
    }

    @Override
    public ResourceLocation getTextureLocation(AnnoyingOverlordEntity entity) {
        return TEXTURE;
    }
}
