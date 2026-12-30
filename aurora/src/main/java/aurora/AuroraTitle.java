package aurora;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

class AuroraTitle extends Screen {
    AuroraTitle() {
        super(Text.literal("Aurora"));
    }

    @Override
    protected void init() {
        add("Singleplayer", 0, () -> client.setScreen(new SelectWorldScreen(this)));
        add("Multiplayer", 1, () -> client.setScreen(new MultiplayerScreen(this)));
        add("Options", 2, () -> client.setScreen(new OptionsScreen(this, client.options)));
        add("Quit", 3, () -> client.scheduleStop());
    }

    private void add(String name, int i, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(width / 2 - 90, height / 2 - 16 + i * 24, 180, 20).build());
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height * 2 / 3, 0xFF1B1640, 0xFFB86A9E);
        ctx.fillGradient(0, height * 2 / 3, width, height, 0xFF6673B5, 0xFF1F2B52);
        long time = System.currentTimeMillis();
        for (int i = 0; i < 90; i++) {
            int sx = (i * 137) % Math.max(1, width), sy = (i * 71) % Math.max(1, height / 2);
            int a = 120 + (int) (100 * Math.sin(time / 500.0 + i));
            ctx.fill(sx, sy, sx + 1, sy + 1, (a << 24) | 0xFFFFFF);
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f - 62);
        ctx.getMatrices().scale(4f, 4f);
        ctx.drawCenteredTextWithShadow(textRenderer, "AURORA", 0, 0, Config.accent());
        ctx.getMatrices().popMatrix();
        super.render(ctx, mx, my, delta);
        ctx.drawTextWithShadow(textRenderer, "Aurora 1.0  |  Right Shift in game for the menu", 6, height - 14, 0xFFFFFFFF);
    }
}
