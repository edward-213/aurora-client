package aurora;

import aurora.mixin.OverlayAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;

final class Effects {
    private static boolean gaveVision;
    private static int lastHit = 0xB2FF0000;

    static void toggled(Module m) {
        if (m == Module.SUNSET && m.on) Module.NIGHT.on = false;
        if (m == Module.NIGHT && m.on) Module.SUNSET.on = false;
        if (m == Module.SHADERS) shaders(m.on);
    }

    static void tick(MinecraftClient mc) {
        hitColour(mc);
        if (mc.player == null || mc.world == null) {
            gaveVision = false;
            return;
        }
        // only changes what this computer draws; the server's time and effects are untouched
        if (Module.SUNSET.on || Module.NIGHT.on) {
            mc.world.setTime(mc.world.getTime(), Module.SUNSET.on ? 12800L : 18000L, false);
        }
        if (Module.FULLBRIGHT.on) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
                gaveVision = true;
            }
        } else if (gaveVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }
    }

    private static void hitColour(MinecraftClient mc) {
        int wanted = Module.HITCOLOUR.on ? (0xB2000000 | (Config.accent() & 0xFFFFFF)) : 0xB2FF0000;
        if (wanted == lastHit || mc.gameRenderer == null) return;
        NativeImageBackedTexture texture = ((OverlayAccessor) mc.gameRenderer.getOverlayTexture()).aurora$texture();
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) texture.getImage().setColorArgb(x, y, wanted);
        }
        texture.upload();
        lastHit = wanted;
    }

    // Iris is optional, so it is looked up while the game runs instead of being required to build
    private static void shaders(boolean on) {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            Object config = api.getMethod("getConfig").invoke(iris);
            Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig")
                    .getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, on);
        } catch (ReflectiveOperationException e) {
            Module.SHADERS.on = false;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) mc.player.sendMessage(Text.literal("Install Iris to use shaders"), true);
        }
    }
}
