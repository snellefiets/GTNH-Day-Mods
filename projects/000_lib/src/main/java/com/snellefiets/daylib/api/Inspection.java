package com.snellefiets.daylib.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IChatComponent;

/**
 * What the Inspection Glass shows about one block. The lines are translated on the client, so use
 * {@link net.minecraft.util.ChatComponentTranslation} and give them a color with a
 * {@link net.minecraft.util.ChatStyle}.
 */
public final class Inspection {

    private final ItemStack subject;
    private final List<IChatComponent> brief = new ArrayList<>();
    private final List<Section> sections = new ArrayList<>();

    /** @param subject its picture and its name stand at the top */
    public Inspection(ItemStack subject) {
        this.subject = subject;
    }

    /** One more line in the small box. Three are plenty. */
    public Inspection brief(IChatComponent line) {
        brief.add(line);
        return this;
    }

    /** One more section in the report. A section without lines is not shown. */
    public Section section(IChatComponent title) {
        Section section = new Section(title);
        sections.add(section);
        return section;
    }

    public ItemStack subject() {
        return subject;
    }

    public List<IChatComponent> brief() {
        return Collections.unmodifiableList(brief);
    }

    public List<Section> sections() {
        return Collections.unmodifiableList(sections);
    }

    /** A title on the left and its lines on the right. */
    public static final class Section {

        private final IChatComponent title;
        private final List<IChatComponent> lines = new ArrayList<>();

        private Section(IChatComponent title) {
            this.title = title;
        }

        public Section line(IChatComponent line) {
            lines.add(line);
            return this;
        }

        public IChatComponent title() {
            return title;
        }

        public List<IChatComponent> lines() {
            return Collections.unmodifiableList(lines);
        }
    }
}
