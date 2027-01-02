# Changelog

## 0.14.0

- Long ditches now fill up to the end. If the water beside a block is a little higher, it follows that water up to 64 blocks,
  also around corners, and fetches some from where it is clearly higher. In a narrow ditch every block ends up at 7/8 or more,
  as long as something keeps filling the front.
- New setting under “Near and far”: “Follow higher water”, how many blocks far. 0 switches it off.

## 0.13.0

- New: Long Distance Waterflow. A lake that is connected to the sea fills up again, even far away and around many corners. Now
  and then messengers set off from a place that is not full, follow the water up to 10,000 blocks, and where they find clearly
  more of it, both sides share. No water is created or lost.
- It only reaches as far as the world is loaded, and it is on in existing worlds, too.
- New settings under “Near and far”: switch it off, let the messengers zigzag or follow the shore, and choose how many there
  are, how far they go, how many rings of neighbors share and how often they set off.
- `/water` also tells how many messengers were sent and how many brought water.

## 0.12.0

- The Mop Bucket now picks up what is around the block you click, too, until it is full. Hold the sprint key to take only that
  one block. Sneak-right-click still pours everything out.
- A full Mop Bucket stands out: its slot gets a frame and a light background.
- Needs Day Lib 0.21.0 or newer.

## 0.11.0

- New: water and creosote seep slowly past blocks with gaps, such as pipes, fences, ladders and open doors. Full blocks,
  glass, stairs, slabs, leaves and closed doors hold. On a GregTech pipe, a cover on the wet side stops it.
- In existing worlds a window asks you once more, and nothing seeps until you click Done. “Seal leaks first” closes such spots
  at lakes and large pools, even in your base. `/water seal` finds them too.
- New settings: switch the leaking off, change its speed, or choose which blocks leak.
- Needs Day Lib 0.16.0 or newer.

## 0.10.1

- Fixed: you could get stuck in water two blocks deep when the upper block was no more than half full. Now you swim out
  again. The same goes for creosote and for animals.

## 0.10.0

- First public version.
