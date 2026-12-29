# CurseForge page: Day Water Flows

Made from the guide by a script, so both always say the same. Change the guide, not this file.

## Project

| Field | Value |
|---|---|
| Page | https://www.curseforge.com/minecraft/mc-mods/day-water-flows |
| Name | Day Water Flows |
| Summary | For GregTech: New Horizons (GTNH): real, finite water: it flows downhill in eight levels, collects at the lowest point and never just disappears. |
| Main category | Technology |
| More categories | Energy, Fluid, and Item Transport |
| License | MIT License |
| Source | https://github.com/snellefiets/GTNH-Day-Mods |
| Issues | https://github.com/snellefiets/GTNH-Day-Mods/issues |
| Logo | images/logo.png |
| Pictures, in this order | broken-dam-floods-the-valley.jpg, eight-levels.jpg, pump-from-lake-to-field.jpg |

## Description

Paste into the description field in Markdown mode.

````markdown
**Made for the modpack [GregTech: New Horizons](https://www.curseforge.com/minecraft/modpacks/gt-new-horizons) (GTNH), tested with version 2.9.3. It does not work in plain Minecraft.**

Block a Minecraft waterfall with a stone and the water below vanishes, while the spring above stays full. Not here: water
in the Overworld is finite and flows. What runs downhill is missing from the lake.

![The dam is broken, and the lake behind it runs out into the valley](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/002_water_flows/docs/images/broken-dam-floods-the-valley.jpg)

## How to use it

1. **Back up an existing world.** The mod closes leaks in lakes once and permanently, with dirt, sandstone or stone,
   even in your base.
2. **Open the world.** A window asks what should flow. Nothing moves until you click Done.
3. **Fill a bucket.** In shallow water it collects the levels nearby.
4. **Wipe up puddles** with the Mop Bucket. Sneak-right-click empties it.

## Feature list

- **Finite water in eight levels.** A full block is one bucket. Lakes sink, and a poured bucket becomes a puddle.
- **Blocks placed in water** push it aside.
- **Water seeps** past pipes, fences, ladders and open doors. Full blocks, glass, stairs, slabs and closed doors
  hold. A GregTech cover on its wet side seals a pipe.
- **Creosote flows too.** Other liquids and dimensions stay unchanged.
- **Shallow water** slows you less, and you can jump normally.
- **Rails no longer wash away,** and Steve's Carts drill through water.
- **The GregTech Pump** empties shallow water too.
- **A Fluid Intake** pumps water uphill with steam.
- **A Mop Bucket** wipes up puddles.
- **`/water seal`** closes leaks.

![Eight blocks of water side by side, from 1/8 to 8/8](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/002_water_flows/docs/images/eight-levels.jpg)

## Pumping with steam

A Fluid Intake sucks up water or creosote at its opening. GregTech fluid pipes carry it to a Fluid Outlet. A wrench turns
both openings. Put a Steam Power Unit from Day Lib against the intake, connect steam and keep its vent free. Each unit
moves 125 L per second for 16 L of steam, up to four fit. Not running? Look at the intake to see why.

![Fluid Intake with steam at the lake, a pipe up the wall and the Fluid Outlet at a wheat field on top](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/002_water_flows/docs/images/pump-from-lake-to-field.jpg)

## Good to know

- **Available from the Steam Age.**
- **Lake running out?** `/water seal` closes leaks up to 3 chunks around you, even gaps in dams. Without cheats, use “Seal
  leaks first” in the settings.
- **Settings:** Esc, Mod Options, Day Water Flows, Config.

## Items in this mod

This mod contains the following items:

- **Fluid Intake**
- **Fluid Outlet**
- **Mop Bucket**

---

Version 0.11.0 · GTNH 2.9.3 · tested in singleplayer · needs [Day Lib](https://www.curseforge.com/minecraft/mc-mods/day-lib) · [Changelog](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/002_water_flows/docs/CHANGELOG.md)

Written with the help of AI, checked and played by me. [How these mods are made](https://github.com/snellefiets/GTNH-Day-Mods#how-these-mods-are-made) · [Guide and source](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/002_water_flows/docs/README.md) · [Report a problem](https://github.com/snellefiets/GTNH-Day-Mods/issues)
````

## Each file

| Field | Value |
|---|---|
| Display name | Day Water Flows 0.11.0 |
| Game version | 1.7.10 |
| Mod loader | Forge |
| Related projects, all as required dependency | Day Lib · Gretech 5 Unofficial GTNH (1702647) · GTNHLib (688894) |

Changelog for 0.11.0:

````markdown
- New: water and creosote seep slowly past blocks with gaps, such as pipes, fences, ladders and open doors. Full blocks,
  glass, stairs, slabs, leaves and closed doors hold. On a GregTech pipe, a cover on the wet side stops it.
- In existing worlds a window asks you once more, and nothing seeps until you click Done. “Seal leaks first” closes such spots
  at lakes and large pools, even in your base. `/water seal` finds them too.
- New settings: switch the leaking off, change its speed, or choose which blocks leak.
- Needs Day Lib 0.16.0 or newer.
````
