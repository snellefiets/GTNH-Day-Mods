package com.snellefiets.daywaterflows.pipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.util.ChunkCoordinates;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daylib.api.PowerUnitTier;

/** Everything that intake and outlet have around them, without Minecraft. */
final class PipeReplica {

    static final String WATER = "water";
    static final String CREOSOTE = "creosote";
    static final long EU = 8;

    private PipeReplica() {}

    /** What can sit at a pipe. */
    interface Neighbor {

        int fill(int side, String liquid, int amount, boolean doFill);
    }

    /** Distributes like MTEFluidPipe in GregTech 5.09.54.279, it can be read there name by name. */
    static final class Pipe implements Neighbor {

        final Neighbor[] beside = new Neighbor[6];
        final int perTick;
        final int phase;
        String liquid;
        int liters;
        private int receivedFrom;
        private int receivedBefore;

        Pipe(int perTick, int phase) {
            this.perTick = perTick;
            this.phase = phase;
        }

        int capacity() {
            return perTick * 20;
        }

        @Override
        public int fill(int side, String newLiquid, int amount, boolean doFill) {
            if (liters > 0 && !newLiquid.equals(liquid)) {
                return 0;
            }
            int accepted = Math.min(amount, capacity() - liters);
            if (doFill) {
                liquid = newLiquid;
                liters += accepted;
                receivedFrom |= 1 << side;
            }
            return accepted;
        }

        void tick(int tick, Random random) {
            if ((tick + phase) % 5 != 0) {
                return;
            }
            if (receivedFrom == 63) {
                receivedFrom = 0;
            }
            if (liters > 0 && receivedFrom == receivedBefore) {
                distribute(random);
                receivedFrom = 0;
            }
            receivedBefore = receivedFrom;
        }

        private void distribute(Random random) {
            List<Integer> targets = new ArrayList<>();
            for (int side = 0; side < 6; side++) {
                if (beside[side] != null && (receivedFrom & 1 << side) == 0
                    && beside[side].fill(side ^ 1, liquid, liters, false) > 0) {
                    targets.add(side);
                }
            }
            Collections.shuffle(targets, random);
            double amount = Math.max(1, Math.min(perTick * 10, liters));
            double room = 0;
            for (int side : targets) {
                room += beside[side].fill(side ^ 1, liquid, Integer.MAX_VALUE, false);
            }
            for (int side : targets) {
                int share = beside[side].fill(side ^ 1, liquid, Integer.MAX_VALUE, false);
                if (room > amount) {
                    share = (int) Math.floor(share * amount / room);
                }
                share = Math.min(liters, Math.max(1, share));
                int accepted = beside[side].fill(side ^ 1, liquid, share, false);
                if (accepted > 0) {
                    liters -= accepted;
                    beside[side].fill(side ^ 1, liquid, accepted, true);
                }
                if (liters == 0) {
                    liquid = null;
                    return;
                }
            }
        }
    }

    static final class Basin implements Counterpart {

        String liquid;
        int steps;
        int room;
        boolean locked;
        PipeEndState obstacle;

        Basin(String liquid, int steps, int room) {
            this.liquid = liquid;
            this.steps = steps;
            this.room = room;
        }

        @Override
        public PipeEndState obstacle() {
            return obstacle;
        }

        @Override
        public String offers(String only) {
            return steps > 0 && (only == null || only.equals(liquid)) ? liquid : null;
        }

        @Override
        public boolean give(String name) {
            if (locked || !name.equals(offers(name))) {
                return false;
            }
            steps--;
            return true;
        }

        @Override
        public boolean fits(String only) {
            return steps < room && (only == null || steps == 0 || only.equals(liquid));
        }

        @Override
        public boolean accept(String name) {
            if (locked || !fits(name)) {
                return false;
            }
            liquid = name;
            steps++;
            return true;
        }
    }

    static final class SteamSupply implements IPowerUnit {

        long eu;
        IdleReason idleReason = IdleReason.NONE;

        SteamSupply(long eu) {
            this.eu = eu;
        }

        @Override
        public long availableEU() {
            return idleReason() == IdleReason.NONE ? eu : 0;
        }

        @Override
        public boolean drawEU(long amount) {
            if (amount > availableEU()) {
                return false;
            }
            eu -= amount;
            return true;
        }

        @Override
        public PowerUnitTier tier() {
            return PowerUnitTier.STEAM;
        }

        @Override
        public IdleReason idleReason() {
            return idleReason == IdleReason.NONE && eu == 0 ? IdleReason.EMPTY : idleReason;
        }

        @Override
        public ChunkCoordinates ventPos() {
            return new ChunkCoordinates();
        }
    }

    static final class Values implements IPipeSettings {

        boolean running = true;
        String stopped;
        long eu = EU;

        @Override
        public boolean isRunning() {
            return running;
        }

        @Override
        public boolean isRunning(String name) {
            return running && !name.equals(stopped);
        }

        @Override
        public long euPerStep() {
            return eu;
        }

        @Override
        public int litersPerSecond() {
            return 125;
        }
    }
}
