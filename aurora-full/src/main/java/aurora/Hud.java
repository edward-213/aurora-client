package aurora;

import java.time.LocalTime;
import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        // counted once per frame, so CPS is approximate at very low frame rates
        long now = System.currentTimeMillis();
        boolean down = mc.currentScreen == null
                && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS;
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
        for (Module m : Module.values()) if (m.hud && m.on) draw(ctx, mc, m);
    }

    static void draw(DrawContext ctx, MinecraftClient mc, Module m) {
        switch (m) {
            case FPS -> text(ctx, mc, m, mc.getCurrentFps() + " FPS");
            case COORDS -> text(ctx, mc, m, String.format("XYZ %.0f  %.0f  %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            case CPS -> text(ctx, mc, m, CLICKS.size() + " CPS");
            case PING -> {
                PlayerListEntry e = mc.getNetworkHandler() == null ? null
                        : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                text(ctx, mc, m, (e == null ? 0 : e.getLatency()) + " ms");
            }
            case CLOCK -> text(ctx, mc, m, String.format("%02d:%02d",
                    LocalTime.now().getHour(), LocalTime.now().getMinute()));
            case KEYS -> {
                m.w = 64; m.h = 42;
                key(ctx, mc, "W", m.x + 22, m.y, mc.options.forwardKey.isPressed());
                key(ctx, mc, "A", m.x, m.y + 22, mc.options.leftKey.isPressed());
                key(ctx, mc, "S", m.x + 22, m.y + 22, mc.options.backKey.isPressed());
                key(ctx, mc, "D", m.x + 44, m.y + 22, mc.options.rightKey.isPressed());
            }
            case ARMOUR -> {
                m.w = 84; m.h = 27;
                Draw.round(ctx, m.x, m.y, m.w, m.h, Config.radius, Config.panel());
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int i = 0; i < 4; i++) {
                    ItemStack s = mc.player.getEquippedStack(slots[i]);
                    if (s.isEmpty()) continue;
                    ctx.drawItem(s, m.x + 3 + i * 20, m.y + 2);
                    if (s.isDamageable()) {
                        int left = 100 * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage();
                        ctx.drawCenteredTextWithShadow(mc.textRenderer, left + "", m.x + 11 + i * 20, m.y + 18, 0xFFFFFFFF);
                    }
                }
            }
            case POTIONS -> {
                int y = m.y;
                m.w = 120; m.h = 17;
                for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                    if (Module.FULLBRIGHT.on && e.getDuration() < 0) continue;
                    int sec = e.getDuration() / 20;
                    String time = e.getDuration() < 0 ? "--" : String.format("%d:%02d", sec / 60, sec % 60);
                    String line = e.getEffectType().value().getName().getString() + "  " + time;
                    Draw.round(ctx, m.x, y, mc.textRenderer.getWidth(line) + 12, 17, Config.radius, Config.panel());
                    ctx.drawTextWithShadow(mc.textRenderer, line, m.x + 6, y + 5, 0xFFFFFFFF);
                    y += 19;
                }
            }
            default -> { }
        }
    }

    private static void text(DrawContext ctx, MinecraftClient mc, Module m, String s) {
        m.w = mc.textRenderer.getWidth(s) + 12;
        Draw.round(ctx, m.x, m.y, m.w, m.h, Config.radius, Config.panel());
        ctx.drawTextWithShadow(mc.textRenderer, s, m.x + 6, m.y + 5, 0xFFFFFFFF);
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String k, int x, int y, boolean down) {
        Draw.round(ctx, x, y, 20, 20, Config.radius, down ? Config.accent() : Config.panel());
        ctx.drawTextWithShadow(mc.textRenderer, k, x + 7, y + 6, 0xFFFFFFFF);
    }
}
