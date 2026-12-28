package com.snellefiets.daywaterflows.flow;

import java.util.Set;

/** Who has just triggered this? Answers only by the name of the class, foreign mods do not have to be there. */
public final class CallStack {

    private static final StackAccess STACK = new StackAccess();

    private CallStack() {}

    /** Is one of these classes working right now? */
    public static boolean contains(Set<String> names) {
        for (Class<?> type : STACK.classes()) {
            if (names.contains(type.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Did one of these classes ask here itself? {@link #contains} also says yes if it only gave the trigger further
     * down.
     *
     * @param asked    the class that is answering. If it passes a question on internally, the one that came from
     *                 outside counts
     * @param mediator asks for others, then whoever gave it the job counts. null if there must not be one
     */
    public static boolean isDirect(Class<?> asked, String mediator, Set<String> names) {
        Class<?>[] classes = STACK.classes();
        int i = 0;
        while (i < classes.length && classes[i] != asked) {
            i++;
        }
        while (i < classes.length && classes[i] == asked) {
            i++;
        }
        if (mediator != null) {
            if (i >= classes.length || !classes[i].getName()
                .equals(mediator)) {
                return false;
            }
            i++;
        }
        return i < classes.length && names.contains(classes[i].getName());
    }

    /**
     * This is the only way to get at the stack in Java 8 without turning all of it into text. That would be much
     * slower.
     */
    private static final class StackAccess extends SecurityManager {

        Class<?>[] classes() {
            return getClassContext();
        }
    }
}
