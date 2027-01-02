# GTNH Day Mods

Small add-on mods for [GregTech: New Horizons](https://www.gtnewhorizons.com/) (GTNH), the Minecraft 1.7.10 modpack.
Each mod solves one concrete problem. All of them live in this one repository, and each one is built into its own jar, so
you only install what you want.

This is a hobby project. It is not part of GTNH and not made or endorsed by the GTNH team.

## Mods

| Mod | Version | What it does | Needs |
|---|---|---|---|
| [Day Block Labels](projects/012_block_labels/docs/README.md) | 0.8.1 | Put flat item icons on chests and any other block, so you can see what belongs where without opening anything | |
| [Day Crafting Station](projects/007_crafting_station/docs/README.md) | 0.5.1 | Your Crafting Station from Tinkers' Construct uses every chest that touches it, even diagonally, not just one | |
| [Day Creatures](projects/016_creatures/docs/README.md) | 0.14.0 | Squirrels, deer, foxes, otters, owls and other animals that look for food, hunt, hide and raise their young | Day Lib |
| [Day Dining Table](projects/009_dining_table/docs/README.md) | 0.1.4 | A table that feeds you at the push of a button, always with the food you had least often lately | |
| [Day Hoppy](projects/010_hopper_plus/docs/README.md) | 0.2.4 | A hopper that works in any direction, even upwards, and pulls from the block you place it on | |
| [Day IO Plug](projects/003_io_plug/docs/README.md) | 0.4.0 | Connects any machine with an inventory or tank to pipes, even the Bricked Blast Furnace and the Coke Oven | Day Lib |
| [Day Lift](projects/001_lift/docs/README.md) | 0.6.0 | A steam-powered elevator on rails: ride it up walls and around corners, or call it with a button | Day Lib |
| [Day Light Ball](projects/005_light_ball/docs/README.md) | 0.1.9 | A throwable light: see into dark caves, shafts and lakes without placing a torch | |
| [Day Outfit Chest](projects/023_outfit_chest/docs/README.md) | 0.2.1 | Stores everything you carry and wear with one click, and puts every piece back into its old slot with another | Day Lib |
| [Day Tool Station](projects/006_tool_station/docs/README.md) | 0.1.7 | Repairs Tinkers' Construct tools in one go: three buttons in the Tool Station take as many ingots as you want | |
| [Day Water Flows](projects/002_water_flows/docs/README.md) | 0.11.0 | Real, finite water: it flows downhill in eight levels, collects at the lowest point and never just disappears | Day Lib |
| [Day Lib](projects/000_lib/docs/README.md) | 0.21.0 | Shared library for my GTNH Day mods. Install it when one of them asks for it | |

### For plain Minecraft

This one is for people who do not play GTNH. It does not run in the modpack.

| Mod | Version | What it does | Needs |
|---|---|---|---|
| [Day Creatures MC](projects/016_creatures/mc/docs/README.md) | 0.14.0 | The animals of Day Creatures for Minecraft 26.4.1 | Fabric Loader |

## Installing

Built for and tested with **GTNH 2.9.3**. Everything else the mods need, such as GregTech, is already in the pack. Only Day
Creatures MC is for plain Minecraft, its guide says how to install it.

1. Download the jars from [CurseForge](https://www.curseforge.com/members/snellefiets/projects), or build them as described below.
2. Put the jar of the mod you want into the `mods` folder of your instance, together with Day Lib if the table says so.
3. Restart the game.

Make a backup of your world first. If you remove a mod later, its blocks and items are gone.

## Building

You need a JDK 17 or newer. The first build downloads Gradle, Minecraft, Forge and GregTech, so it takes a while.

Build a mod in its own folder:

```bash
cd projects/005_light_ball
./gradlew build
```

If the table says that a mod needs Day Lib, build `projects/000_lib` first, because the mod is built against its jar.
Day Creatures is in `projects/016_creatures/gtnh`, Day Creatures MC in `projects/016_creatures/mc`.

`main` is where the work goes on, so it can be ahead of CurseForge. The code of each uploaded version has a tag, for example
`day-lift-0.6.0`.

On Windows, use `.\gradlew` instead of `./gradlew`. The finished jar is in `build/libs` of each mod. Take the one without
`-dev` or `-sources` in its name.

## How these mods are made

The mods are made with a **spec-driven development** flow:

1. Every feature starts as a written spec: what it should do, how it behaves in edge cases, and what it leaves alone.
2. Open questions are settled before anything is built.
3. The spec becomes a plan, and the plan becomes code. The code is written with the help of AI.
4. The result is tested against the spec in the game.

The ideas and decisions are mine. I check the results myself, everything is tested on my instructions, and I use the mods
in my own GTNH world.

## Feedback

Bugs, ideas and questions are welcome in the [issues](https://github.com/snellefiets/GTNH-Day-Mods/issues). So far the mods
are tested in singleplayer, so feedback from servers is especially welcome.

If something breaks while one of these mods is installed, please report it here and not to the GTNH team.

## License

[MIT](LICENSE)
