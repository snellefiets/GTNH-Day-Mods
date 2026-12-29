# CurseForge page: Day Crafting Station

Made from the guide by a script, so both always say the same. Change the guide, not this file.

## Project

| Field | Value |
|---|---|
| Page | https://www.curseforge.com/minecraft/mc-mods/day-crafting-station |
| Name | Day Crafting Station |
| Summary | For GregTech: New Horizons (GTNH): your Crafting Station from Tinkers' Construct uses every chest that touches it, even diagonally, not just one. |
| Main category | Storage |
| More categories | Utility & QoL |
| License | MIT License |
| Source | https://github.com/snellefiets/GTNH-Day-Mods |
| Issues | https://github.com/snellefiets/GTNH-Day-Mods/issues |
| Logo | images/logo.png |
| Pictures, in this order | station-with-five-storages.jpg, five-rounds-of-creosote-balls.png |

## Description

Paste into the description field in Markdown mode.

````markdown
**Made for the modpack [GregTech: New Horizons](https://www.curseforge.com/minecraft/modpacks/gt-new-horizons) (GTNH), tested with version 2.9.3. It does not work in plain Minecraft.**

A Crafting Station only reaches into a single chest, so before crafting you collect the ingredients from all the others. With
this mod it uses every chest that touches it. Shift-click the plus in NEI, and the ingredients come from all
of them at once.

![Crafting Station with drawers and a barrel beside it and three chests above, two of them diagonally](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/007_crafting_station/docs/images/station-with-five-storages.jpg)

## How to use it

1. **Put your storage around the station:** beside, above, below or diagonally. Chests of all kinds count, even
   Forestry's Apiarist's Chest, and so do drawers and barrels.
2. **Open the station.** With two or more chests there are tabs below the window: All shows everything in one sorted list,
   the others show one chest each, with all its slots. Point at a tab to see where that chest stands and how full it is.
3. **Shift-click the plus** of a recipe in NEI. It sets up as many rounds as your ingredients allow.
4. **Right-click a tab** to make it the main chest. It gets a star and takes back what is in no other chest or no
   longer fits there.

![Window with the tab All open: five rounds of Creosote Balls in the grid, the gold chest is the main chest](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/007_crafting_station/docs/images/five-rounds-of-creosote-balls.png)

## Feature list

- **All chests around the station work together.** A recipe takes its ingredients from every one of them.
- **A tab for each chest.** Click it to see only that chest, or All for everything.
- **A main chest of your choice** takes back what fits nowhere else.
- **Full buckets stack up to 16,** and so do other filled containers that normally never stack, but only in the crafting
  grid. One shift-click sets up several rounds of Creosote Balls.

## Good to know

- **Available from your first Crafting Station on.**
- **Only chests touching the station count.** A double chest counts if one half touches the station.
- **Machines, furnaces and hoppers** do not count.
- **Shift-clicking an item in your inventory** puts it into the chest of the open tab. With All open, it joins the same item
  or else goes to the main chest. Without one, it stays with you.
- **Settings:** `config/daycraftingstation.cfg` lists blocks that always count as storage (`immer`) or never (`nie`).

## Items in this mod

This mod adds no items.

---

Version 0.3.1 · GTNH 2.9.3 · tested in singleplayer · [Changelog](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/007_crafting_station/docs/CHANGELOG.md)

Written with the help of AI, checked and played by me. [How these mods are made](https://github.com/snellefiets/GTNH-Day-Mods#how-these-mods-are-made) · [Guide and source](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/007_crafting_station/docs/README.md) · [Report a problem](https://github.com/snellefiets/GTNH-Day-Mods/issues)
````

## Each file

| Field | Value |
|---|---|
| Display name | Day Crafting Station 0.3.1 |
| Game version | 1.7.10 |
| Mod loader | Forge |
| Related projects, all as required dependency | GTNHLib (688894) |

Changelog for 0.3.1:

````markdown
- First public version.
````
