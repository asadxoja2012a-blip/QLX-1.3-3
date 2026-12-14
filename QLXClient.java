package dev.qlx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class QLXClient implements ClientModInitializer {
    public static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        Config.load();
        QLXZoom.register();
        QLXKeys.register();

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.qlx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.qlx"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new QLXScreen());
                }
            }
            QLXParticles.tick(client);
            QLXParticles.trail(client);
            QLXParticles.aura(client);
            QLXParticles.items(client);
            QLXTarget.tick(client);
            QLXFx.tick(client);
            QLXSkin.tick(client);
            QLXNight.tick(client);
            QLXKeys.tick(client);
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new HatFeatureRenderer(playerRenderer));
                helper.register(new GlowEyesFeatureRenderer(playerRenderer));
                helper.register(new WingsFeatureRenderer(playerRenderer));
            }
        });

        // hit / crit / kill effects + target ring
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) {
                QLXTarget.set(entity);
                QLXFx.onAttack(player, entity);
            }
            return ActionResult.PASS;
        });

        QLXOutline.register();
        QLXWorld.register();
        QLXAura.register();
        QLXFrame.register();
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> QLXHud.render(drawContext));
    }
}
