package com.snellefiets.dayblocklabels.label;

import java.util.function.BiPredicate;

/** What a player can do to an inscription. The order is part of the message to the server. */
public enum InscriptionChange {

    SET_NAME(Inscription::setName),
    ADD_TEXT_LABEL(Inscription::addTextLabel),
    REMOVE_TEXT_LABEL(Inscription::removeTextLabel),
    ADD_TAG(Inscription::addTag),
    REMOVE_TAG(Inscription::removeTag),
    CLEAR((inscription, text) -> inscription.clear());

    private final BiPredicate<Inscription, String> change;

    InscriptionChange(BiPredicate<Inscription, String> change) {
        this.change = change;
    }

    /** @return whether something changed */
    boolean apply(Inscription inscription, String text) {
        return change.test(inscription, text);
    }
}
