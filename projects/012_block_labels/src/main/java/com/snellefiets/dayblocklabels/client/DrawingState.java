package com.snellefiets.dayblocklabels.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/**
 * How far OpenGL was before a block or item of another mod was drawn. If that crashes, whatever it left open is closed
 * again, otherwise everything drawn afterwards would be wrong.
 */
final class DrawingState {

    private final int textureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
    private final int attributes = GL11.glGetInteger(GL11.GL_ATTRIB_STACK_DEPTH);
    private final int textures = GL11.glGetInteger(GL11.GL_TEXTURE_STACK_DEPTH);
    private final int projections = GL11.glGetInteger(GL11.GL_PROJECTION_STACK_DEPTH);
    private final int modelviews = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);

    /** Afterwards matrix calls go to the modelview again. */
    void restore() {
        finishStarted();
        // First, because the attributes may contain the matrix mode
        for (int i = surplus(GL11.GL_ATTRIB_STACK_DEPTH, attributes); i > 0; i--) GL11.glPopAttrib();
        OpenGlHelper.setActiveTexture(textureUnit);
        popMatrices(GL11.GL_TEXTURE, GL11.GL_TEXTURE_STACK_DEPTH, textures);
        popMatrices(GL11.GL_PROJECTION, GL11.GL_PROJECTION_STACK_DEPTH, projections);
        popMatrices(GL11.GL_MODELVIEW, GL11.GL_MODELVIEW_STACK_DEPTH, modelviews);
    }

    /** A picture that was started has to be finished, otherwise the next one crashes. */
    private static void finishStarted() {
        try {
            Tessellator.instance.draw();
        } catch (IllegalStateException nothingStarted) {
            // Then everything is fine
        }
        Tessellator.instance.setTranslation(0, 0, 0);
    }

    /** OpenGL only takes matrices from the stack of the chosen mode. */
    private static void popMatrices(int mode, int depth, int before) {
        GL11.glMatrixMode(mode);
        for (int i = surplus(depth, before); i > 0; i--) GL11.glPopMatrix();
    }

    private static int surplus(int depth, int before) {
        return GL11.glGetInteger(depth) - before;
    }
}
