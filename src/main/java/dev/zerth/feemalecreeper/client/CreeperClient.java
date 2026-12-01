package dev.zerth.feemalecreeper.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.zerth.feemalecreeper.FeemaleCreeper;
import dev.zerth.feemalecreeper.FemaleCreeperEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = FeemaleCreeper.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CreeperClient {
    private CreeperClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FeemaleCreeper.FEMALE_CREEPER.get(), PinkCreeperRenderer::new);
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), PinkCreeperRenderTypes.SHADER_ID, DefaultVertexFormat.NEW_ENTITY),
                PinkCreeperRenderTypes::setShader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), PinkCreeperRenderTypes.CHARGE_SHADER_ID, DefaultVertexFormat.NEW_ENTITY),
                PinkCreeperRenderTypes::setChargeShader);
        CreeperModLogo.registerShader(event);
    }

    private static final class PinkCreeperRenderer extends CreeperRenderer {
        private PinkCreeperRenderer(EntityRendererProvider.Context context) {
            super(context);
            layers.removeIf(CreeperPowerLayer.class::isInstance);
            addLayer(new PinkCreeperPowerLayer(this, context.getModelSet()));
        }

        @Override
        protected RenderType getRenderType(Creeper creeper, boolean visible, boolean translucent, boolean glowing) {
            if (translucent) {
                return PinkCreeperRenderTypes.TRANSLUCENT;
            }
            if (visible) {
                return PinkCreeperRenderTypes.CUTOUT;
            }
            return super.getRenderType(creeper, visible, translucent, glowing);
        }

        @Override
        protected void scale(Creeper creeper, PoseStack poseStack, float partialTick) {
            super.scale(creeper, poseStack, partialTick);
            float scale = ((FemaleCreeperEntity) creeper).getBodyScale();
            poseStack.scale(scale, scale, scale);
        }
    }
}
