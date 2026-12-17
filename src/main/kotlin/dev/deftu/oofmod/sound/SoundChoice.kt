package dev.deftu.oofmod.sound

/** Minecraft's own sounds that can be picked for any event, or a sound file of the player's own */
enum class SoundChoice(val label: String, val id: String, val legacyId: String) {
    HURT("Player hurt", "entity.player.hurt", "game.player.hurt"),
    DING("Ding (arrow hit)", "entity.arrow.hit_player", "random.successful_hit"),
    ORB("Experience orb", "entity.experience_orb.pickup", "random.orb"),
    LEVEL_UP("Level up", "entity.player.levelup", "random.levelup"),
    PLING("Note block pling", "block.note_block.pling", "note.pling"),
    ANVIL("Anvil", "block.anvil.land", "random.anvil_land"),
    EXPLOSION("Explosion", "entity.generic.explode", "random.explode"),
    FIREWORK("Firework blast", "entity.firework_rocket.blast", "fireworks.blast"),
    TWINKLE("Firework twinkle", "entity.firework_rocket.twinkle", "fireworks.twinkle"),
    THUNDER("Thunder", "entity.lightning_bolt.thunder", "ambient.weather.thunder"),
    VILLAGER("Villager no", "entity.villager.no", "mob.villager.no"),
    GHAST("Ghast scream", "entity.ghast.scream", "mob.ghast.scream"),
    CAT("Cat meow", "entity.cat.ambient", "mob.cat.meow"),
    WITHER("Wither spawn", "entity.wither.spawn", "mob.wither.spawn"),
    DRAGON("Ender dragon growl", "entity.ender_dragon.growl", "mob.enderdragon.growl"),
    FILE("Sound file", "", ""),
    FOLDER("Random from a folder", "", ""),
}
