package dev.qlx;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Hold the key to zoom in (smooth). */
public final class QLXZoom {
    private static KeyBinding key;
    private static float t;
    private static long last = System.nanoTime();

    private QLXZoom() {}

    public static void register() {
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.qlx.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.qlx"));
    }

    public static double apply(double fov) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1.0e9f, 0.1f);
        last = now;
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean on = Config.zoom && key != null && key.isPressed() && mc.currentScreen == null;
        t += ((on ? 1f : 0f) - t) * (1f - (float) Math.exp(-dt * 12f));
        if (t < 0.002f) return fov;
        return fov / (1.0 + 2.8 * t);
    }
}
