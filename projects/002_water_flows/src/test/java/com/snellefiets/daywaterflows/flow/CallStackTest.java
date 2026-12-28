package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** Who has asked, and who has only given the trigger? */
class CallStackTest {

    private static final Set<String> CART = Collections.singleton(Cart.class.getName());

    /** Stands for Minecraft's world. */
    private static final class GameWorld {

        static boolean ask(String mediator) {
            return CallStack.isDirect(GameWorld.class, mediator, CART);
        }

        /** Passes the question on inside. */
        static boolean askViaDetour(String mediator) {
            return ask(mediator);
        }

        /** Tells a neighbor first, and that one asks then. */
        static boolean change() {
            return Neighbor.changed();
        }
    }

    private static final class Neighbor {

        static boolean changed() {
            return GameWorld.ask(null);
        }

        static boolean contained() {
            return CallStack.contains(CART);
        }
    }

    private static final class Mediator {

        static boolean ask() {
            return GameWorld.ask(Mediator.class.getName());
        }
    }

    private static final class Cart {

        static boolean asks() {
            return GameWorld.ask(null);
        }

        static boolean asksViaDetour() {
            return GameWorld.askViaDetour(null);
        }

        static boolean letsAsk() {
            return Mediator.ask();
        }

        static boolean asksWithoutMediator() {
            return GameWorld.ask(Mediator.class.getName());
        }

        static boolean triggers() {
            return GameWorld.change();
        }

        static boolean isInvolved() {
            return Neighbor.contained();
        }
    }

    @Test
    void whoAsksItselfCounts() {
        assertTrue(Cart.asks());
        assertTrue(Cart.asksViaDetour());
        assertFalse(GameWorld.ask(null));
    }

    @Test
    void whoOnlyTriggeredItDoesNotCount() {
        assertFalse(Cart.triggers());
        assertTrue(Cart.isInvolved());
    }

    @Test
    void aMediatorAsksForOthers() {
        assertTrue(Cart.letsAsk());
        assertFalse(Mediator.ask());
        assertFalse(Cart.asksWithoutMediator());
    }

    @Test
    void whoWasNotAskedAtAll() {
        assertFalse(CallStack.isDirect(GameWorld.class, null, CART));
    }
}
