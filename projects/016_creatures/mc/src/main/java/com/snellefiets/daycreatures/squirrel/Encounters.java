package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Member;

/** What it does when others of its kind are around: stops for a moment, or makes room. */
final class Encounters {

    private static final int SHORTEST_STOP = 10;
    private static final int LONGEST_STOP = 20;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    private final Company company;
    private final Spreading spreading;

    Encounters(SquirrelMind mind, Company company) {
        this.mind = mind;
        this.company = company;
        animal = mind.animal;
        spreading = mind.spreading();
    }

    /**
     * Notices who is around, and whether there are too many.
     *
     * @param elapsed ticks since the last time
     */
    void look(int elapsed) {
        Goal goal = mind.goal();
        company.member.small = animal.vitals()
            .isNewborn();
        Member stranger = company.meet();
        // Only those that run past each other are surprised
        if (!mind.agenda.isWalking() || goal == Goal.FLEE || company.member.small) stranger = null;
        if (goal == Goal.SPREAD) spreading.travel(elapsed);
        boolean isBusy = goal == Goal.FLEE || goal == Goal.SLEEP
            || !animal.level()
                .isBrightOutside();
        if (!isBusy && mind.agenda.isSitting() && setsOut()) return;
        if (!isBusy && !spreading.isResting() && company.isTooMuch()) {
            makeRoom(stranger);
            return;
        }
        spreading.stay();
        if (stranger != null) stopFor(stranger);
    }

    /** Something takes it away from where it rests. */
    private boolean setsOut() {
        if (company.lostParent()) {
            mind.begin(Goal.EXPLORE);
        } else if (mind.goal() != Goal.SPREAD && spreading.continuesJourney()) {
            mind.begin(Goal.SPREAD);
        } else {
            return false;
        }
        return true;
    }

    private void makeRoom(Member stranger) {
        if (!company.member.onTheWay()) {
            spreading.leaveSoon();
        } else if (!spreading.isAboutToLeave() && (stranger != null || spreading.seesWhereItGoes())) {
            spreading.leaveIn(mind.agenda.isWalking() ? stopFor(stranger) : 0);
        }
    }

    /**
     * Stops, sits up and looks. Then it goes on as before.
     *
     * @param other {@code null} if it is nobody in particular
     * @return ticks until then
     */
    private int stopFor(Member other) {
        int ticks = SHORTEST_STOP + mind.random()
            .nextInt(LONGEST_STOP - SHORTEST_STOP + 1);
        SitStep stop = SitStep.ticks(mind, Pose.SIT, ticks);
        if (other != null) stop.watch(company.animalOf(other));
        mind.agenda.interrupt(stop);
        return ticks;
    }
}
