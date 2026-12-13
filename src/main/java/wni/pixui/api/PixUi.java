package wni.pixui.api;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import wni.pixui.internal.RenderPrimitives;
import wni.pixui.internal.ScissorStack;

public final class PixUi {

    public final PixTheme theme = new PixTheme();
    private final ScissorStack scissor = new ScissorStack();

    // Input state per frame
    public int mouseX, mouseY;
    public boolean mouseDown;
    public boolean mouseClicked;
    public boolean mouseReleased;
    public int scrollDelta;

    // Layout cursor stack (zero-allocation)
    private static final int MAX_LAYOUT = 16;
    private final int[] curX = new int[MAX_LAYOUT];
    private final int[] curY = new int[MAX_LAYOUT];
    private final int[] maxW = new int[MAX_LAYOUT];
    private final boolean[] horizontal = new boolean[MAX_LAYOUT];
    private final int[] rowHeight = new int[MAX_LAYOUT];
    private int layoutDepth = 0;

    // Active ID untuk drag/focus
    private int activeId = 0;

    public void beginFrame(int mouseX, int mouseY, boolean mouseDown, boolean mouseClicked, boolean mouseReleased, int scrollDelta) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.mouseDown = mouseDown;
        this.mouseClicked = mouseClicked;
        this.mouseReleased = mouseReleased;
        this.scrollDelta = scrollDelta;
        this.layoutDepth = 0;
        this.scissor.reset();
        if (mouseReleased) {
            this.activeId = 0;
        }
    }

    public void endFrame() {
        this.scissor.reset();
        this.scrollDelta = 0;
    }

    // --- LAYOUT ---

    public void beginColumn(int x, int y, int width) {
        pushLayout(x, y, width, false);
    }

    public void beginRow(int x, int y, int width) {
        pushLayout(x, y, width, true);
    }

    private void pushLayout(int x, int y, int width, boolean isRow) {
        if (layoutDepth >= MAX_LAYOUT) return;
        curX[layoutDepth] = x;
        curY[layoutDepth] = y;
        maxW[layoutDepth] = width;
        horizontal[layoutDepth] = isRow;
        rowHeight[layoutDepth] = 0;
        layoutDepth++;
    }

    public void endLayout() {
        if (layoutDepth > 0) layoutDepth--;
    }

    private int nextX() {
        return layoutDepth > 0 ? curX[layoutDepth - 1] : 0;
    }

    private int nextY() {
        return layoutDepth > 0 ? curY[layoutDepth - 1] : 0;
    }

    private int availW() {
        return layoutDepth > 0 ? maxW[layoutDepth - 1] : 100;
    }

    private void advance(int w, int h) {
        if (layoutDepth <= 0) return;
        int idx = layoutDepth - 1;
        if (horizontal[idx]) {
            curX[idx] += w + theme.spacing;
            rowHeight[idx] = Math.max(rowHeight[idx], h);
        } else {
            curY[idx] += h + theme.spacing;
        }
    }

    // --- WIDGETS ---

    public void panel(int x, int y, int w, int h) {
        RenderPrimitives.drawRect(x, y, w, h, theme.bgPanel);
        RenderPrimitives.drawBorder(x, y, w, h, 1, theme.border);
    }

    public void label(String text) {
        int x = nextX();
        int y = nextY();
        RenderPrimitives.drawText(text, x, y + 2, theme.textPrimary, false);
        int w = Minecraft.getMinecraft().fontRenderer.getStringWidth(text);
        advance(w, 12);
    }

    public boolean button(int id, String text, int width) {
        int x = nextX();
        int y = nextY();
        int w = width > 0 ? width : availW();
        int h = theme.itemHeight;

        boolean hovered = isHovered(x, y, w, h);
        if (hovered && mouseClicked) {
            activeId = id;
        }

        int bg = activeId == id ? theme.btnActive : hovered ? theme.btnHover : theme.btnNormal;
        RenderPrimitives.drawRect(x, y, w, h, bg);
        RenderPrimitives.drawBorder(x, y, w, h, 1, hovered ? theme.borderActive : theme.border);

        int textW = Minecraft.getMinecraft().fontRenderer.getStringWidth(text);
        RenderPrimitives.drawText(text, x + (w - textW) / 2, y + (h - 8) / 2, theme.textPrimary, false);

        advance(w, h);
        return hovered && mouseReleased && activeId == id;
    }

    public void progressBar(float progress, int width, int color) {
        int x = nextX();
        int y = nextY();
        int w = width > 0 ? width : availW();
        int h = 8;
        float clamped = Math.max(0.0F, Math.min(1.0F, progress));

        RenderPrimitives.drawRect(x, y, w, h, 0xFF0F1117);
        RenderPrimitives.drawRect(x, y, (int) (w * clamped), h, color);
        RenderPrimitives.drawBorder(x, y, w, h, 1, theme.border);
        advance(w, h);
    }

    public boolean itemSlot(int id, ItemStack stack) {
        int x = nextX();
        int y = nextY();
        int size = 18;
        boolean hovered = isHovered(x, y, size, size);

        RenderPrimitives.drawRect(x, y, size, size, hovered ? theme.btnHover : 0xFF0F1117);
        RenderPrimitives.drawBorder(x, y, size, size, 1, hovered ? theme.borderActive : theme.border);
        RenderPrimitives.drawItemStack(stack, x + 1, y + 1, true);

        advance(size, size);
        return hovered && mouseClicked;
    }

    // --- CLIPPING / SCISSOR ---

    public void pushClip(int x, int y, int w, int h) {
        scissor.push(x, y, w, h);
    }

    public void popClip() {
        scissor.pop();
    }

    public boolean isHovered(int x, int y, int w, int h) {
        return scissor.isVisible(mouseX, mouseY, 1, 1) && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
