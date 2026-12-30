package aurora;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class Aurora implements ClientModInitializer {
    private static KeyBinding zoom;

    public static boolean lowFire() {
        return Module.LOWFIRE.on;
    }

    public static int outlineColour(int vanilla) {
        return Module.OUTLINE.on ? Config.accent() : vanilla;
    }

    public static boolean zooming() {
        return Module.ZOOM.on && zoom != null && zoom.isPressed();
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("Open Aurora menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.create(Identifier.of("aurora", "main"))));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("Zoom", GLFW.GLFW_KEY_C,
                KeyBinding.Category.MISC));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (ctx, tick) -> {
            if (!Module.CROSSHAIR.on) {
                vanilla.render(ctx, tick);
                return;
            }
            int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
            ctx.fill(x - 5, y, x - 2, y + 1, Config.accent());
            ctx.fill(x + 3, y, x + 6, y + 1, Config.accent());
            ctx.fill(x, y - 5, x + 1, y - 2, Config.accent());
            ctx.fill(x, y + 3, x + 1, y + 6, Config.accent());
            ctx.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
        });
        FabricLoader.getInstance().getModContainer("aurora").ifPresent(mod ->
                ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of("aurora", "aurora_items"), mod,
                        Text.literal("Aurora totem and pearl"), ResourcePackActivationType.DEFAULT_ENABLED));
        FabricLoader.getInstance().getModContainer("aurora").ifPresent(mod ->
                ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of("aurora", "aurora_sky"), mod,
                        Text.literal("Aurora planet sky"), ResourcePackActivationType.DEFAULT_ENABLED));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen) client.setScreen(new AuroraTitle());
            if (Module.SPRINT.on && client.player != null) client.options.sprintKey.setPressed(true);
            Effects.tick(client);
            while (open.wasPressed()) if (client.currentScreen == null) client.setScreen(new MenuScreen());
        });
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof MultiplayerScreen) {
                ScreenEvents.afterBackground(screen).register((s, ctx, mx, my, d) -> Backdrop.draw(ctx, s.width, s.height));
            }
        });
        HudElementRegistry.addLast(Identifier.of("aurora", "hud"), (ctx, tick) -> Hud.render(ctx));
    }
}
