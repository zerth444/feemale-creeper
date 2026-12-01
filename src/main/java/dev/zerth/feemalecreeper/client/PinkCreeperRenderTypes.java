package dev.zerth.feemalecreeper.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.zerth.feemalecreeper.FeemaleCreeper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

final class PinkCreeperRenderTypes extends RenderType {
    static final ResourceLocation SHADER_ID = new ResourceLocation(FeemaleCreeper.MOD_ID + ":pink_creeper");
    static final ResourceLocation CHARGE_SHADER_ID = new ResourceLocation(FeemaleCreeper.MOD_ID + ":pink_charge");
    private static final TextureStateShard CREEPER_TEXTURE =
            new TextureStateShard(CreeperModLogo.CREEPER_TEXTURE, false, false);

    private static ShaderInstance shader;
    private static ShaderInstance chargeShader;
    private static final ShaderStateShard PINK_SHADER = new ShaderStateShard(() -> shader);
    private static final ShaderStateShard CHARGE_SHADER = new ShaderStateShard(() -> chargeShader);

    static final RenderType CUTOUT = create("feemale_creeper_cutout", DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS, 256, true, false,
            CompositeState.builder()
                    .setTextureState(CREEPER_TEXTURE)
                    .setShaderState(PINK_SHADER)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .createCompositeState(true));

    static final RenderType TRANSLUCENT = create("feemale_creeper_translucent", DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS, 256, true, true,
            CompositeState.builder()
                    .setTextureState(CREEPER_TEXTURE)
                    .setShaderState(PINK_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setOutputState(ITEM_ENTITY_TARGET)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .createCompositeState(true));

    private PinkCreeperRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                                  boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
    }

    static void setShader(ShaderInstance loadedShader) {
        shader = loadedShader;
    }

    static void setChargeShader(ShaderInstance loadedShader) {
        chargeShader = loadedShader;
    }

    static RenderType pinkCharge(ResourceLocation texture, float offset) {
        return create("feemale_creeper_charge", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true,
                CompositeState.builder()
                        .setTextureState(new TextureStateShard(texture, false, false))
                        .setShaderState(CHARGE_SHADER)
                        .setTexturingState(new OffsetTexturingStateShard(offset, offset))
                        .setTransparencyState(ADDITIVE_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));
    }
}
