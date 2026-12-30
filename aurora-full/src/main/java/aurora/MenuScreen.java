package aurora;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

class MenuScreen extends Screen {
    private static final String[] HUD = {"FPS counter", "Coordinates", "Keystrokes"};
    private static final String[] LOOK = {"Panel colour", "Panel brightness", "Accent colour",
            "Transparency", "Roundness", "Animation length"};
    private final long opened = System.currentTimeMillis();
    private final float[] knob = new float[3];
    private boolean look = false;
    private int drag = -1;

    MenuScreen() {
        super(Text.literal("Aurora"));
    }

    private int left() { return width / 2 - 140; }
    private int top() { return height / 2 - 90; }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / (50f + Config.speed * 600f));
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        int x = left(), y = top() + Math.round((1 - ease) * 24);
        Draw.round(ctx, x, y, 280, 180, Config.radius, Config.panel());
        ctx.drawText(textRenderer, "AURORA", x + 12, y + 12, Config.accent(), true);
        tab(ctx, "HUD", x + 8, y + 32, !look);
        tab(ctx, "Look", x + 8, y + 52, look);

        String[] names = look ? LOOK : HUD;
        for (int i = 0; i < names.length; i++) {
            int ry = y + 14 + i * 26;
            ctx.drawText(textRenderer, names[i], x + 82, ry + 3, 0xFFFFFFFF, true);
            if (look) {
                Draw.round(ctx, x + 180, ry + 5, 88, 4, 2, 0x55FFFFFF);
                int kx = x + 180 + Math.round(value(i) * 82);
                Draw.round(ctx, kx, ry + 1, 6, 12, 3, Config.accent());
            } else {
                boolean on = on(i);
                knob[i] += ((on ? 1 : 0) - knob[i]) * Math.min(1f, delta * 0.6f);
                Draw.round(ctx, x + 242, ry, 26, 14, 7, on ? Config.accent() : 0x55FFFFFF);
                Draw.round(ctx, x + 244 + Math.round(knob[i] * 12), ry + 2, 10, 10, 5, 0xFFFFFFFF);
            }
        }
    }

    private void tab(DrawContext ctx, String name, int x, int y, boolean selected) {
        if (selected) Draw.round(ctx, x, y, 62, 16, Config.radius, Config.accent());
        ctx.drawText(textRenderer, name, x + 7, y + 4, 0xFFFFFFFF, true);
    }

    private boolean on(int i) {
        return i == 0 ? Config.fps : i == 1 ? Config.coords : Config.keys;
    }

    private float value(int i) {
        return switch (i) {
            case 0 -> Config.panelHue;
            case 1 -> (Config.panelLight - 0.05f) / 0.4f;
            case 2 -> Config.accentHue;
            case 3 -> Config.see / 0.8f;
            case 4 -> Config.radius / 16f;
            default -> Config.speed;
        };
    }

    private void slide(double mx) {
        float v = (float) Math.max(0, Math.min(1, (mx - left() - 180) / 88.0));
        switch (drag) {
            case 0 -> Config.panelHue = v;
            case 1 -> Config.panelLight = 0.05f + v * 0.4f;
            case 2 -> Config.accentHue = v;
            case 3 -> Config.see = v * 0.8f;
            case 4 -> Config.radius = Math.round(v * 16);
            case 5 -> Config.speed = v;
            default -> { }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x() - left(), my = click.y() - top();
        if (mx >= 8 && mx < 70 && my >= 32 && my < 48) look = false;
        if (mx >= 8 && mx < 70 && my >= 52 && my < 68) look = true;
        int row = (int) Math.floor((my - 10) / 26);
        if (mx >= 175 && mx <= 272 && row >= 0) {
            if (look && row < LOOK.length) {
                drag = row;
                slide(click.x());
            } else if (!look && row < HUD.length) {
                if (row == 0) Config.fps = !Config.fps;
                if (row == 1) Config.coords = !Config.coords;
                if (row == 2) Config.keys = !Config.keys;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (drag >= 0) slide(click.x());
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        drag = -1;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
