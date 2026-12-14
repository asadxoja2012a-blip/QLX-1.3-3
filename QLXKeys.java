package dev.qlx;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Quick toggles. Both keys are unbound by default: set them in Options > Controls > QLX. */
public final class QLXKeys {
    private static KeyBinding night, aura;

    private QLXKeys() {}

    public static void register() {
        night = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.qlx.night", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "category.qlx"));
        aura = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.qlx.aura", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "category.qlx"));
    }

    public static void tick(MinecraftClient mc) {
        while (night.wasPressed()) {
            Config.nightVision = !Config.nightVision;
            Config.save();
            msg(mc, "Night vision", Config.nightVision);
        }
        while (aura.wasPressed()) {
            Config.aura = Config.aura == 0 ? 4 : 0;
            Config.save();
            msg(mc, "Aura", Config.aura != 0);
        }
    }

    private static void msg(MinecraftClient mc, String name, boolean on) {
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("QLX  " + Lang.t(name) + ": " + Lang.t(on ? "On" : "Off")), true);
        }
    }
}
