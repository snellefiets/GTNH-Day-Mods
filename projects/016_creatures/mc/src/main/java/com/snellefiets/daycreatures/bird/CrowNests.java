package com.snellefiets.daycreatures.bird;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.life.LedgerData;
import com.snellefiets.daycreatures.life.Remembered;
import com.snellefiets.daycreatures.life.Species;

/** The crows the world remembers. Only those that nest close enough come to see a player. */
final class CrowNests {

    /** From its nest to the player, in blocks. */
    private static final double COMES_FROM = 192;

    private CrowNests() {}

    /** @return at most so many, in no order. They stay remembered until {@link #hasCome} */
    static List<Remembered> around(Player player, int most, Random random) {
        LedgerData data = LedgerData.of(player.level());
        List<Remembered> around = new ArrayList<>();
        data.ledger.around(player.getX(), player.getZ(), COMES_FROM, one -> {
            boolean isClose = Math.hypot(one.x() - player.getX(), one.z() - player.getZ()) <= COMES_FROM;
            // Whoever lags behind is calculated first, that takes about a second
            boolean isReady = one.vitals.round >= data.ledger.round;
            if (one.species == Species.CROW && isClose && isReady) around.add(one);
        });
        Collections.shuffle(around, random);
        return around.subList(0, Math.min(most, around.size()));
    }

    /** A real bird, not in the world yet. */
    static EntityCrow call(Level world, Remembered one) {
        EntityCrow crow = new EntityCrow(world);
        crow.life()
            .recall(one);
        return crow;
    }

    /** It is in the world now, so nobody has to remember it any more. */
    static void hasCome(EntityBird crow) {
        LedgerData data = LedgerData.of(crow.level());
        data.ledger.take(crow.getUUID());
        data.setDirty();
    }
}
