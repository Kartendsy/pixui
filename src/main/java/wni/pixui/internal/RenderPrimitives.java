package wni.pixui.internal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public final class RenderPrimitives {

    public static void drawRect(int x, int y, int w, int h, int argb) {
        if (w <= 0 || h <= 0) return;
        float a = ((argb >> 24) & 0xFF) / 255.0F;
        float r = ((argb >> 16) & 0xFF) / 255.0F;
        float g = ((argb >> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buf = tessellator.getBuffer();

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.color(r, g, b, a);

        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        buf.pos(x, y + h, 0.0D).endVertex();
        buf.pos(x + w, y + h, 0.0D).endVertex();
        buf.pos(x + w, y, 0.0D).endVertex();
        buf.pos(x, y, 0.0D).endVertex();
        tessellator.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawBorder(int x, int y, int w, int h, int thickness, int argb) {
        drawRect(x, y, w, thickness, argb); // Atas
        drawRect(x, y + h - thickness, w, thickness, argb); // Bawah
        drawRect(x, y + thickness, thickness, h - thickness * 2, argb); // Kiri
        drawRect(x + w - thickness, y + thickness, thickness, h - thickness * 2, argb); // Kanan
    }

    public static void drawText(String text, int x, int y, int argb, boolean shadow) {
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        if (shadow) {
            fr.drawStringWithShadow(text, x, y, argb);
        } else {
            fr.drawString(text, x, y, argb);
        }
    }

    public static void drawItemStack(ItemStack stack, int x, int y, boolean overlay) {
        if (stack.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableDepth();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        if (overlay) {
            mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRenderer, stack, x, y, null);
        }
        GlStateManager.disableDepth();
        RenderHelper.disableStandardItemLighting();
    }
}
