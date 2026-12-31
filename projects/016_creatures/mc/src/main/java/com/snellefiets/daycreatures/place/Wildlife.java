package com.snellefiets.daycreatures.place;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.snellefiets.daycreatures.Defaults;
import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.life.Surroundings;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.tree.TreeAtlas;
import com.snellefiets.daycreatures.tree.WorldLook;

/** What all animals of one world share. Server only, gone when the world is unloaded. */
public final class Wildlife implements Surroundings {

    /** All but the birds. */
    private static final Set<Species> WALKING = EnumSet.complementOf(EnumSet.of(Species.CROW, Species.OWL));

    /**
     * A pace is measured over this many ticks. Single packets of a player come unevenly, and with less it takes a
     * walking human for a running one now and then.
     */
    private static final int PACE_TICKS = 20;

    /** Cosine of 75 degrees, a little more than a player sees to the side. */
    private static final double EDGE_OF_VIEW = 0.26;

    private static final Map<Level, Wildlife> WORLDS = new HashMap<>();

    public final WorldLook look;
    public final Waters waters;
    public final TreeAtlas atlas;
    public final Alarms alarms = new Alarms();
    public final Leftovers leftovers = new Leftovers();
    public final Random random = new Random();
    private final Map<Species, Herd> herds = new EnumMap<>(Species.class);
    private final Level world;
    private final Map<Player, double[][]> steps = new WeakHashMap<>();
    private int slot;
    private boolean pathTaken;

    private Wildlife(Level world) {
        this.world = world;
        look = new WorldLook(world);
        waters = new Waters(look);
        atlas = new TreeAtlas(look);
        for (Species species : Species.values()) herds.put(species, new Herd(species));
    }

    public static Wildlife of(Level world) {
        return WORLDS.computeIfAbsent(world, Wildlife::new);
    }

    /** Only if an animal has been here, otherwise {@code null}. */
    public static Wildlife known(Level world) {
        return WORLDS.get(world);
    }

    public static void forget(Level world) {
        WORLDS.remove(world);
    }

    public void tick() {
        long now = world.getGameTime();
        pathTaken = false;
        atlas.tick(now);
        if (now % Herd.EVERY_TICKS == 0) {
            for (Species species : WALKING) {
                herds.get(species)
                    .note(world, now, Defaults.DISTANCE);
            }
        }
        slot = (slot + 1) % PACE_TICKS;
        for (Player player : world.players()) {
            double[][] last = steps.computeIfAbsent(player, p -> new double[PACE_TICKS][]);
            double[] then = last[slot];
            double pace = then == null ? 0 : Math.sqrt(player.distanceToSqr(then[0], then[1], then[2])) / PACE_TICKS;
            last[slot] = new double[] { player.getX(), player.getY(), player.getZ(), pace };
        }
    }

    /** Whoever looks after the birds notes them as well, they keep a distance of their own. */
    public Herd herd(Species species) {
        return herds.get(species);
    }

    /** Who of this species is where. */
    public List<Member> members(Species species) {
        return herds.get(species)
            .members();
    }

    /** Does an animal notice this player? Whoever only watches as a spectator is not there for it. */
    public static boolean isNoticed(Player player) {
        return !player.isRemoved() && !player.isSpectator();
    }

    /** Blocks per tick, no matter if on foot, riding or flying. */
    public double pace(Player player) {
        double[][] last = steps.get(player);
        double[] now = last == null ? null : last[slot];
        return now == null ? 0 : now[3];
    }

    /**
     * Could a player see this animal right now? Walls are not considered.
     *
     * @param visible nobody can see it from further away than this, in blocks
     */
    @Override
    public boolean seen(Entity animal, double visible) {
        for (Player player : world.players()) {
            if (sees(player, new double[] { animal.getX(), animal.getY(), animal.getZ() }, visible)) return true;
        }
        return false;
    }

    @Override
    public double nearestPlayer(double x, double z) {
        return Arrival.nearestPlayer(world, x, z);
    }

    @Override
    public void leaveRemains(EntitySmallAnimal animal, Species species, float uneaten) {
        EntityRemains.leave(animal, species, uneaten);
    }

    /** @param point x, y and z of something that nobody can see from further away than this, in blocks */
    public static boolean sees(Player player, double[] point, double visible) {
        double x = point[0] - player.getX();
        double y = point[1] - player.getY() - player.getEyeHeight();
        double z = point[2] - player.getZ();
        double distance = Math.sqrt(x * x + y * y + z * z);
        if (distance > visible) return false;
        Vec3 look = player.getLookAngle();
        boolean ahead = x * look.x + y * look.y + z * look.z > distance * EDGE_OF_VIEW;
        return distance < 2 || ahead;
    }

    /** Finding a way is the most expensive thing an animal does. All of them together get one per tick. */
    public boolean takePath() {
        if (pathTaken) return false;
        pathTaken = true;
        return true;
    }
}
