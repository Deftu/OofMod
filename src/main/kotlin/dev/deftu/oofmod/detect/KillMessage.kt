package dev.deftu.oofmod.detect

/** A kill read from chat. [victim] is null when the message doesn't name one, and [type] when it doesn't say how. */
class KillMessage(val victim: String?, val killer: String, val final: Boolean, val type: KillType?)
