package wni.pixui.api;

import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

public abstract class PixScreen extends GuiScreen {

    protected final PixUi ui = new PixUi();

    private boolean prevMouseDown = false;
    private int pendingScroll = 0;

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int dWheel = Mouse.getEventDWheel();
        if (dWheel != 0) {
            pendingScroll += Integer.signum(dWheel);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        boolean isDown = Mouse.isButtonDown(0);
        boolean clicked = isDown && !prevMouseDown;
        boolean released = !isDown && prevMouseDown;

        ui.beginFrame(mouseX, mouseY, isDown, clicked, released, pendingScroll);
        renderUi(ui);
        ui.endFrame();

        prevMouseDown = isDown;
        pendingScroll = 0;
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    protected abstract void renderUi(PixUi ui);

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
