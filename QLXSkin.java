package dev.qlx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Re-tints the vanilla GUI textures (inventory, chests, crafting, creative...) with a theme gradient.
 * The layout stays 100% vanilla, only grey pixels are recoloured, coloured icons stay untouched.
 */
public final class QLXSkin {
    private static final String[] FILES = {
            "inventory", "generic_54", "crafting_table", "furnace", "blast_furnace", "smoker",
            "dispenser", "hopper", "shulker_box", "anvil", "loom", "stonecutter", "smithing",
            "grindstone", "cartography_table",
            "creative_inventory/tab_items", "creative_inventory/tab_item_search", "creative_inventory/tab_inventory"
    };

    private static final List<Identifier> applied = new ArrayList<>();
    private static int lastKey = Integer.MIN_VALUE;
    private static List<String> lastPacks = new ArrayList<>();

    private QLXSkin() {}

    public static void tick(MinecraftClient mc) {
        if (mc.getOverlay() != null) return; // resources still loading
        List<String> packs = new ArrayList<>(mc.getResourcePackManager().getEnabledIds());
        int key = Config.skin ? Config.theme : -1;
        if (key == lastKey && packs.equals(lastPacks)) return;
        lastKey = key;
        lastPacks = packs;
        clear(mc);
        if (Config.skin) apply(mc);
    }

    private static void clear(MinecraftClient mc) {
        for (Identifier id : applied) {
            mc.getTextureManager().destroyTexture(id);
        }
        applied.clear();
    }

    private static void apply(MinecraftClient mc) {
        Theme th = Theme.byIndex(Config.theme);
        for (String f : FILES) {
            Identifier id = Identifier.of("minecraft", "textures/gui/container/" + f + ".png");
            Optional<Resource> res = mc.getResourceManager().getResource(id);
            if (res.isEmpty()) continue;
            try (InputStream in = res.get().getInputStream()) {
                NativeImage img = NativeImage.read(in);
                recolor(img, th);
                NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
                tex.setFilter(false, false);
                mc.getTextureManager().registerTexture(id, tex);
                applied.add(id);
            } catch (Exception ignored) {
                // skip this texture
            }
        }
    }

    private static void recolor(NativeImage img, Theme th) {
        int w = img.getWidth(), h = img.getHeight();
        int pa = Palette.lighten(th.a, 0.55f);
        int pb = Palette.lighten(th.b, 0.55f);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = img.getColor(x, y);          // ABGR
                int a = (c >>> 24) & 255;
                if (a == 0) continue;
                int r = c & 255, g = (c >> 8) & 255, b = (c >> 16) & 255;
                int mx = Math.max(r, Math.max(g, b));
                int mn = Math.min(r, Math.min(g, b));
                if (mx - mn > 36) continue;           // coloured pixel (icons, progress bars) -> keep
                float t = (x / (float) w + y / (float) h) * 0.5f;
                int tint = Palette.lerp(pa, pb, t);
                float fr = 0.2f + 0.8f * ((tint >> 16) & 255) / 255f;
                float fg = 0.2f + 0.8f * ((tint >> 8) & 255) / 255f;
                float fb = 0.2f + 0.8f * (tint & 255) / 255f;
                int nr = Math.min(255, Math.round(r * fr));
                int ng = Math.min(255, Math.round(g * fg));
                int nb = Math.min(255, Math.round(b * fb));
                img.setColor(x, y, (a << 24) | (nb << 16) | (ng << 8) | nr);
            }
        }
    }
}
