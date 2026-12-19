//? if <1.9 {
/*package dev.deftu.oofmod.platform

import net.minecraft.client.resources.sounds.AbstractSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.resources.ResourceLocation

/^* A sound that isn't placed in the world. It plays in the Players category, wherever sounds.json files it ^/
class CueSoundInstance(id: ResourceLocation, volume: Float, pitch: Float) : AbstractSoundInstance(id) {
    init {
        this.volume = volume
        this.pitch = pitch
        this.attenuation = SoundInstance.Attenuation.NONE
    }
}
*///?}
