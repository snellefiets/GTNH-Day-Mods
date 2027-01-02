package com.snellefiets.dayblocklabels.client;

import java.util.List;
import java.util.function.Supplier;

import com.snellefiets.dayblocklabels.label.Inscription;
import com.snellefiets.dayblocklabels.label.InscriptionChange;
import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.network.InscriptionMessage;
import com.snellefiets.dayblocklabels.network.Network;
import com.snellefiets.dayblocklabels.window.LabelContainer;

/** The inscription of the open label. It is read from the client's copy, changes are only asked for at the server. */
final class InscriptionAccess {

    private final LabelContainer container;

    InscriptionAccess(LabelContainer container) {
        this.container = container;
    }

    Inscription current() {
        Label label = container.label();
        return label == null ? new Inscription() : label.inscription();
    }

    void request(InscriptionChange change, String text) {
        Network.CHANNEL.sendToServer(new InscriptionMessage(container.windowId, change, text));
    }

    WordList textLabels() {
        return new WordList(
            "",
            () -> current().textLabels(),
            InscriptionChange.ADD_TEXT_LABEL,
            InscriptionChange.REMOVE_TEXT_LABEL);
    }

    WordList tags() {
        return new WordList(
            Inscription.TAG_SIGN,
            () -> current().tags(),
            InscriptionChange.ADD_TAG,
            InscriptionChange.REMOVE_TAG);
    }

    /** Either the labels or the tags. */
    final class WordList {

        /** Stands in front of every word. */
        final String sign;
        private final Supplier<List<String>> words;
        private final InscriptionChange add;
        private final InscriptionChange remove;

        private WordList(String sign, Supplier<List<String>> words, InscriptionChange add, InscriptionChange remove) {
            this.sign = sign;
            this.words = words;
            this.add = add;
            this.remove = remove;
        }

        List<String> all() {
            return words.get();
        }

        void add(String word) {
            request(add, word);
        }

        void remove(String word) {
            request(remove, word);
        }
    }
}
