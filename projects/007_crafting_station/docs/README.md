# Day Crafting Station

> Your Crafting Station from Tinkers' Construct uses every chest that touches it, even diagonally, not just one.

A Crafting Station only reaches into a single chest, so before crafting you collect the ingredients from all the others. With
this mod it uses every chest that touches it. Shift-click the plus of a recipe in NEI, and the ingredients come from your
inventory and all those chests.

![Crafting Station with drawers and a barrel beside it and three chests above, two of them diagonally](images/station-with-five-storages.jpg)

## How to use it

1. **Put your storage around the station:** beside, above, below or diagonally. Chests of all kinds count, even
   Forestry's Apiarist's Chest, and so do drawers and barrels.
2. **Open the station.** With two or more chests there are tabs below the window: All shows everything in one sorted list,
   the others one chest each. Point at a tab to see where that chest stands and how full it is.
3. **Pick a recipe in NEI and shift-click its plus.** The grid fills up from your inventory and all chests.
4. **Right-click a tab** to make it the main chest. It gets a star and takes whatever has no place in the others.

![Recipe of Creosote Balls in NEI, plus at the bottom right](images/recipe-with-plus.png)

![Window with the tab All open: five rounds of Creosote Balls in the grid, the gold chest is the main chest](images/five-rounds-of-creosote-balls.png)

Here 4 buckets and 8 Wood Pulp came from the inventory, the rest from two chests.

## Feature list

- **Recipes from NEI fetch their own ingredients.** One shift-click takes them from your inventory and every chest, for
  as many rounds as possible.
- **All chests work together** in one window.
- **A tab for each chest.**
- **A main chest of your choice** for everything else.
- **Full buckets stack up to 16,** and so do other filled containers that normally don't, but only in the crafting
  grid.

## Good to know

- **Works with your very first Crafting Station.**
- **Only chests touching the station count.** A double chest counts if one half touches the station.
- **Machines, furnaces and hoppers** do not count.
- **Shift-clicking an item in your inventory** puts it into the chest of the open tab. With All open, it joins the same item
  or else goes to the main chest. Without one, it stays with you.
- **Settings:** `config/daycraftingstation.cfg` lists blocks that always count as storage (`immer`) or never (`nie`).

## Items in this mod

This mod adds no items.

---
Version 0.3.1 · GTNH 2.9.3 · tested in singleplayer · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/day-crafting-station) · [Changelog](CHANGELOG.md)
