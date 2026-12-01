package dev.zerth.feemalecreeper.client.mixin;

import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.client.gui.widget.ModListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ModListScreen.class, remap = false)
public interface ModListSelection {
    @Accessor("selected")
    ModListWidget.ModEntry feemaleCreeper$selectedMod();
}
