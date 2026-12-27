package com.snellefiets.daylib.tickbreak.client;

import java.util.Collection;
import java.util.Collections;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;

import com.github.lunatrius.ingameinfo.Alignment;
import com.github.lunatrius.ingameinfo.client.gui.InfoText;
import com.github.lunatrius.ingameinfo.value.Value;
import com.github.lunatrius.ingameinfo.value.ValueComplex;
import com.github.lunatrius.ingameinfo.value.ValueSimple;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Hangs one more line below those of InGame Info XML, in memory only. Its files stay as they are. This class may only
 * be
 * loaded if that mod is there.
 */
public final class CountdownLine {

    private static final String ICON = "daylib:textures/gui/hourglass.png";

    /** The text of the line. If it is empty, InGame Info XML leaves the line out. */
    private static final class Countdown extends Value {

        private final CountdownView view;
        private final Value icon = new ValueComplex.ValueIcon();

        Countdown(CountdownView view) {
            this.view = view;
            icon.values.add(new ValueSimple.ValueString().setRawValue(ICON, true));
            // This way the icon learns which line it belongs to
            values.add(icon);
        }

        @Override
        public String getValue() {
            if (!view.isVisible()) return "";
            String time = EnumChatFormatting.DARK_GREEN + view.time() + EnumChatFormatting.RESET;
            String name = EnumChatFormatting.AQUA + I18n.format("daylib.tickbreak.name") + EnumChatFormatting.RESET;
            return icon.getReplacedValue() + " " + I18n.format("daylib.tickbreak.countdown", time, name);
        }

        @Override
        public boolean isSimple() {
            return false;
        }

        @Override
        public boolean isValidSize() {
            return true;
        }
    }

    private final InfoText line;

    public CountdownLine(CountdownView view) {
        line = new InfoText(Alignment.TOPLEFT, Collections.singletonList(new Countdown(view)));
    }

    /** When InGame Info XML reads its file again, it throws all lines away. */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Collection<InfoText> lines = Alignment.TOPLEFT.getLines();
        if (!lines.contains(line)) lines.add(line);
    }
}
