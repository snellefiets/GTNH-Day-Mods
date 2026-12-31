package com.snellefiets.daycreatures.tree;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The trees of one world, known to all animals together. */
public final class TreeAtlas implements Survey.Task {

    private static final int COLUMNS_PER_TICK = 4;
    private static final int SPACING = 4;
    private static final int COLUMNS_PER_ROW = 16 / SPACING;
    /** After this many ticks a chunk is looked at again. */
    private static final int FRESH = 10 * 60 * 20;

    private final BlockLook look;
    private final Survey survey;
    private final Map<Long, List<Tree>> trees = new HashMap<>();

    public TreeAtlas(BlockLook look) {
        this.look = look;
        survey = new Survey(look, this, COLUMNS_PER_ROW * COLUMNS_PER_ROW, FRESH);
    }

    /** Call once per tick. */
    public void tick(long time) {
        survey.tick(time, COLUMNS_PER_TICK);
    }

    @Override
    public void begin(long chunk) {
        dropFelled(chunk);
    }

    @Override
    public void look(int chunkX, int chunkZ, int column) {
        int row = column / COLUMNS_PER_ROW;
        // Every other row is shifted, otherwise a narrow crown without corners fits in between
        int x = (chunkX << 4) + column % COLUMNS_PER_ROW * SPACING + 1 + row % 2 * (SPACING / 2);
        int z = (chunkZ << 4) + row * SPACING + SPACING / 2;
        if (known(x, z)) return;
        Tree tree = TreeReader.under(look, x, z);
        if (tree != null) add(tree);
    }

    @Override
    public void end(long chunk) {}

    @Override
    public void forget(long chunk) {
        trees.remove(chunk);
    }

    /** Trees at the border were perhaps found from the chunk next door, so the rest has to stay. */
    private void dropFelled(long chunk) {
        List<Tree> list = trees.get(chunk);
        if (list != null) list.removeIf(tree -> TreeReader.from(look, tree.x, tree.y, tree.z) == null);
    }

    private boolean known(int x, int z) {
        for (int cx = x - 2 >> 4; cx <= x + 2 >> 4; cx++) {
            for (int cz = z - 2 >> 4; cz <= z + 2 >> 4; cz++) {
                List<Tree> list = trees.get(Survey.key(cx, cz));
                if (list == null) continue;
                for (Tree tree : list) if (Math.abs(tree.x - x) <= 2 && Math.abs(tree.z - z) <= 2) return true;
            }
        }
        return false;
    }

    private void add(Tree tree) {
        List<Tree> list = trees.computeIfAbsent(Survey.key(tree.x >> 4, tree.z >> 4), k -> new ArrayList<>());
        for (Tree other : list) if (other.sameAs(tree)) return;
        list.add(tree);
    }

    /** Is everything loaded around this point looked at? If not, that starts now, ask again later. */
    public boolean ready(double x, double z, int radius) {
        return survey.ready(x, z, radius);
    }

    /** All known trees around this point, in no order. */
    public List<Tree> near(double x, double z, double radius) {
        List<Tree> near = new ArrayList<>();
        for (int cx = (int) Math.floor(x - radius) >> 4; cx <= (int) Math.floor(x + radius) >> 4; cx++) {
            for (int cz = (int) Math.floor(z - radius) >> 4; cz <= (int) Math.floor(z + radius) >> 4; cz++) {
                List<Tree> list = trees.get(Survey.key(cx, cz));
                if (list == null) continue;
                for (Tree tree : list) if (tree.distance(x, z) <= radius) near.add(tree);
            }
        }
        return near;
    }

    /** Looks at a tree again right before it is used. {@code null} if it is gone, then all forget it. */
    public Tree again(Tree tree) {
        Tree now = TreeReader.from(look, tree.x, tree.y, tree.z);
        List<Tree> list = trees.get(Survey.key(tree.x >> 4, tree.z >> 4));
        if (list != null) list.removeIf(other -> other.sameAs(tree));
        if (now != null) add(now);
        return now;
    }

    public BlockLook look() {
        return look;
    }
}
