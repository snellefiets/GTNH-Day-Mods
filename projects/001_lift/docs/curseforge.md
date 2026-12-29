# CurseForge page: Day Lift

Made from the guide by a script, so both always say the same. Change the guide, not this file.

## Project

| Field | Value |
|---|---|
| Page | https://www.curseforge.com/minecraft/mc-mods/day-lift |
| Name | Day Lift |
| Summary | For GregTech: New Horizons (GTNH): a steam-powered elevator on rails: ride it up walls and around corners, or call it with a button. |
| Main category | Technology |
| More categories | Player Transport |
| License | MIT License |
| Source | https://github.com/snellefiets/GTNH-Day-Mods |
| Issues | https://github.com/snellefiets/GTNH-Day-Mods/issues |
| Logo | images/logo.png |
| Pictures, in this order | ride-up-the-house.jpg, steam-power-unit.jpg, around-the-corner.jpg |

## Description

Paste into the description field in Markdown mode.

````markdown
**Made for the modpack [GregTech: New Horizons](https://www.curseforge.com/minecraft/modpacks/gt-new-horizons) (GTNH), tested with version 2.9.3. It does not work in plain Minecraft.**

Stop climbing ladders. Get on, hold W and ride up the outside of your base at twice your walking speed. Steam powers it,
and a button on every floor calls it to you.

![House with a Day Lift on its front, a player riding up between two floors](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/001_lift/docs/images/ride-up-the-house.jpg)

## How to use it

1. **Lay the track.** Guide Rails are full blocks, so build them into the wall. Right-click the track with a Guide Rail,
   Edge or Junction to add it at the end. Keep 2 blocks clear in front of the rails, or above them in a floor.
2. **Add a stop on every floor:** a Guide Rail with Button instead of a normal one, in the first block above the floor.
3. **Place a Steam Power Unit** from Day Lib beside, behind, above or below any rail and connect a steam pipe. Keep
   the block next to its vent, the grille, free.
4. **Hang the Lift Platform** on the front of a rail with a right-click. Each track takes one.
5. **Ride:** right-click the platform to get on. W and S move it up and down or ahead and back, A and D left and right. Let
   go to stop, sneak to get off.
6. **Call it:** right-click a button.

![Coal boiler, pipe and Steam Power Unit in a niche, right beside the bottom rail](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/001_lift/docs/images/steam-power-unit.jpg)

## Feature list

- **Rides in every direction:** up walls, across floors and over roofs.
- **Goes around corners.** An Outer Edge leads around the outside, or from a wall onto the roof. An Inner Edge leads
  through an inside corner, such as from floor to wall.
- **Branches:** a Junction connects rails on all four sides.
- **Comes when you call.** Every button brings the platform to its floor.
- **Tells you what is missing.** It does not move? Point at a button to read why.

![House with a wing: the track goes up the wall and over the roof, a branch leads through the corner to the wing](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/001_lift/docs/images/around-the-corner.jpg)

## Good to know

- **Available from the Steam Age:** everything is crafted by hand.
- **Length:** one Steam Power Unit for every 64 rails.
- **Steam:** 80 L per second while it moves. If it runs out, the platform crawls to the next button.
- **Settings:** `config/daylift.cfg` sets speed, steam use and rails per Steam Power Unit.

## Items in this mod

This mod contains the following items:

- **Guide Rail**
- **Guide Rail with Button**
- **Guide Rail Junction**
- **Guide Rail Outer Edge**
- **Guide Rail Inner Edge**
- **Lift Platform**

---

Version 0.6.0 · GTNH 2.9.3 · tested in singleplayer · needs [Day Lib](https://www.curseforge.com/minecraft/mc-mods/day-lib) · [Changelog](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/001_lift/docs/CHANGELOG.md)

Written with the help of AI, checked and played by me. [How these mods are made](https://github.com/snellefiets/GTNH-Day-Mods#how-these-mods-are-made) · [Guide and source](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/001_lift/docs/README.md) · [Report a problem](https://github.com/snellefiets/GTNH-Day-Mods/issues)
````

## Each file

| Field | Value |
|---|---|
| Display name | Day Lift 0.6.0 |
| Game version | 1.7.10 |
| Mod loader | Forge |
| Related projects, all as required dependency | Day Lib · Gretech 5 Unofficial GTNH (1702647) · GTNHLib (688894) |

Changelog for 0.6.0:

````markdown
- First public version.
````
