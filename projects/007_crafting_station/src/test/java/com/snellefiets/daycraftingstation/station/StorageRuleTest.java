package com.snellefiets.daycraftingstation.station;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.storage.StorageRule;
import com.snellefiets.daycraftingstation.storage.StorageRule.Kind;

/** What counts as a chest, what as a barrel and what as a machine. */
class StorageRuleTest {

    /** Stands in the config as a block that always counts. */
    private static final Block LISTED = Blocks.brewing_stand;

    /** Every test needs a block of its own, because the rule remembers its answers. */
    private static Kind unlisted(Block block, SidedChest... freshOnes) {
        TestBench p = new TestBench();
        SidedChest placed = freshOnes[0];
        Block answering = new FreshBlock(block, freshOnes);
        return StorageRule.kindOf(p.world, p.world.place(0, 0, 0, answering, placed));
    }

    private static Kind listed(SidedChest chest) {
        TestBench p = new TestBench();
        return StorageRule.kindOf(p.world, p.world.place(0, 0, 0, LISTED, chest));
    }

    /** Creates the chests of the test instead of the ones it would normally have. */
    private static final class FreshBlock extends Block {

        private final TileEntity[] fresh;
        private int next;

        FreshBlock(Block like, TileEntity... fresh) {
            super(like.getMaterial());
            this.fresh = fresh;
        }

        @Override
        public boolean hasTileEntity(int meta) {
            return true;
        }

        @Override
        public TileEntity createTileEntity(World world, int meta) {
            if (next == fresh.length) throw new IllegalStateException("only works in the world");
            return fresh[next++];
        }
    }

    @Test
    void nineEqualSlotsAreAChest() {
        assertEquals(Kind.CHEST, unlisted(Blocks.stone, new SidedChest(9)));
        assertEquals(Kind.NONE, unlisted(Blocks.stone, new SidedChest(8)));
    }

    @Test
    void aSlotForSomethingElseMakesItAMachine() {
        SidedChest machine = new SidedChest(12);
        machine.mayInsert = slot -> slot != 11;
        assertEquals(Kind.NONE, unlisted(Blocks.stone, machine));
    }

    @Test
    void separateInputAndOutputMakeItAMachine() {
        SidedChest machine = new SidedChest(12);
        machine.mayExtract = slot -> slot >= 6;
        assertEquals(Kind.NONE, unlisted(Blocks.stone, machine));
    }

    @Test
    void whatRefusesEverythingIsAMachine() {
        SidedChest machine = new SidedChest(12);
        machine.accepted = stack -> false;
        assertEquals(Kind.NONE, unlisted(Blocks.stone, machine));
    }

    @Test
    void sidesWithoutAnAnswerAreNoError() {
        SidedChest silent = new SidedChest(12);
        silent.reachable = -1;
        assertEquals(Kind.NONE, unlisted(Blocks.stone, silent));
    }

    @Test
    void aListedChestWithNormalSlotsIsAChest() {
        assertEquals(Kind.CHEST, listed(new SidedChest(125)));
    }

    @Test
    void aListedBlockWithFewSlotsIsABarrel() {
        assertEquals(Kind.BULK, listed(new SidedChest(4)));
    }

    /** The other slots are for circuits or patterns, and nobody should take them out here. */
    @Test
    void aListedMachineWithHiddenSlotsIsABarrel() {
        SidedChest machine = new SidedChest(20);
        machine.reachable = 15;
        assertEquals(Kind.BULK, listed(machine));
    }

    @Test
    void aListedChestWithoutSidesIsAChest() {
        TestBench p = new TestBench();
        TileEntity chest = p.world.place(0, 0, 0, LISTED, new TileEntityChest());
        assertEquals(Kind.CHEST, StorageRule.kindOf(p.world, chest));
    }

    /** While it is full it says no to everything. Later it is empty and counts. */
    @Test
    void aNoFromAFullChestIsNotRemembered() {
        TestBench p = new TestBench();
        SidedChest chest = new SidedChest(27);
        chest.accepted = stack -> chest.getStackInSlot(0) == null;
        chest.setInventorySlotContents(0, new ItemStack(Items.coal));
        p.world.place(0, 0, 0, new FreshBlock(Blocks.stone), chest);
        assertEquals(Kind.NONE, StorageRule.kindOf(p.world, chest));
        chest.setInventorySlotContents(0, null);
        assertEquals(Kind.CHEST, StorageRule.kindOf(p.world, chest));
        // A yes stays, even if it is full again
        chest.setInventorySlotContents(0, new ItemStack(Items.coal));
        assertEquals(Kind.CHEST, StorageRule.kindOf(p.world, chest));
    }
}
