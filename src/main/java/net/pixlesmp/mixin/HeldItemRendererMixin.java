package net.pixlesmp.mixin;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.pixlesmp.Config;
import net.pixlesmp.PixleClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    private static final String RENDER_ITEM = "renderItem(Lnet/minecraft/entity/LivingEntity;"
            + "Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;"
            + "Lnet/minecraft/client/util/math/MatrixStack;"
            + "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V";

    @Inject(method = RENDER_ITEM, at = @At("HEAD"), require = 0)
    private void pixlesmp$push(LivingEntity entity, ItemStack stack, ItemDisplayContext mode,
                               MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        if (mode.isFirstPerson() && stack.isOf(Items.TOTEM_OF_UNDYING)) {
            Config c = PixleClient.config;
            float s = c.totemSize / 100f;
            matrices.translate(0f, c.totemHeight / 20f, 0f);
            matrices.scale(s, s, s);
        }
    }

    @Inject(method = RENDER_ITEM, at = @At("RETURN"), require = 0)
    private void pixlesmp$pop(LivingEntity entity, ItemStack stack, ItemDisplayContext mode,
                              MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
