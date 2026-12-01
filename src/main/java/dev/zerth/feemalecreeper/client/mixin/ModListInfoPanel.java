package dev.zerth.feemalecreeper.client.mixin;

import com.mojang.blaze3d.vertex.Tesselator;
import dev.zerth.feemalecreeper.FeemaleCreeper;
import dev.zerth.feemalecreeper.client.CreeperModLogo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.client.gui.widget.ScrollPanel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraftforge.client.gui.ModListScreen$InfoPanel", remap = false)
abstract class ModListInfoPanel extends ScrollPanel {
    @Shadow
    @Final
    private ModListScreen this$0;

    protected ModListInfoPanel(Minecraft client, int width, int height, int top, int left) {
        super(client, width, height, top, left);
    }

    @Inject(method = "drawPanel", at = @At("HEAD"))
    private void feemaleCreeper$drawLogo(GuiGraphics graphics, int entryRight, int relativeY,
                                       Tesselator tessellator, int mouseX, int mouseY, CallbackInfo callback) {
        var selected = ((ModListSelection) this$0).feemaleCreeper$selectedMod();
        if (selected != null && FeemaleCreeper.MOD_ID.equals(selected.getInfo().getModId())) {
            CreeperModLogo.drawFace(graphics, left + 6, relativeY, width - 12);
        }
    }
}
