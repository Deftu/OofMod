//? if <1.9 {
/*package dev.deftu.oofmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.deftu.oofmod.platform.CueSoundInstance;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.sound.system.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/^*
 * Only added on 1.8.9, where sounds take their category from sounds.json, so OofMod's sounds follow the Players slider
 * like they do on newer versions.
 ^/
@Mixin(SoundEngine.class)
public class LegacySoundCategoryMixin {
    @ModifyExpressionValue(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundPool;getCategory()Lnet/minecraft/client/sound/SoundCategory;"))
    private SoundCategory oofmod$playersCategory(SoundCategory original, @Local(argsOnly = true) SoundInstance sound) {
        return sound instanceof CueSoundInstance ? SoundCategory.PLAYERS : original;
    }
}
*///?}
