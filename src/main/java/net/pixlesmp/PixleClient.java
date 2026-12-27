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

        ClientTickEvents.END_CLIENT_TICK.register(Visuals::tick);
        HudElementRegistry.addFirst(Identifier.of("pixlesmp", "filter"),
                (context, tickCounter) -> Visuals.filter(context));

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
