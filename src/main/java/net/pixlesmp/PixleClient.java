package net.pixlesmp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

public class PixleClient implements ClientModInitializer {
    public static Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pixlesmp.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                client.setScreen(new MenuScreen());
            }
        });

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (context, tickCounter) -> {
            if (config.crosshair && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
                Crosshair.render(context);
            } else {
                vanilla.render(context, tickCounter);
            }
        });

        // Anchor optimizer: hide a charged anchor as soon as you set it off.
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (!config.anchorOptimizer || !world.isClient() || player.isSpectator()
                    || hand != Hand.MAIN_HAND || !state.isOf(Blocks.RESPAWN_ANCHOR)
                    || world.getRegistryKey() == World.NETHER) {
                return ActionResult.PASS;
            }
            int charges = state.get(RespawnAnchorBlock.CHARGES);
            boolean charging = charges < 4 && (player.getMainHandStack().isOf(Items.GLOWSTONE)
                    || player.getOffHandStack().isOf(Items.GLOWSTONE));
            boolean placing = player.shouldCancelInteraction()
                    && (!player.getMainHandStack().isEmpty() || !player.getOffHandStack().isEmpty());
            if (charges > 0 && !charging && !placing) {
                MinecraftClient.getInstance().send(() -> world.setBlockState(pos, Blocks.AIR.getDefaultState()));
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("pixlesmp", "hud"),
                (context, tickCounter) -> Hud.render(context));

        // Crystal optimizer: hide a crystal as soon as you hit it, without waiting for the server.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (config.crystalOptimizer && world.isClient() && !player.isSpectator()
                    && entity instanceof EndCrystalEntity
                    && !player.hasStatusEffect(StatusEffects.WEAKNESS)) {
                // Queued so the attack packet is sent first.
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.send(entity::discard);
            }
            return ActionResult.PASS;
        });
    }
}
