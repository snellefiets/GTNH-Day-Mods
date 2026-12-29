# Day IO Plug

> Connects any machine with an inventory or tank to pipes, even the Bricked Blast Furnace and the Coke Oven.

Some machines refuse pipes, above all the Bricked Blast Furnace and the Coke Oven. The IO-Plug connects them anyway. Put one
on the outside of a machine and choose whether it handles items or fluid, input or output, and which slot. Then attach a
pipe to its hole. The machine itself stays as it is.

![Bricked Blast Furnace at work, fed through two IO-Plugs and emptied through a third](images/steel-with-three-plugs.jpg)

## How to use it

1. **Craft it** from an Iron Hull, two screws, a rod and a plate, all of iron.
2. **Place it** on the outside of the machine. If right-clicking the machine opens a window, sneak while placing. On a
   Bricked Blast Furnace or a Coke Oven, any brick of the wall will do.
3. **Right-click it** and choose Items or Fluid, Input or Output, and the slot or tank.
4. **Attach a pipe** to the hole. A wrench turns the hole to another side.

![Window of an IO-Plug on a Bricked Blast Furnace: Items, Input, Slot 1](images/plug-window.png)

## Feature list

- **Works where pipes do not,** even on the Bricked Blast Furnace and Coke Oven.
- **Items or fluid, input or output,** down to the single slot or tank.
- **One plug for all outputs:** choose All instead of a slot. On Input, All is only for storage such as chests.
- **Pushes by itself:** Output sends items and fluid into GregTech pipes once per second.
- **Several plugs** per machine.

## Steel and creosote

Three plugs are enough for steel: iron into slot 1, coal into slot 3, and one on Output with All for steel and ashes. Each
input needs its own pipe. On a Coke Oven, a plug on Fluid and Output drains the creosote.

![Coke Oven with two IO-Plugs: coke goes into a chest, creosote into a tank](images/coke-oven-with-creosote.jpg)

## Good to know

- **Available from the Steam Age:** everything is crafted by hand.
- **Pipes:** On Input, a pipe or a hopper pushes into the hole. On Output, pipes from other mods have to extract: tested
  with BuildCraft, EnderIO and Extra Utilities. A chest right at the hole does nothing.
- **Take it down with a wrench.** Breaking it any other way destroys it.
- **Settings:** `config/dayioplug.cfg` sets how often and how much it pushes.

## Items in this mod

This mod contains the following items:

- **IO-Plug**

---
Version 0.4.0 · GTNH 2.9.3 · tested in singleplayer · needs [Day Lib](../../000_lib) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/day-io-plug) · [Changelog](CHANGELOG.md)
