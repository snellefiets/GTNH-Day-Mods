package com.snellefiets.daycreatures.squirrel;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.tree.TreeReader;

class TreeMemoryTest {

    private static Tree oak(int x) {
        return TreeReader.from(new DrawnWorld().oak(x, -3, 5), x, FEET, -3);
    }

    @Test
    void theSameAfterSavingAndLoading() {
        TreeMemory before = new TreeMemory();
        for (int x = -60; x <= 60; x += 20) before.add(oak(x));
        NBTTagCompound tag = new NBTTagCompound();
        before.write(tag);
        TreeMemory after = new TreeMemory();
        after.read(tag);
        assertArrayEquals(new int[] { 60, FEET, -3 }, after.last());
        for (int x = -60; x <= 60; x += 20) assertEquals(before.knows(oak(x)), after.knows(oak(x)), "tree at " + x);
    }

    @Test
    void nothingAtFirst() {
        TreeMemory memory = new TreeMemory();
        memory.read(new NBTTagCompound());
        assertNull(memory.last());
    }
}
