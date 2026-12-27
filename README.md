# GTNH Day Mods

Small add-on mods for [GregTech: New Horizons](https://www.gtnewhorizons.com/) (GTNH), the Minecraft 1.7.10 modpack.
Each mod solves one concrete problem. All of them live in this one repository, and each one is built into its own jar, so
you only install what you want.

This is a hobby project. It is not part of GTNH and not made or endorsed by the GTNH team.

## Mods

| Mod | Version | What it does | Needs |
|---|---|---|---|
| [Day IO Plug](projects/003_io_plug/docs/README.md) | 0.4.0 | Connects any machine with an inventory or tank to pipes, even the Bricked Blast Furnace and the Coke Oven | Day Lib |
| [Day Lib](projects/000_lib/docs/README.md) | 0.11.0 | Shared library for my GTNH Day mods. Install it when one of them asks for it | |

## Installing

Built for and tested with **GTNH 2.9.3**. Everything else the mods need, such as GregTech, is already in the pack.

1. Build the jars as described below.
2. Put the jar of the mod you want into the `mods` folder of your instance, together with Day Lib if the table says so.
3. Restart the game.

Make a backup of your world first. If you remove a mod later, its blocks and items are gone.

## Building

You need a JDK 17 or newer. The first build downloads Gradle, Minecraft, Forge and GregTech, so it takes a while.

Build Day Lib first, because the other mods are built against its jar:

```bash
cd projects/000_lib
./gradlew build

cd ../003_io_plug
./gradlew build
```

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
