package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class NeighboursTest {

    private final List<Member> all = new ArrayList<>();

    private Member at(double x, double z, long since) {
        Member member = new Member(all.size() + 1);
        member.moved(x, 64, z, since, 8);
        all.add(member);
        return member;
    }

    private boolean mustGo(Member one, int together) {
        return Neighbours.tooMany(one, all, 8, together);
    }

    @Test
    void whoeverCameLastHasToGo() {
        Member late = at(0, 0, 30);
        Member first = at(1, 0, 10);
        Member second = at(0, 1, 20);
        assertFalse(mustGo(first, 2));
        assertFalse(mustGo(second, 2));
        assertTrue(mustGo(late, 2));
        assertFalse(mustGo(late, 3), "three may stay together now");
    }

    @Test
    void twentyInTheSameMoment() {
        for (int i = 0; i < 20; i++) at(0, 0, 5);
        int go = 0;
        for (Member one : all) if (mustGo(one, 2)) go++;
        assertEquals(18, go);
    }

    @Test
    void whoeverHasJustSetOutIsStillThere() {
        at(0, 0, 1).setOut(40, 0, 5);
        at(1, 0, 2);
        assertTrue(Neighbours.room(null, all, 0, 1, 8, 2), "one of the two is leaving");
        assertFalse(Neighbours.roomToAppear(all, 0, 1, 8, 2), "but both can still be seen");
        assertTrue(Neighbours.roomToAppear(all, 20, 0, 8, 2));
        at(80, 0, 3).setOut(41, 0, 5);
        assertFalse(Neighbours.roomToAppear(all, 40, 1, 8, 2), "two are on their way there");
    }

    @Test
    void theCircleEndsAtItsRadius() {
        at(0, 0, 1);
        at(0, 0, 2);
        assertTrue(mustGo(at(8, 0, 3), 2));
        all.remove(2);
        assertFalse(mustGo(at(8.01, 0, 3), 2));
    }

    @Test
    void heightCountsOnlyForAMeeting() {
        Member crown = new Member(1);
        crown.moved(0, 74, 0, 1, 8);
        Member trunk = new Member(2);
        trunk.moved(1, 64, 0, 2, 8);
        Member third = new Member(3);
        third.moved(2, 64, 0, 3, 8);
        all.add(crown);
        all.add(trunk);
        all.add(third);
        assertTrue(mustGo(third, 2));
        assertFalse(crown.meets(third));
        assertTrue(trunk.meets(third));
    }

    @Test
    void theOneWithANameStays() {
        Member wild = at(0, 0, 1);
        Member other = at(0, 0, 2);
        for (int i = 0; i < 3; i++) at(1, 1, 100 + i).named = true;
        assertTrue(mustGo(wild, 2));
        assertTrue(mustGo(other, 2));
        for (Member one : all) if (one.named) assertFalse(mustGo(one, 2));
    }

    @Test
    void newbornsTakeNoRoom() {
        Member mother = at(0, 0, 1);
        Member father = at(1, 0, 2);
        Member young = at(0, 1, 0);
        young.small = true;
        assertFalse(mustGo(mother, 2));
        assertFalse(mustGo(father, 2));
        assertFalse(mustGo(young, 1));
    }

    @Test
    void aPlaceIsTakenBeforeTheAnimalIsThere() {
        Member first = at(0, 0, 1);
        Member second = at(2, 0, 2);
        first.setOut(30, 0, 10);
        assertTrue(Neighbours.room(null, all, 30, 0, 8, 2));
        second.setOut(31, 0, 11);
        assertFalse(Neighbours.room(null, all, 30, 0, 8, 2), "both are on their way there");
        assertTrue(Neighbours.room(first, all, 30, 0, 8, 2), "it does not stand in its own way");
        assertTrue(Neighbours.room(null, all, 0, 0, 8, 1), "and here is nobody any more");
        Member third = at(5, 0, 3);
        third.setOut(30, 1, 12);
        assertTrue(mustGo(third, 2), "it was too late");
        assertFalse(mustGo(second, 2));
    }

    @Test
    void whoeverComesBackIsNew() {
        Member traveller = at(0, 0, 1);
        Member second = at(0, 0, 2);
        Member third = at(0, 0, 3);
        traveller.moved(6, 64, 0, 50, 8);
        assertFalse(mustGo(traveller, 2), "still at the same place");
        traveller.moved(20, 64, 0, 60, 8);
        traveller.moved(0, 64, 0, 70, 8);
        assertTrue(mustGo(traveller, 2));
        assertFalse(mustGo(second, 2));
        assertFalse(mustGo(third, 2));
    }
}
