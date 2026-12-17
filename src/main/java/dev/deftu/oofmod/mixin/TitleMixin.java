package dev.deftu.oofmod.mixin;

import dev.deftu.oofmod.detect.DeathDetector;
import dev.deftu.oofmod.detect.WinDetector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21 {
import net.minecraft.network.chat.Component;
//?}
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else if >=1.21 {
/*import net.minecraft.client.gui.Gui;
*///?} else {
/*import net.minecraft.client.gui.GameGui;
*///?}

//? if >=26.2 {
@Mixin(Hud.class)
//?} else if >=1.21 {
/*@Mixin(Gui.class)
*///?} else {
/*@Mixin(GameGui.class)
*///?}
public class TitleMixin {
    //? if <1.9 {
    /*@Inject(method = "setTitles", at = @At("HEAD"))
    private void oofmod$onTitle(String title, String subtitle, int fadeInTicks, int durationTicks, int fadeOutTicks, CallbackInfo ci) {
        if (title != null) {
            WinDetector.onTitle(title);
            DeathDetector.onTitle(title);
        }
    }
    *///?} else {
    @Inject(method = "setTitle", at = @At("HEAD"))
    private void oofmod$onTitle(Component title, CallbackInfo ci) {
        String text = title.getString();
        WinDetector.onTitle(text);
        DeathDetector.onTitle(text);
    }
    //?}
}
