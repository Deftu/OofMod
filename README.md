# OofMod

Plays a sound when you get a kill, die or win a game in Minecraft.

---

[![Discord Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/social/discord-singular_64h.png)](https://discord.gg/ubpYRpUknB)
[![Ko-Fi Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/donate/kofi-singular_64h.png)](https://go.deftu.dev/kofi)
[![Modrinth Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/modrinth_64h.png)](https://modrinth.com/mod/9TE1LEsK)

---

## What it does

### Kills
When you kill another player, OofMod plays a sound. It remembers what you last hit them with, so melee, bow, fishing rod and throwable kills can each have their own sound. A kill type without one plays the kill sound.

Some kills get a sound of their own:
- Final kills, when chat says FINAL KILL, like in Bed Wars.
- Multi kills, when your next kill comes within a few seconds.
- Kill streaks, every few kills without dying.

Each kill in a streak plays a little higher than the last. You can count mob kills too, if you turn it on.

### Deaths
The death sound plays when your health hits zero, when a death message in chat names you, or when the server shows a YOU DIED title.

### Wins
The win sound plays when a game ends with a VICTORY, YOU WIN or WINNER title, or when chat lists you as a winner.

### Servers
OofMod knows the kill, death and win messages from vanilla Minecraft, Hypixel, Hoplite, MCC Island and servers that word them the same way. That includes the kill message themes in Bed Wars, SkyWars and Duels.

For any other server, add its messages on the Servers page of the settings. Type each one the way it shows in chat, with `{killer}` and `{victim}` where the names go. You can paste a line from chat into the test box to see what OofMod makes of it.

If a message still doesn't match, a kill counts when chat names both of you within 10 seconds of your last hit.

### Sounds
Each sound can be one of 15 Minecraft sounds, a sound file of your own (OGG, MP3, FLAC, WAV, AIFF or AU), or a random file from a folder. Each one has its own volume and pitch, and a Play button so you can hear it. Turn on Vary the pitch if you don't want repeats to sound the same. To cut a sound short, press Stop or set a Stop sounds key.

OofMod is off until you turn it on. By default, kills play Minecraft's hurt sound and wins play the level up sound. Sounds follow your Master and Players volume.

## Requirements
- Fabric Loader, or Ornithe on 1.8.9
- [OneConfig][oneconfig]
- Fabric Language Kotlin

Settings are in the OneConfig menu. Run `/oofmod` to open them.

## Supported versions
1.8.9, 1.21.1, 1.21.11, 26.1, 26.2, 26.3 and 26.4.

---

## Credits

- [Powns](https://powns.dev)
  - The original OofMod, which this mod carries on [with their permission](.github/permission.png)

---

[![BisectHosting](https://www.bisecthosting.com/partners/custom-banners/8fb6621b-811a-473b-9087-c8c42b50e74c.png)](https://go.deftu.dev/bisect)

---

**This project is licensed under [AGPL-3.0-or-later][agpl]**

**&copy; 2026 Deftu**

[oneconfig]: https://modrinth.com/mod/oneconfig
[agpl]: https://www.gnu.org/licenses/agpl-3.0.en.html
