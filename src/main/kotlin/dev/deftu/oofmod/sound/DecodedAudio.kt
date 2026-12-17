package dev.deftu.oofmod.sound

import javax.sound.sampled.AudioFormat

class DecodedAudio(val format: AudioFormat, val data: ByteArray, val truncated: Boolean)
