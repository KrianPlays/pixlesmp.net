package net.pixlesmp.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.pixlesmp.PixleClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class FovMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void pixlesmp$fov(CallbackInfoReturnable<Float> cir, @Local(argsOnly = true) boolean changingFov) {
        // changingFov is false for your hand, which should stay as it is
        if (changingFov && PixleClient.config.customFov) {
            int normal = MinecraftClient.getInstance().options.getFov().getValue();
            cir.setReturnValue(Math.min(170f, cir.getReturnValueF() * PixleClient.config.fov / normal));
        }
    }
}
