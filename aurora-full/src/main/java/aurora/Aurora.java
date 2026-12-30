package aurora;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Aurora implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("Open Aurora menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.create(Identifier.of("aurora", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen) client.setScreen(new AuroraTitle());
            while (open.wasPressed()) if (client.currentScreen == null) client.setScreen(new MenuScreen());
        });
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof MultiplayerScreen) {
                ScreenEvents.afterBackground(screen).register((s, ctx, mx, my, d) -> Backdrop.draw(ctx, s.width, s.height));
            }
        });
        HudElementRegistry.addLast(Identifier.of("aurora", "hud"), (ctx, tick) -> hud(ctx));
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int y = 6;
        if (Config.fps) y = box(ctx, mc, mc.getCurrentFps() + " FPS", y);
        if (Config.coords) y = box(ctx, mc, String.format("XYZ %.0f  %.0f  %.0f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), y);
        if (Config.keys) {
            key(ctx, mc, "W", 28, y, mc.options.forwardKey.isPressed());
            key(ctx, mc, "A", 6, y + 22, mc.options.leftKey.isPressed());
            key(ctx, mc, "S", 28, y + 22, mc.options.backKey.isPressed());
            key(ctx, mc, "D", 50, y + 22, mc.options.rightKey.isPressed());
        }
    }

    private static int box(DrawContext ctx, MinecraftClient mc, String text, int y) {
        Draw.round(ctx, 6, y, mc.textRenderer.getWidth(text) + 12, 17, Config.radius, Config.panel());
        ctx.drawText(mc.textRenderer, text, 12, y + 5, 0xFFFFFFFF, true);
        return y + 21;
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String k, int x, int y, boolean down) {
        Draw.round(ctx, x, y, 20, 20, Config.radius, down ? Config.accent() : Config.panel());
        ctx.drawText(mc.textRenderer, k, x + 7, y + 6, 0xFFFFFFFF, true);
    }
}
