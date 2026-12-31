package com.snellefiets.daycreatures.mind;

/** Four needs, each from 0 (none) to 1 (full). */
public final class Needs {

    public float fear;
    public float hunger;
    public float curiosity;
    public float tiredness;

    /** Lets time pass for an animal that always finds enough to eat. */
    public void pass(int ticks, Temperament temperament) {
        pass(ticks, temperament, Weights.CONTENT);
    }

    /**
     * Lets time pass. A curious animal gets bored sooner, a bold one forgets a fright sooner.
     *
     * @param fed from 0, starving, to 1, full: whoever found little lately looks for food more often
     */
    public void pass(int ticks, Temperament temperament, float fed) {
        hunger = clamp(hunger + ticks / Weights.HUNGER_TICKS * (Weights.APPETITE - fed));
        curiosity = clamp(curiosity + ticks / Weights.CURIOSITY_TICKS * (0.5F + temperament.curiousness));
        tiredness = clamp(tiredness + ticks / Weights.TIREDNESS_TICKS);
        fear = clamp(fear - ticks / Weights.FEAR_TICKS * (0.5F + temperament.boldness));
    }

    static float clamp(float value) {
        return Math.max(0, Math.min(1, value));
    }
}
