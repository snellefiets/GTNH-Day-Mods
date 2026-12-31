package com.snellefiets.daycraftingstation.client.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.station.Game;

class NeedsTest {

    private final Needs needs = new Needs();

    @BeforeAll
    static void startGame() {
        Game.start();
    }

    private void add(int amount, ItemStack... choices) {
        needs.add(new NeededItem(choices, () -> choices[0], amount));
    }

    private String text() {
        StringBuilder text = new StringBuilder();
        for (NeededItem item : needs.items()) text.append(item.amount)
            .append('x')
            .append(item.choices.length)
            .append(' ');
        return text.toString();
    }

    @Test
    void sameIngredientInSeveralPlacesIsOneLine() {
        add(1, new ItemStack(Items.iron_ingot));
        add(1, new ItemStack(Items.stick));
        add(1, new ItemStack(Items.iron_ingot));
        add(3, new ItemStack(Items.iron_ingot));
        assertEquals("5x1 1x1 ", text());
    }

    @Test
    void anotherChoiceIsAnotherLine() {
        ItemStack oak = new ItemStack(Blocks.planks, 1, 0);
        ItemStack spruce = new ItemStack(Blocks.planks, 1, 1);
        add(1, oak, spruce);
        add(1, oak);
        add(1, spruce);
        add(1, oak.copy(), spruce.copy());
        assertEquals("2x2 1x1 1x1 ", text());
    }
}
