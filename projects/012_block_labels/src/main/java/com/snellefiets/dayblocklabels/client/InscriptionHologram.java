package com.snellefiets.dayblocklabels.client;

import java.nio.FloatBuffer;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.snellefiets.dayblocklabels.client.InscriptionLines.Kind;
import com.snellefiets.dayblocklabels.client.InscriptionLines.Line;
import com.snellefiets.dayblocklabels.label.Inscription;
import com.snellefiets.dayblocklabels.label.InscriptionFinder;
import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.label.TileLabel;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/** Shows through the Holo Glasses what the block one looks at is called, below the hologram of HoloInventory. */
public final class InscriptionHologram {

    /** Size of one pixel of the font at a distance of one block. The text looks the same size from everywhere. */
    private static final double PIXEL = 0.0035;
    /** Labels and tags are smaller than the name. */
    private static final float WORDS_SCALE = 0.75F;
    private static final int MAX_WORDS_WIDTH = 200;
    private static final int LINE_HEIGHT = 11;
    private static final int PADDING = 4;
    /** HoloInventory draws one block in front of the center of the block, so this does the same. */
    private static final double IN_FRONT = 1;
    private static final double NEAREST = 0.5;
    /** From a short distance the hologram is larger than the screen. Below this slope nobody would see the text. */
    private static final double LOWEST_SLOPE = 0.55;

    private static final int BACKGROUND = 0x90000000;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int TEXT_LABELS_COLOR = 0xFFFFD27F;
    private static final int TAGS_COLOR = 0xFF7FD4FF;

    private final HoloGlassesView glasses = new HoloGlassesView();
    private final FloatBuffer projection = matrix("projection", "field_74595_k");
    private final FloatBuffer modelview = matrix("modelview", "field_74594_j");

    private int checkedInTick = -1;
    /** The block the text belongs to. */
    private ChunkPosition place = new ChunkPosition(0, 0, 0);
    private List<Line> lines = Collections.emptyList();

    /** After HoloInventory, because the text goes below its hologram. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void draw(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.type != RenderGameOverlayEvent.ElementType.HELMET || mc.objectMouseOver == null) return;
        if (mc.thePlayer.ticksExisted != checkedInTick) {
            checkedInTick = mc.thePlayer.ticksExisted;
            read(mc);
        }
        if (!lines.isEmpty()) drawInWorld(mc, event.partialTicks);
    }

    // region Reading

    /** Takes over what the player looks at right now. */
    private void read(Minecraft mc) {
        lines = Collections.emptyList();
        MovingObjectPosition target = mc.objectMouseOver;
        if (target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        List<Inscription> inscriptions = inscriptionsAt(mc.theWorld, target);
        if (inscriptions.isEmpty() || !glasses.isOn(mc)) return;
        place = namedBlock(mc.theWorld, target);
        lines = new InscriptionLines(mc.fontRenderer::getStringWidth, MAX_WORDS_WIDTH).of(inscriptions);
    }

    private static List<Inscription> inscriptionsAt(World world, MovingObjectPosition target) {
        if (!(tileAt(world, target) instanceof TileLabel tile)) {
            return InscriptionFinder.inscriptions(world, target.blockX, target.blockY, target.blockZ, target.sideHit);
        }
        Label label = tile.label(target.sideHit);
        if (label == null || !label.isInscribed()) return Collections.emptyList();
        return Collections.singletonList(label.inscription());
    }

    /** Whoever looks at a label means the block behind it. */
    private static ChunkPosition namedBlock(World world, MovingObjectPosition target) {
        return tileAt(world, target) instanceof TileLabel tile ? tile.blockBehind(target.sideHit)
            : new ChunkPosition(target.blockX, target.blockY, target.blockZ);
    }

    private static TileEntity tileAt(World world, MovingObjectPosition target) {
        return world.getTileEntity(target.blockX, target.blockY, target.blockZ);
    }

    // endregion
    // region Drawing

    private void drawInWorld(Minecraft mc, float partialTicks) {
        EntityLivingBase eye = mc.renderViewEntity;
        double dx = place.chunkPosX + 0.5 - between(eye.lastTickPosX, eye.posX, partialTicks);
        double dy = place.chunkPosY + 0.5 - between(eye.lastTickPosY, eye.posY, partialTicks);
        double dz = place.chunkPosZ + 0.5 - between(eye.lastTickPosZ, eye.posZ, partialTicks);
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double fromEye = Math.max(NEAREST, distance - IN_FRONT);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadMatrix(projection);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadMatrix(modelview);

        GL11.glTranslated(dx, dy, dz);
        GL11.glRotatef(-RenderManager.instance.playerViewY, 0, 1, 0);
        GL11.glRotatef(RenderManager.instance.playerViewX, 1, 0, 0);
        GL11.glTranslated(0, 0, fromEye - distance);
        double pixel = PIXEL * fromEye;
        // From here on x counts to the right and y down, in pixels of the font
        GL11.glScaled(-pixel, -pixel, pixel);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        drawText(mc.fontRenderer, top(fromEye, pixel));

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** @return where the text begins, in pixels below the center of the block */
    private int top(double fromEye, double pixel) {
        int height = lines.size() * LINE_HEIGHT;
        float hologram = glasses.reachBelowCenter();
        if (hologram <= 0) return -height / 2;
        int lowest = (int) (LOWEST_SLOPE * fromEye / pixel) - height;
        return Math.min((int) (hologram / pixel) + PADDING, lowest);
    }

    private void drawText(FontRenderer font, int top) {
        float widest = 0;
        for (Line line : lines) widest = Math.max(widest, font.getStringWidth(line.text) * scale(line.kind));
        int half = (int) Math.ceil(widest / 2) + PADDING;
        Gui.drawRect(-half, top - PADDING / 2, half, top + lines.size() * LINE_HEIGHT, BACKGROUND);
        GL11.glEnable(GL11.GL_BLEND);
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            float scale = scale(line.kind);
            GL11.glPushMatrix();
            GL11.glTranslatef(0, top + i * LINE_HEIGHT, 0);
            GL11.glScalef(scale, scale, 1);
            font.drawStringWithShadow(line.text, -font.getStringWidth(line.text) / 2, 1, color(line.kind));
            GL11.glPopMatrix();
        }
    }

    private static float scale(Kind kind) {
        return kind == Kind.NAME ? 1 : WORDS_SCALE;
    }

    private static int color(Kind kind) {
        if (kind == Kind.NAME) return NAME_COLOR;
        return kind == Kind.TEXT_LABELS ? TEXT_LABELS_COLOR : TAGS_COLOR;
    }

    private static double between(double before, double now, float partialTicks) {
        return before + (now - before) * partialTicks;
    }

    /** The view of the world, as Minecraft remembers it. While the overlay is drawn, OpenGL only knows the screen. */
    private static FloatBuffer matrix(String... names) {
        return ReflectionHelper.getPrivateValue(ActiveRenderInfo.class, null, names);
    }

    // endregion
}
