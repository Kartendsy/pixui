package wni.pixui.internal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;

public final class ScissorStack {

    private static final int MAX_DEPTH = 16;
    private final int[] x1 = new int[MAX_DEPTH];
    private final int[] y1 = new int[MAX_DEPTH];
    private final int[] x2 = new int[MAX_DEPTH];
    private final int[] y2 = new int[MAX_DEPTH];
    private int depth = 0;

    public void push(int guiX, int guiY, int guiW, int guiH) {
        if (depth >= MAX_DEPTH) return;

        int nx1 = guiX;
        int ny1 = guiY;
        int nx2 = guiX + Math.max(0, guiW);
        int ny2 = guiY + Math.max(0, guiH);

        // Intersect dengan scissor induk jika ada
        if (depth > 0) {
            nx1 = Math.max(nx1, x1[depth - 1]);
            ny1 = Math.max(ny1, y1[depth - 1]);
            nx2 = Math.min(nx2, x2[depth - 1]);
            ny2 = Math.min(ny2, y2[depth - 1]);
        }

        x1[depth] = nx1;
        y1[depth] = ny1;
        x2[depth] = nx2;
        y2[depth] = ny2;
        depth++;

        applyGlScissor(nx1, ny1, Math.max(0, nx2 - nx1), Math.max(0, ny2 - ny1));
    }

    public void pop() {
        if (depth <= 0) return;
        depth--;
        if (depth == 0) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            int idx = depth - 1;
            applyGlScissor(x1[idx], y1[idx], Math.max(0, x2[idx] - x1[idx]), Math.max(0, y2[idx] - y1[idx]));
        }
    }

    public boolean isVisible(int guiX, int guiY, int guiW, int guiH) {
        if (depth == 0) return true;
        int idx = depth - 1;
        return guiX + guiW > x1[idx] && guiX < x2[idx] && guiY + guiH > y1[idx] && guiY < y2[idx];
    }

    public void reset() {
        depth = 0;
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void applyGlScissor(int gx, int gy, int gw, int gh) {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);
        int scale = sr.getScaleFactor();

        int glX = gx * scale;
        int glY = mc.displayHeight - (gy + gh) * scale;
        int glW = gw * scale;
        int glH = gh * scale;

        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(Math.max(0, glX), Math.max(0, glY), Math.max(0, glW), Math.max(0, glH));
    }
}
