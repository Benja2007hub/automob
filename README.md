<p align="center">
  <img src="src/main/resources/assets/automob/icon.png" alt="Auto Mob icon" width="160">
</p>

<h1 align="center">Auto Mob</h1>

A Fabric mod for Minecraft 26.4 that left-clicks spawner mobs for you and eats when you get hungry.

It is not a kill aura. It only hits the mob your crosshair is on, using the game's normal left click, reach, swing and cooldown. It never turns your camera.

## Install

You need:

- Minecraft **26.4**
- [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api) for 26.4

Then:

1. Download the `automob` jar from [Releases](https://github.com/Benja2007hub/automob/releases).
2. Put it in your `mods` folder with Fabric API. Remove any older `automob` jar.
3. Start the game with your Fabric profile.

## How to use it

1. Stand at your spawner or grinder with your weapon in hand and some food in your hotbar.
2. Aim your crosshair where the mobs stand, such as the gap at their feet.
3. Press **K**. You'll see `Auto Mob: ON`.
4. Press **K** again to stop.

| Key | What it does |
| --- | --- |
| **K** | Turn Auto Mob on or off |
| **Right Shift** | Open the settings menu (**Esc** closes it) |

You can change both keys in Options → Controls → Key Binds, under Miscellaneous.

Auto Mob turns itself off when you leave a world, so press **K** again when you rejoin.

## Settings menu

Click a mob to turn it on or off. Highlighted mobs are the ones it will attack.

- **Enabled:** the same as pressing K
- **Auto Eat:** turn automatic eating on or off
- **All / None / Defaults:** change every mob at once

Your mob and Auto Eat choices are saved in `config/automob.json`. Attacking pauses while this menu is open.

## Mobs

| On by default | Off by default |
| --- | --- |
| Zombie, Skeleton, Spider, Cave Spider, Silverfish, Blaze, Magma Cube, Husk, Stray, Bogged, Slime, Breeze, Zombie Villager, Drowned | Creeper, Witch, Wither Skeleton, Enderman, Zombie Piglin, Iron Golem, Cow, Pig, Sheep, Chicken |

The mobs that are off by default are for servers with custom spawners. Baby mobs count as the same mob, so **Zombie** covers baby zombies too.

Auto Mob goes by the type of mob, so it also hits these mobs when they didn't come from a spawner.

## Auto eat

While Auto Mob is on, it starts eating at 7 drumsticks or lower and stops at 9. It uses the first food in your hotbar, then switches back to the slot you were on. It doesn't attack while eating.

It skips rotten flesh, spider eyes, poisonous potatoes, pufferfish, raw chicken, chorus fruit, golden apples and enchanted golden apples.

## Tabbing out

Auto Mob keeps running when you switch to another window. It also keeps running behind chat, and behind the Esc menu on servers.

In singleplayer, Esc pauses the whole game, so switch windows without pressing it.

## It isn't attacking

- Check that it's on (**K**) and that the mob is highlighted in the menu.
- Your crosshair has to be right on the mob, within normal reach, with no block in the way.
- It waits for your weapon to recharge fully between hits, so slow weapons hit less often.
- Close your inventory, chests and the settings menu.

## Server rules

Some servers ban auto-attack mods. Check the rules before you use it on one.

## Build it yourself

You need JDK 25.

```bash
bash gradlew build
```

On Windows, run `gradlew.bat build` instead.

The jar is saved in `build/libs`.

## License

CC0-1.0
