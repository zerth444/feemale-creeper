package dev.zerth.feemalecreeper.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.zerth.feemalecreeper.FeemaleCreeper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;

import java.io.IOException;

public final class CreeperModLogo {
    static final ResourceLocation CREEPER_TEXTURE =
            new ResourceLocation("minecraft:textures/entity/creeper/creeper.png");
    private static ShaderInstance shader;

    private CreeperModLogo() {}

    static void registerShader(RegisterShadersEvent event) throws IOException {
        var id = new ResourceLocation(FeemaleCreeper.MOD_ID + ":creeper_logo");
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id, DefaultVertexFormat.POSITION_TEX),
                loadedShader -> shader = loadedShader);
    }

    public static void drawFace(GuiGraphics graphics, int left, int top, int width) {
        int size = Math.min(48, width);
        if (size <= 0 || shader == null) {
            return;
        }

        int right = left + size;
        int bottom = top + size;
        // Front face starts at (8, 8) and measures 8 by 8 on the 64 by 32 sheet.
        float u0 = 8.0F / 64;
        float u1 = 16.0F / 64;
        float v0 = 8.0F / 32;
        float v1 = 16.0F / 32;

        graphics.flush();
        RenderSystem.enableBlend();
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, CREEPER_TEXTURE);

        var matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matrix, left, bottom, 0).uv(u0, v1).endVertex();
        buffer.vertex(matrix, right, bottom, 0).uv(u1, v1).endVertex();
        buffer.vertex(matrix, right, top, 0).uv(u1, v0).endVertex();
        buffer.vertex(matrix, left, top, 0).uv(u0, v0).endVertex();
        BufferUploader.drawWithShader(buffer.end());
    }
}
