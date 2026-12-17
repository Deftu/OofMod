package dev.deftu.oofmod.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.deftu.oofmod.detect.KillDetector;
import dev.deftu.oofmod.detect.KillType;
import dev.deftu.oofmod.platform.Platform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if <1.9 {
/*import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
//?}

// These run for every entity event packet, so they watch the calls with @WrapWithCondition and always let them run,
// instead of @WrapOperation, which allocates on every call.
//? if <1.9 {
/*@Mixin(ClientPlayNetworkHandler.class)
*///?} else {
@Mixin(ClientPacketListener.class)
//?}
public class EntityEventMixin {
    @Unique
    private static final byte oofmod$HURT = 2;
    @Unique
    private static final byte oofmod$DEATH = 3;

    //? if <1.9 {
    /*@WrapWithCondition(method = "handleEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;doEvent(B)V"))
    private boolean oofmod$onEntityEvent(Entity entity, byte event) {
        // 1.8.9 only sends a bare hurt event, so KillDetector works out whether the local player caused it.
        if (event == oofmod$HURT) {
            KillDetector.onHurt(entity, null);
        } else if (event == oofmod$DEATH) {
            KillDetector.onDeath(entity);
        }
        return true;
    }
    *///?} else {
    @WrapWithCondition(method = "handleDamageEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;handleDamageEvent(Lnet/minecraft/world/damagesource/DamageSource;)V"))
    private boolean oofmod$onDamageEvent(Entity entity, DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker == null) {
            // Servers behind protocol translators often leave out who dealt the damage.
            KillDetector.onHurt(entity, null);
        } else if (attacker == Minecraft.getInstance().player) {
            KillType type = Platform.projectileType(source.getDirectEntity());
            KillDetector.onHurt(entity, type == null ? KillType.MELEE : type);
        }
        return true;
    }

    @WrapWithCondition(method = "handleEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;handleEntityEvent(B)V"))
    private boolean oofmod$onEntityEvent(Entity entity, byte event) {
        if (event == oofmod$DEATH) {
            KillDetector.onDeath(entity);
        }
        return true;
    }
    //?}
}
