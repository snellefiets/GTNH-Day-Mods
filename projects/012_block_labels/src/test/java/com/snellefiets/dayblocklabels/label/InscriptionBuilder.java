package com.snellefiets.dayblocklabels.label;

/** Inscriptions for tests in other packages. */
public final class InscriptionBuilder {

    private final Inscription inscription = new Inscription();

    public InscriptionBuilder name(String name) {
        inscription.setName(name);
        return this;
    }

    public InscriptionBuilder textLabels(String... labels) {
        for (String label : labels) inscription.addTextLabel(label);
        return this;
    }

    public InscriptionBuilder tags(String... tags) {
        for (String tag : tags) inscription.addTag(tag);
        return this;
    }

    public Inscription build() {
        return inscription;
    }
}
