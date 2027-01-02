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
| Pictures, in this order | station-with-labelled-chests.jpg, recipe-with-plus.png, tabs-with-names-and-icons.png |

## Description

Paste into the description field in Markdown mode.

````markdown
**Made for the modpack [GregTech: New Horizons](https://www.curseforge.com/minecraft/modpacks/gt-new-horizons) (GTNH), tested with version 2.9.3. It does not work in plain Minecraft.**

A Crafting Station only reaches into a single chest, so you collect from all the others yourself. With this
mod it uses every chest that touches it. Shift-click the plus of a recipe in NEI, and the ingredients come from all of them.

![Crafting Station with seven chests around it, each with a Block Label that shows what is inside](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/007_crafting_station/docs/images/station-with-labelled-chests.jpg)

## How to use it

1. **Put your storage around the station:** beside, above, below or diagonally. Chests of all kinds, drawers and
   barrels count.
2. **Open the station.** Tabs below the window switch between All, one sorted list of everything, and each single chest.
3. **Pick a recipe in NEI.** The list beside it says 23 / 4: you have 23 and need 4. Red means not enough.
4. **Shift-click the plus.** The grid fills up for as many rounds as possible.
5. **Right-click a tab** to make it the main chest, marked with a star. It takes leftovers.

![Recipe of Creosote Balls in NEI with the list You have beside it](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/007_crafting_station/docs/images/recipe-with-plus.png)

## Feature list

- **Recipes from NEI fetch their own ingredients** from your inventory and all chests.
- **Block Labels show up in the window.** Mark a chest with Day Block Labels, and its tab shows the same icons. A name you
  enter at the label replaces "Iron Chest" in the heading and when you point at the tab.
- **See how many you have.** Point at any item to see the total of your inventory and all chests.
- **Craft from the quest book.** The small book in every crafting window opens it, and the plus works for its recipes.
- **A tab for each chest,** and one main chest.
- **Full buckets stack up to 16,** but only in the crafting grid.

![Window with the tab of the iron chest open: its heading says Metals, and the tabs show the icons of the Block Labels](https://raw.githubusercontent.com/snellefiets/GTNH-Day-Mods/main/projects/007_crafting_station/docs/images/tabs-with-names-and-icons.png)

## Good to know

- **Works from your first Crafting Station on.**
- **Only chests touching the station count.** One half of a double chest is enough. Machines, furnaces and
  hoppers do not count.
- **Settings:** `config/daycraftingstation.cfg` lists blocks that always (`immer`) or never (`nie`) count.

## Dependencies

- **GregTech: New Horizons 2.9.3** (required). The modpack this mod is made for.
- **[Day Block Labels](https://github.com/snellefiets/GTNH-Day-Mods/tree/main/projects/012_block_labels) 0.6.0 or newer** (optional). Its icons and names show up in the window.

## Items in this mod

This mod adds no items.

---

Version 0.5.1 · GTNH 2.9.3 · tested in singleplayer · [Changelog](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/007_crafting_station/docs/CHANGELOG.md)

Written with the help of AI, checked and played by me. [How these mods are made](https://github.com/snellefiets/GTNH-Day-Mods#how-these-mods-are-made) · [Guide and source](https://github.com/snellefiets/GTNH-Day-Mods/blob/main/projects/007_crafting_station/docs/README.md) · [Report a problem](https://github.com/snellefiets/GTNH-Day-Mods/issues)
````

## Each file

| Field | Value |
|---|---|
| Display name | Day Crafting Station 0.5.1 |
| Game version | 1.7.10 |
| Mod loader | Forge |
| Related projects, all as required dependency | GTNHLib (688894) |

Changelog for 0.5.1:

````markdown
- Tabs and heading show the names and icons of the Block Labels on your chests, if Day Block Labels is installed.
- Every item shows how many you have, in your inventory and in all chests around the station. Beside a recipe, a list shows it for each ingredient.
- A small book in every crafting window opens the quest book, and recipes from there go straight into the grid.
- The tabs stay below the window when another mod makes it higher.
````
