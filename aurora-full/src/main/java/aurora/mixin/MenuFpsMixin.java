package aurora.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InactivityFpsLimiter.class)
public class MenuFpsMixin {
    // Menus are normally held at 60 FPS. Use the player's own Max Framerate setting instead.
    @Inject(method = "update", at = @At("RETURN"), cancellable = true)
    private void aurora$smoothMenus(CallbackInfoReturnable<Integer> info) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null && info.getReturnValueI() == 60) {
            info.setReturnValue(mc.options.getMaxFps().getValue());
        }
    }
}
