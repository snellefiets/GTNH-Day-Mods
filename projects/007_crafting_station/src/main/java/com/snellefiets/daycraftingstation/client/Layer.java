package com.snellefiets.daycraftingstation.client;

import org.lwjgl.opengl.GL11;

/** Where a {@link WindowPart} draws. */
public final class Layer {

    /** NEI is this much further in front while others may draw. */
    private static final int NEI_DEPTH = 200;

    private Layer() {}

    /** On the window, but behind what hangs on the mouse. */
    public static void onWindow(Runnable drawing) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        GL11.glTranslatef(0, 0, -NEI_DEPTH);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glColor4f(1, 1, 1, 1);
        drawing.run();
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }
}
