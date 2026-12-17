//? if <1.9 {
/*package dev.deftu.oofmod.platform

import net.minecraft.client.sound.instance.AbstractSoundInstance
import net.minecraft.client.sound.instance.SoundInstance
import net.minecraft.resource.Identifier

/^* A sound that isn't placed in the world. It plays in the Players category, wherever sounds.json files it ^/
class CueSoundInstance(id: Identifier, volume: Float, pitch: Float) : AbstractSoundInstance(id) {
    init {
        this.volume = volume
        this.pitch = pitch
        this.attenuation = SoundInstance.Attenuation.NONE
    }
}
*///?}
