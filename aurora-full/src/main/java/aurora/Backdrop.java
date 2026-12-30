package aurora;

import net.minecraft.client.gui.DrawContext;

final class Backdrop {
    static void draw(DrawContext ctx, int w, int h) {
        long now = System.currentTimeMillis();
        ctx.fillGradient(0, 0, w, h * 3 / 5, 0xFF0E0B26, 0xFF4B2F73);
        ctx.fillGradient(0, h * 3 / 5, w, h, 0xFF4B2F73, 0xFFD58AAE);
        for (int i = 0; i < 130; i++) {
            int x = (int) Math.floorMod(i * 137L + now / (90 + i % 4 * 40), (long) Math.max(1, w));
            int y = (i * 71 + i * i * 13) % Math.max(1, h * 2 / 3);
            int a = 130 + (int) (110 * Math.sin(now / 600.0 + i));
            ctx.fill(x, y, x + 1, y + 1, (a << 24) | 0xFFFFFF);
        }
        hills(ctx, w, h, h - h / 5, 14, 0.021, 0xFF35285C);
        hills(ctx, w, h, h - h / 9, 10, 0.037, 0xFF1A1436);
    }

    private static void hills(DrawContext ctx, int w, int h, int base, int size, double f, int color) {
        for (int x = 0; x < w; x += 4) {
            int y = base + (int) (size * (Math.sin(x * f) + 0.5 * Math.sin(x * f * 2.7)));
            ctx.fill(x, y / 4 * 4, x + 4, h, color);
        }
    }
}
