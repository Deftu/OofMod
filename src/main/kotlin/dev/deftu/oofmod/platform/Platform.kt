package dev.deftu.oofmod.platform

import dev.deftu.oofmod.detect.KillType
import dev.deftu.oofmod.sound.SoundChoice
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

//? if >=1.21 {
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.entity.projectile.Projectile
//?} else {
/*import net.minecraft.entity.FishingBobberEntity
import net.minecraft.entity.projectile.ThrownEntity
import net.minecraft.item.EggItem
import net.minecraft.item.EnderPearlItem
import net.minecraft.item.SnowballItem
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.projectile.arrow.AbstractArrow
import net.minecraft.world.entity.projectile.arrow.ThrownTrident
//?} else {
/*import net.minecraft.resources.ResourceLocation as Identifier
import net.minecraft.world.entity.projectile.AbstractArrow
*///?}
//? if >=1.21 <1.21.11
/*import net.minecraft.world.entity.projectile.ThrownTrident*/

object Platform {
    // How far from a hurt target a projectile can be and still count as what hit it.
    private const val PROJECTILE_RANGE = 2.5

    // Built-in sounds last a few seconds at most, so the last few started are the only ones that can still be playing.
    private const val TRACKED_SOUNDS = 16
    private val recentSounds = arrayOfNulls<SoundInstance>(TRACKED_SOUNDS)
    private var nextSlot = 0

    private val minecraft: Minecraft
        get() = Minecraft.getInstance()

    // Servers rename you in the tab list while you're nicked, and kill messages use that name.
    fun ownName(): String? {
        //? if >=1.21 {
        val user = minecraft.user
        val id = user.profileId ?: return user.name
        return minecraft.connection?.getPlayerInfo(id)?.profile?.name ?: user.name
        //?} else {
        /*val session = minecraft.getSession()
        val id = session.getProfile().getId() ?: return session.getUsername()
        return minecraft.connection?.getPlayerInfo(id)?.getProfile()?.getName() ?: session.getUsername()
        *///?}
    }

    fun isOwnPlayerDead(): Boolean {
        val player = minecraft.player ?: return false
        return player.health <= 0f
    }

    fun isOtherPlayer(entity: Any): Boolean = entity is Player && entity !== minecraft.player

    fun playerName(entity: Any): String? {
        //? if >=1.21 {
        return (entity as? Player)?.gameProfile?.name
        //?} else {
        /*return (entity as? Player)?.getGameProfile()?.getName()
        *///?}
    }

    /** What kind of projectile [direct] is, or null when it's the attacker itself */
    @JvmStatic
    fun projectileType(direct: Any?): KillType? = when (direct) {
        //? if >=1.21 {
        is FishingHook -> KillType.ROD

        is ThrownTrident -> KillType.THROWABLE

        is AbstractArrow -> KillType.BOW

        is Projectile -> KillType.THROWABLE

        //?} else {
        /*is FishingBobberEntity -> KillType.ROD
        is AbstractArrow -> KillType.BOW
        is ThrownEntity -> KillType.THROWABLE
        *///?}
        else -> null
    }

    /** Guesses which of the local player's projectiles hurt [target], for servers that don't say who dealt damage */
    fun rangedHitOn(target: Any): KillType? {
        val entity = target as? Entity ?: return null
        val player = minecraft.player ?: return null
        for (nearby in entitiesNear(entity) ?: return null) {
            val type = projectileType(nearby) ?: continue
            if (isOwnedBy(nearby, player)) return type
        }

        return null
    }

    private fun entitiesNear(entity: Entity): List<Entity>? {
        //? if >=1.21 {
        val level = minecraft.level ?: return null
        return level.getEntities(entity, entity.boundingBox.inflate(PROJECTILE_RANGE))
        //?} else {
        /*val world = minecraft.level ?: return null
        return world.getEntities(entity, entity.boundingBox.grown(PROJECTILE_RANGE, PROJECTILE_RANGE, PROJECTILE_RANGE))
        *///?}
    }

    private fun isOwnedBy(projectile: Entity, player: Player): Boolean {
        //? if >=1.21 {
        return (projectile as Projectile).owner === player
        //?} else {
        /*return when (projectile) {
            is AbstractArrow -> projectile.shooter === player
            is FishingBobberEntity -> projectile.thrower === player
            // Thrown items don't know their thrower on 1.8.9, so holding one is the best hint.
            else -> player.mainHandItem?.getItem().let { it is SnowballItem || it is EggItem || it is EnderPearlItem }
        }
        *///?}
    }

    /** The Players volume after Master, which every OofMod sound follows */
    fun playersVolume(): Float {
        val options = minecraft.options
        //? if >=1.21 {
        return options.getSoundSourceVolume(SoundSource.MASTER) * options.getSoundSourceVolume(SoundSource.PLAYERS)
        //?} else {
        /*return options.getSoundCategoryVolume(SoundSource.MASTER) * options.getSoundCategoryVolume(SoundSource.PLAYERS)
        *///?}
    }

    fun play(sound: SoundChoice, volume: Float, pitch: Float) {
        //? if >=1.21 {
        val instance = SimpleSoundInstance(
            Identifier.withDefaultNamespace(sound.id), SoundSource.PLAYERS, volume, pitch, SoundInstance.createUnseededRandom(),
            false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true
        )
        minecraft.soundManager.play(instance)
        //?} else {
        /*val instance = CueSoundInstance(Identifier(sound.legacyId), volume, pitch)
        minecraft.getSoundManager().play(instance)
        *///?}
        recentSounds[nextSlot] = instance
        nextSlot = (nextSlot + 1) % TRACKED_SOUNDS
    }

    fun stopSounds() {
        for (i in recentSounds.indices) {
            val instance = recentSounds[i] ?: continue
            //? if >=1.21 {
            minecraft.soundManager.stop(instance)
            //?} else {
            /*minecraft.getSoundManager().stop(instance)
            *///?}
            recentSounds[i] = null
        }
    }
}
