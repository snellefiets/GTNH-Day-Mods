package com.snellefiets.daycraftingstation.client.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.station.Game;
import com.snellefiets.daycraftingstation.storage.Pile;

class StockTest {

    private final Stock stock = new Stock();

    @BeforeAll
    static void startGame() {
        Game.start();
    }

    private static ItemStack[] choices(ItemStack... all) {
        return all;
    }

    private static ItemStack tagged(ItemStack stack, String text) {
        stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString("test", text);
        return stack;
    }

    @Test
    void addsUpStacksAndWholeDrawers() {
        stock.add(new ItemStack(Items.apple, 10));
        stock.add(new Pile(new ItemStack(Items.apple), 3_000_000_000L));
        stock.add((ItemStack) null);
        assertEquals(3_000_000_010L, stock.count(new ItemStack(Items.apple)));
        assertEquals(0, stock.count(new ItemStack(Items.carrot)));
    }

    @Test
    void otherVariantsAreOtherItems() {
        stock.add(new ItemStack(Blocks.planks, 5, 0));
        stock.add(new ItemStack(Blocks.planks, 7, 1));
        assertEquals(7, stock.count(new ItemStack(Blocks.planks, 1, 1)));
    }

    @Test
    void wearDoesNotMatter() {
        stock.add(new ItemStack(Items.iron_pickaxe, 1, 0));
        stock.add(new ItemStack(Items.iron_pickaxe, 1, 100));
        assertEquals(2, stock.count(new ItemStack(Items.iron_pickaxe, 1, 5)));
        assertEquals(2, stock.countAny(choices(new ItemStack(Items.iron_pickaxe))));
    }

    @Test
    void extraDataOnlyMattersIfTheItemHasSome() {
        stock.add(new ItemStack(Items.apple, 1));
        stock.add(tagged(new ItemStack(Items.apple, 2), "a"));
        stock.add(tagged(new ItemStack(Items.apple, 4), "b"));
        assertEquals(7, stock.count(new ItemStack(Items.apple)));
        assertEquals(4, stock.count(tagged(new ItemStack(Items.apple), "b")));
        assertEquals(7, stock.countAny(choices(tagged(new ItemStack(Items.apple), "b"))));
    }

    @Test
    void ingredientWithAChoiceCountsEverythingOnce() {
        stock.add(new ItemStack(Blocks.planks, 5, 0));
        stock.add(new ItemStack(Blocks.planks, 7, 1));
        stock.add(new ItemStack(Items.stick, 3));
        ItemStack any = new ItemStack(Blocks.planks, 1, OreDictionary.WILDCARD_VALUE);
        assertEquals(
            15,
            stock.countAny(choices(new ItemStack(Blocks.planks, 1, 1), any, new ItemStack(Items.stick), any, null)));
        assertEquals(7, stock.countAny(choices(new ItemStack(Blocks.planks, 1, 1))));
    }
}
