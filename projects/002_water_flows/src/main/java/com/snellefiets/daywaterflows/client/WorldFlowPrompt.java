package com.snellefiets.daywaterflows.client;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiErrorScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraftforge.client.event.GuiScreenEvent;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.flow.FlowSwitches;
import com.snellefiets.daywaterflows.flow.WorldFlowFile;
import com.snellefiets.daywaterflows.flow.WorldFlowSettings;
import com.snellefiets.daywaterflows.flow.WorldFlowState;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Asks once in every world what should flow, and also puts a button into the world selection for it. Worlds from before
 * water could seep are asked once more.
 */
public final class WorldFlowPrompt {

    /** The screen itself only counts up to 7. */
    private static final int BUTTON = 7302;
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_MARGIN = 6;
    /** Which world is selected, none below 0. And with it all that can be chosen. */
    private static final Field SELECTED = ReflectionHelper.findField(GuiSelectWorld.class, "field_146640_r");
    private static final Field WORLDS = ReflectionHelper.findField(GuiSelectWorld.class, "field_146639_s");

    /** It has already asked in this world. Whoever wants to decide later is left alone until the next loading. */
    private WorldFlowState asked;
    /** {@code null} as long as the world selection has not been open. */
    private GuiButton button;

    // At the first opening --------------------------------------------------------------------

    /** Waits until the player is in the world and no other screen is open. */
    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || minecraft.thePlayer == null
            || minecraft.currentScreen != null
            || !minecraft.isIntegratedServerRunning()) {
            return;
        }
        WorldFlowState world = FlowSwitches.worldState();
        if (world != null && world != asked && (world.waitsForChoice() || world.isNewToSeeping())) {
            asked = world;
            minecraft.displayGuiScreen(
                ask(
                    world,
                    minecraft.getIntegratedServer()
                        .getWorldName()));
        }
    }

    private static WorldFlowScreen ask(WorldFlowState world, String name) {
        if (world.isNewToSeeping()) {
            return WorldFlowScreen.news(name, world.settings(), world::answer, () -> explainLater("still_tight"));
        }
        return WorldFlowScreen.question(name, world::answer, () -> explainLater("stands_still"));
    }

    private static void explainLater(String text) {
        Minecraft.getMinecraft().thePlayer
            .addChatMessage(new ChatComponentTranslation(DayWaterFlows.MOD_ID + ".world." + text));
    }

    // In the world selection ------------------------------------------------------------------

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public void onOpen(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof GuiSelectWorld) {
            // There is no more room at the bottom, but there is beside the title
            button = new GuiButton(
                BUTTON,
                event.gui.width - BUTTON_WIDTH - BUTTON_MARGIN,
                BUTTON_MARGIN,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                WorldFlowScreen.text("button"));
            event.buttonList.add(button);
        }
    }

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Pre event) {
        if (event.gui instanceof GuiSelectWorld worldList && button != null) {
            button.enabled = selected(worldList) != null;
        }
    }

    @SubscribeEvent
    public void onClick(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.gui instanceof GuiSelectWorld worldList && event.button == button) {
            event.setCanceled(true);
            SaveFormatComparator world = selected(worldList);
            if (world != null) {
                open(worldList, world);
            }
        }
    }

    private static SaveFormatComparator selected(GuiSelectWorld worldList) {
        try {
            int number = SELECTED.getInt(worldList);
            List<?> worlds = (List<?>) WORLDS.get(worldList);
            return worlds == null || number < 0 || number >= worlds.size() ? null
                : (SaveFormatComparator) worlds.get(number);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void open(GuiSelectWorld worldList, SaveFormatComparator world) {
        File folder = new File(
            FMLClientHandler.instance()
                .getSavesDirectory(),
            world.getFileName());
        Minecraft minecraft = Minecraft.getMinecraft();
        try {
            WorldFlowState state = WorldFlowFile.read(folder);
            minecraft.displayGuiScreen(
                WorldFlowScreen
                    .beforehand(worldList, world.getDisplayName(), state, chosen -> save(folder, state, chosen)));
        } catch (IOException e) {
            showError(folder, e);
        }
    }

    private static void save(File folder, WorldFlowState state, WorldFlowSettings chosen) {
        state.answer(chosen);
        try {
            WorldFlowFile.write(folder, state);
        } catch (IOException e) {
            showError(folder, e);
        }
    }

    private static void showError(File folder, IOException error) {
        DayWaterFlows.LOG.error("World file in {}", folder, error);
        Minecraft.getMinecraft()
            .displayGuiScreen(new GuiErrorScreen(WorldFlowScreen.text("error"), error.toString()));
    }
}
