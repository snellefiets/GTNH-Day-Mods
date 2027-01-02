package com.snellefiets.dayblocklabels.client;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import com.snellefiets.dayblocklabels.label.BlockFace;
import com.snellefiets.dayblocklabels.label.Label;

/** The measured faces for drawing, because measuring again for every picture would be slow with many labels. */
final class FaceMemory {

    static final int VALID_TICKS = 20;

    /** A label that is gone takes its entry with it. */
    private final Map<Label, Measured> faces = new WeakHashMap<>();

    /** @param now in ticks. If it runs backwards, as in another world, the face is measured again */
    BlockFace get(Label label, long now, Supplier<BlockFace> measure) {
        Measured known = faces.get(label);
        if (known != null && now >= known.at && now - known.at < VALID_TICKS) return known.face;
        BlockFace face = measure.get();
        faces.put(label, new Measured(face, now));
        return face;
    }

    private static final class Measured {

        final BlockFace face;
        final long at;

        Measured(BlockFace face, long at) {
            this.face = face;
            this.at = at;
        }
    }
}
