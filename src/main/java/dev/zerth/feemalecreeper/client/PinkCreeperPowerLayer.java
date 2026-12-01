package dev.zerth.feemalecreeper.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.monster.Creeper;

final class PinkCreeperPowerLayer extends CreeperPowerLayer {
    PinkCreeperPowerLayer(RenderLayerParent<Creeper, CreeperModel<Creeper>> parent, EntityModelSet models) {
        super(parent, models);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, Creeper creeper,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (!creeper.isPowered()) {
            return;
        }

        float offset = xOffset(creeper.tickCount + partialTick) % 1.0F;
        var armor = model();
        armor.prepareMobModel(creeper, limbSwing, limbSwingAmount, partialTick);
        getParentModel().copyPropertiesTo(armor);
        armor.setupAnim(creeper, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        var vertices = buffers.getBuffer(PinkCreeperRenderTypes.pinkCharge(getTextureLocation(), offset));
        armor.renderToBuffer(poseStack, vertices, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                0.60F, 0.60F, 0.60F, 1.0F);
    }
}
