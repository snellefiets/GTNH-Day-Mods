package com.snellefiets.daycraftingstation.client.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PageRecipesTest {

    private static int find(int height, int... tops) {
        return PageRecipes.lastStartingAbove(tops.length, i -> tops[i], height);
    }

    @Test
    void findsTheOneAtThisHeight() {
        assertEquals(-1, find(5, 10, 80, 150));
        assertEquals(0, find(10, 10, 80, 150));
        assertEquals(0, find(79, 10, 80, 150));
        assertEquals(1, find(80, 10, 80, 150));
        assertEquals(2, find(999, 10, 80, 150));
        assertEquals(-1, find(5));
    }

    @Test
    void looksAtFewOfThousands() {
        int[] asked = { 0 };
        int found = PageRecipes.lastStartingAbove(10_000, i -> {
            asked[0]++;
            return i * 70;
        }, 70 * 1234);
        assertEquals(1234, found);
        assertEquals(true, asked[0] < 20);
    }
}
