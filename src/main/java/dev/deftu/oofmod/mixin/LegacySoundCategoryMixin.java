//? if <1.9 {
/*package dev.deftu.oofmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.deftu.oofmod.platform.CueSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/^*
 * Only added on 1.8.9, where sounds take their category from sounds.json, so OofMod's sounds follow the Players slider
 * like they do on newer versions.
 ^/
@Mixin(SoundEngine.class)
public class LegacySoundCategoryMixin {
    @ModifyExpressionValue(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundPool;getCategory()Lnet/minecraft/sounds/SoundSource;"))
    private SoundSource oofmod$playersCategory(SoundSource original, SoundInstance sound) {
        return sound instanceof CueSoundInstance ? SoundSource.PLAYERS : original;
    }
}
*///?}
