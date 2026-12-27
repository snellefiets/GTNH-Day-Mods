package com.snellefiets.daylib.tickbreak;

import net.minecraft.util.ResourceLocation;

import com.snellefiets.daylib.api.ITickbreakTask;

/** What the window shows at one moment. It never changes, so every thread may read it. */
public final class TickbreakProgress {

    public final String text;
    public final String countText;
    public final ResourceLocation image;
    public final int done;
    public final int total;

    public TickbreakProgress(String text, String countText, ResourceLocation image, int done, int total) {
        this.text = text;
        this.countText = countText;
        this.image = image;
        this.done = done;
        this.total = total;
    }

    static TickbreakProgress of(ITickbreakTask task, int done, int total) {
        return new TickbreakProgress(task.text(), task.countText(), task.image(), done, total);
    }

    /** Whether both belong to the same task. */
    public boolean isSameTask(TickbreakProgress other) {
        return other != null && text.equals(other.text) && image.equals(other.image);
    }
}
