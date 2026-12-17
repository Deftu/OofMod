package dev.deftu.oofmod.mixin;

import dev.deftu.oofmod.detect.KillDetector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.9 {
/*import net.minecraft.client.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
*///?} else {
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
//?}

//? if <1.9 {
/*@Mixin(ClientPlayerInteractionManager.class)
*///?} else {
@Mixin(MultiPlayerGameMode.class)
//?}
public class AttackMixin {
    //? if <1.9 {
    /*@Inject(method = "attackEntity", at = @At("HEAD"))
    private void oofmod$onAttack(PlayerEntity player, Entity target, CallbackInfo ci) {
    *///?} else {
    @Inject(method = "attack", at = @At("HEAD"))
    private void oofmod$onAttack(Player player, Entity target, CallbackInfo ci) {
    //?}
        if (!player.isSpectator()) {
            KillDetector.onMelee(target);
        }
    }
}
