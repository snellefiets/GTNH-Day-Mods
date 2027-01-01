package com.snellefiets.dayblocklabels.window;

import com.snellefiets.dayblocklabels.label.Label;

/** What the buttons of the window set. The client only sends the number of a button. */
public enum LabelSetting {

    POSITION(0, Label.POSITIONS),
    SIZE(10, Label.SIZES),
    /** One button that turns it further. */
    ROTATION(20, 1),
    WOOD(30, Label.WOOD_TYPES);

    private final int firstButton;
    private final int values;

    LabelSetting(int firstButton, int values) {
        this.firstButton = firstButton;
        this.values = values;
    }

    /** @return the number of the button for this value */
    public int button(int value) {
        return firstButton + value;
    }

    /** @return {@code null} if no button has this number */
    static LabelSetting of(int button) {
        for (LabelSetting setting : values()) {
            if (button >= setting.firstButton && button < setting.firstButton + setting.values) return setting;
        }
        return null;
    }

    int value(int button) {
        return button - firstButton;
    }
}
