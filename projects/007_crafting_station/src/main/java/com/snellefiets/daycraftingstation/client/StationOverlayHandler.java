package com.snellefiets.daycraftingstation.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.daycraftingstation.station.LiquidContainers;

import codechicken.nei.FastTransferManager;
import codechicken.nei.api.API;
import codechicken.nei.event.NEIConfigsLoadedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import tconstruct.plugins.nei.CraftingStationOverlayHandler;
import tconstruct.tools.gui.CraftingStationGui;

/** The plus in NEI. NEI places at most one full bucket per slot, the others are added here. */
public final class StationOverlayHandler extends CraftingStationOverlayHandler {

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new Registration());
    }

    /** Tinkers registers its handler while NEI loads. The later entry counts. */
    public static final class Registration {

        @SubscribeEvent
        public void onLoaded(NEIConfigsLoadedEvent event) {
            API.registerGuiOverlayHandler(CraftingStationGui.class, new StationOverlayHandler(), "crafting");
        }
    }

    @Override
    protected int calculateRecipeQuantity(List<IngredientDistribution> ingredients) {
        List<IngredientDistribution> others = new ArrayList<>();
        int rounds = Integer.MAX_VALUE;
        for (IngredientDistribution ingredient : ingredients) {
            if (LiquidContainers.mayPileUp(ingredient.distrib.stack)) {
                rounds = Math.min(rounds, roundsWith(ingredient.distrib));
            } else {
                others.add(ingredient);
            }
        }
        return others.isEmpty() ? rounds : Math.min(rounds, super.calculateRecipeQuantity(others));
    }

    private static int roundsWith(DistributedIngred buckets) {
        // Missing in the inventory. NEI then places the rest of the recipe once
        if (buckets.distributed == 0) return Integer.MAX_VALUE;
        return LiquidContainers.possibleRounds(buckets.invAmount, buckets.numSlots, buckets.distributed);
    }

    @Override
    protected void moveIngredients(GuiContainer window, List<IngredientDistribution> ingredients, int rounds) {
        super.moveIngredients(window, ingredients, rounds);
        for (IngredientDistribution ingredient : ingredients) {
            if (!LiquidContainers.mayPileUp(ingredient.permutation)) continue;
            int wanted = Math.min(rounds * ingredient.permutation.stackSize, LiquidContainers.MOST_PER_SLOT);
            for (Slot slot : ingredient.slots) pileUp(window, slot, wanted);
        }
    }

    private void pileUp(GuiContainer window, Slot target, int wanted) {
        for (Slot source : getSourceSlots(window)) {
            while (amount(target) < wanted && isSource(window, source, target.getStack())) {
                int before = amount(target);
                FastTransferManager.clickSlot(window, source.slotNumber);
                FastTransferManager.clickSlot(window, target.slotNumber);
                if (amount(target) > before) continue;
                // Did not fit, so back with it
                FastTransferManager.clickSlot(window, source.slotNumber);
                return;
            }
        }
    }

    private boolean isSource(GuiContainer window, Slot source, ItemStack wanted) {
        return wanted != null && window.mc.currentScreen == window
            && source.getHasStack()
            && canMoveFrom(source, window)
            && source.canTakeStack(window.mc.thePlayer)
            && canStack(wanted, source.getStack());
    }

    private static int amount(Slot slot) {
        return slot.getHasStack() ? slot.getStack().stackSize : 0;
    }
}
