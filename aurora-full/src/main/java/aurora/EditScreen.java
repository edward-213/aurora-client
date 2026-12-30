package aurora;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

class EditScreen extends Screen {
    private Module held;
    private double offX, offY;

    EditScreen() { super(Text.literal("Move HUD")); }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag to move. Esc to finish.", width / 2, height / 3, 0xFFFFFFFF);
        for (Module m : Module.values()) {
            if (!m.hud || !m.on || client.player == null) continue;
            Draw.round(ctx, m.x - 2, m.y - 2, m.w + 4, m.h + 4, Config.radius, 0x60FFFFFF);
            Hud.draw(ctx, client, m);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Module m : Module.values()) {
            if (m.hud && m.on && click.x() >= m.x && click.x() < m.x + m.w && click.y() >= m.y && click.y() < m.y + m.h) {
                held = m;
                offX = click.x() - m.x;
                offY = click.y() - m.y;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (held != null) {
            held.x = (int) Math.max(0, Math.min(width - held.w, click.x() - offX));
            held.y = (int) Math.max(0, Math.min(height - held.h, click.y() - offY));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        held = null;
        return true;
    }

    @Override
    public void removed() { Config.save(); }
}
