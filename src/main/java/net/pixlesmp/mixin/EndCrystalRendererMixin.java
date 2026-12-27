package net.pixlesmp.mixin;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.pixlesmp.PixleClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntityRenderer.class)
public class EndCrystalRendererMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;"
            + "Lnet/minecraft/client/util/math/MatrixStack;"
            + "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;"
            + "Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/decoration/EndCrystalEntity;"
            + "Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V",
            at = @At("TAIL"), require = 0)
    private void pixlesmp$spin(EndCrystalEntity entity, EndCrystalEntityRenderState state, float tick, CallbackInfo ci) {
        state.age *= PixleClient.config.crystalSpin / 100f;
    }

    @Inject(method = RENDER, at = @At("HEAD"), require = 0)
    private void pixlesmp$push(EndCrystalEntityRenderState state, MatrixStack matrices,
                               OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        float s = PixleClient.config.crystalSize / 100f;
        matrices.push();
        matrices.scale(s, s, s);
    }

    @Inject(method = RENDER, at = @At("RETURN"), require = 0)
    private void pixlesmp$pop(EndCrystalEntityRenderState state, MatrixStack matrices,
                              OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        matrices.pop();
    }
}
