package com.snellefiets.daycreatures.tree;

import java.util.List;
import java.util.Set;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.BigDripleafStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.HangingRootsBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What the animals know about Minecraft's blocks. Nobody else has to ask Minecraft what a block is made of. */
public final class BlockKinds {

    /** Whoever sees one of these knows that somebody lives here. */
    private static final List<TagKey<Block>> BUILT_OF = List.of(
        BlockTags.PLANKS,
        BlockTags.STAIRS,
        BlockTags.SLABS,
        BlockTags.FENCES,
        BlockTags.FENCE_GATES,
        BlockTags.WALLS,
        BlockTags.DOORS,
        BlockTags.TRAPDOORS,
        BlockTags.BUTTONS,
        BlockTags.PRESSURE_PLATES,
        BlockTags.ALL_SIGNS,
        BlockTags.WOOL,
        BlockTags.WOOL_CARPETS,
        BlockTags.BEDS,
        BlockTags.BANNERS,
        BlockTags.CANDLES,
        BlockTags.LANTERNS,
        BlockTags.BARS,
        BlockTags.CHAINS,
        BlockTags.RAILS,
        BlockTags.ANVIL,
        BlockTags.STONE_BRICKS,
        BlockTags.CONCRETE,
        BlockTags.GLAZED_TERRACOTTA,
        BlockTags.IMPERMEABLE,
        BlockTags.COPPER,
        BlockTags.CROPS);
    private static final Set<Block> BUILT = Set.of(
        Blocks.TORCH,
        Blocks.WALL_TORCH,
        Blocks.SOUL_TORCH,
        Blocks.SOUL_WALL_TORCH,
        Blocks.REDSTONE_TORCH,
        Blocks.REDSTONE_WALL_TORCH,
        Blocks.REDSTONE_WIRE,
        Blocks.GLASS_PANE,
        Blocks.CRAFTING_TABLE,
        Blocks.FARMLAND,
        Blocks.DIRT_PATH,
        Blocks.COBBLESTONE,
        Blocks.BRICKS);

    /** Solid ground nobody has put there. */
    private static final List<TagKey<Block>> NATURAL_GROUND = List.of(
        BlockTags.BASE_STONE_OVERWORLD,
        BlockTags.SUBSTRATE_OVERWORLD,
        BlockTags.BADLANDS_TERRACOTTA,
        BlockTags.ICE,
        BlockTags.SNOW);
    private static final Set<Block> NATURAL_ROCK = Set
        .of(Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.CALCITE, Blocks.DRIPSTONE_BLOCK, Blocks.BEDROCK);

    private static final List<Class<? extends Block>> PLANTS = List.of(
        VegetationBlock.class,
        VineBlock.class,
        GrowingPlantBlock.class,
        SugarCaneBlock.class,
        HangingRootsBlock.class,
        HangingMossBlock.class,
        BigDripleafStemBlock.class);

    private static final Set<Block> STINGS = Set
        .of(Blocks.CACTUS, Blocks.SWEET_BERRY_BUSH, Blocks.MAGMA_BLOCK, Blocks.WITHER_ROSE);

    private BlockKinds() {}

    private static boolean isOneOf(BlockState state, List<TagKey<Block>> kinds) {
        for (TagKey<Block> kind : kinds) if (state.is(kind)) return true;
        return false;
    }

    public static boolean isLeaves(BlockState state) {
        return state.is(BlockTags.LEAVES);
    }

    /** Logs, and the roots of a mangrove. */
    static boolean isWood(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(Blocks.MANGROVE_ROOTS);
    }

    /** Grass, dirt, sand, clay, mud. */
    static boolean isSoil(BlockState state) {
        return state.is(BlockTags.SUBSTRATE_OVERWORLD) || state.is(BlockTags.SAND)
            || state.is(Blocks.GRAVEL)
            || state.is(Blocks.SUSPICIOUS_GRAVEL)
            || state.is(Blocks.CLAY)
            || state.is(Blocks.SNOW_BLOCK)
            || state.is(Blocks.FARMLAND)
            || state.is(Blocks.DIRT_PATH);
    }

    /** Flowers, grass, torches: one walks through them. */
    static boolean isInNobodysWay(BlockState state) {
        return !state.is(BlockTags.BLOCKS_MOTION);
    }

    static boolean isLiquid(BlockState state) {
        return !state.getFluidState()
            .isEmpty();
    }

    /** Everybody sinks into it. */
    static boolean swallows(BlockState state) {
        return state.is(Blocks.POWDER_SNOW);
    }

    /** Only a human puts such a block there. */
    static boolean isBuilt(BlockState state) {
        return isOneOf(state, BUILT_OF) || BUILT.contains(state.getBlock()) || state.hasBlockEntity();
    }

    /** Ground that was there before the first human. */
    public static boolean isNaturalGround(BlockState state) {
        return isOneOf(state, NATURAL_GROUND) || NATURAL_ROCK.contains(state.getBlock());
    }

    public static boolean isSnowLayer(BlockState state) {
        return state.getBlock() instanceof SnowLayerBlock;
    }

    /** High grass, flowers, bushes, vines and crops, a small animal cannot be seen in there. */
    public static boolean isPlant(BlockState state) {
        Block block = state.getBlock();
        // Leaves on the ground hide nobody
        if (block instanceof LeafLitterBlock || isLiquid(state)) return false;
        for (Class<? extends Block> plant : PLANTS) if (plant.isInstance(block)) return true;
        return false;
    }

    /** It burns or stings whoever touches it. */
    public static boolean hurts(BlockState state) {
        return burns(state) || STINGS.contains(state.getBlock());
    }

    private static boolean burns(BlockState state) {
        return isLava(state) || state.is(BlockTags.FIRE) || state.is(BlockTags.CAMPFIRES);
    }

    private static boolean isLava(BlockState state) {
        return state.getFluidState()
            .is(FluidTags.LAVA);
    }

    /** Nothing for a small animal to walk through or on. Heavy pressure plates count every creature. */
    public static boolean isAvoided(BlockState state) {
        return state.getBlock() instanceof BasePressurePlateBlock || burns(state)
            || state.is(BlockTags.PORTALS)
            || state.is(Blocks.COBWEB)
            || state.is(Blocks.MAGMA_BLOCK);
    }

    public static boolean isSeedling(BlockState state) {
        return state.is(BlockTags.SAPLINGS);
    }

    static boolean isGrass(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MYCELIUM);
    }

    public static boolean isWater(BlockState state) {
        return state.getFluidState()
            .is(FluidTags.WATER);
    }
}
