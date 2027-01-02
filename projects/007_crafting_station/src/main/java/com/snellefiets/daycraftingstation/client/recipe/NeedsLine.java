package com.snellefiets.daycraftingstation.client.recipe;

import com.snellefiets.daycraftingstation.client.stock.Stock;
import com.snellefiets.daycraftingstation.client.stock.SumText;

/** One line of the list: an ingredient and how many of it are there. */
final class NeedsLine {

    final NeededItem needed;
    final String text;
    final boolean isEnough;

    NeedsLine(NeededItem needed, Stock stock) {
        this.needed = needed;
        long there = stock.countAny(needed.choices);
        text = SumText.number(there) + " / " + SumText.number(needed.amount);
        isEnough = there >= needed.amount;
    }
}
