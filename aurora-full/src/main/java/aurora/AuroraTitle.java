package aurora;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;

class AuroraTitle extends Screen {
    AuroraTitle() {
        super(Text.literal("Aurora"));
    }

    private static final String[] NAMES = {"Singleplayer", "Multiplayer", "Options", "Quit"};

    private int top(int i) { return height / 2 - 14 + i * 24; }

    private boolean over(double mx, double my, int i) {
        return mx >= width / 2 - 80 && mx < width / 2 + 80 && my >= top(i) && my < top(i) + 20;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        for (int i = 0; i < NAMES.length; i++) {
            if (!over(click.x(), click.y(), i)) continue;
            if (i == 0) client.setScreen(new SelectWorldScreen(this));
            if (i == 1) client.setScreen(new MultiplayerScreen(this));
            if (i == 2) client.setScreen(new OptionsScreen(this, client.options));
            if (i == 3) client.scheduleStop();
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    private final float[] hover = new float[4];
    private final long opened = System.currentTimeMillis();
    private long last = opened;

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        Backdrop.draw(ctx, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        float step = Math.min(1f, (now - last) / 80f);
        last = now;
        float t = Math.min(1f, (now - opened) / 700f);
        int slide = Math.round((1 - t) * (1 - t) * 20);
        Draw.round(ctx, width / 2 - 96, height / 2 - 100 + slide, 192, 200, 14, 0x55100C24);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("aurora", "logo.png"),
                width / 2 - 22, height / 2 - 90 + slide, 0f, 0f, 44, 44, 44, 44);
        ctx.drawCenteredTextWithShadow(textRenderer, "A U R O R A", width / 2, height / 2 - 38 + slide, 0xFFFFFFFF);
        for (int i = 0; i < NAMES.length; i++) {
            hover[i] += ((over(mx, my, i) ? 1f : 0f) - hover[i]) * step;
            int grow = Math.round(hover[i] * 4);
            int y = top(i) + slide;
            Draw.round(ctx, width / 2 - 80 - grow, y, 160 + grow * 2, 20, 8, 0x30FFFFFF);
            int glow = (int) (hover[i] * 190);
            Draw.round(ctx, width / 2 - 80 - grow, y, 160 + grow * 2, 20, 8,
                    (glow << 24) | (Config.accent() & 0xFFFFFF));
            ctx.drawCenteredTextWithShadow(textRenderer, NAMES[i], width / 2, y + 6, 0xFFFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, "Aurora 1.0  |  Right Shift in game for the menu", 6, height - 12, 0xB0FFFFFF);
    }
}
