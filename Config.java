package dev.qlx;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static int theme = 1;
    public static boolean hat = true;
    public static int hatAnim = 0;          // Static / Float / Spin / Orbit  (Static = sits still like a real hat)
    public static boolean hatOthers = false;
    public static int wings = 1;            // Off / Me / All
    public static int eyes = 1;             // Off / Me / All
    public static int particles = 1;
    public static int shape = 3;
    public static boolean trail = true;
    public static boolean outline = true;
    public static boolean hitbox = true;
    public static boolean sky = false;
    public static boolean lowFire = true;
    public static int ground = 1;           // Vanilla / Lying / Levitate
    public static int hand = 1;
    public static int eat = 1;
    public static boolean skin = true;
    public static boolean crosshair = true;
    public static boolean hotbar = true;
    public static boolean watermark = true;
    public static boolean target = true;
    public static boolean targetCard = true;
    public static boolean sounds = true;
    public static boolean killFx = true;
    public static boolean crit = true;
    public static int lang = 1;             // 0 English / 1 Русский
    public static int aura = 4;             // Off / Circle / Helix / Halo / Full
    public static boolean nightVision = false;
    public static int hotbarDx = 0, hotbarDy = 0;   // draggable HUD offsets
    public static int cardDx = 0, cardDy = 0;
    public static int wmDx = 0, wmDy = 0;
    public static boolean infoHud = true, armorHud = true, zoom = true;
    public static int infoDx = 0, infoDy = 0, armorDx = 0, armorDy = 0;
    public static int preset = 1;

    public static final String[] HAT_VALUES = {"Off", "Static", "Float", "Spin", "Orbit"};
    public static final String[] ME_ALL = {"Off", "Me", "All"};
    public static final String[] PARTICLES = {"Off", "Aura", "Orbit", "Trail"};
    public static final String[] SHAPES = {"Star", "Diamond", "Glow", "Mix"};
    public static final String[] HANDS = {"Vanilla", "Slash", "Smooth", "Spin"};
    public static final String[] EATS = {"Vanilla", "Chomp", "Float", "Wobble"};
    public static final String[] GROUND = {"Vanilla", "Lying", "Levitate"};
    public static final String[] AURAS = {"Off", "Circle", "Helix", "Halo", "Full"};
    public static final String[] PRESETS = {"Minimal", "Balanced", "Ultra"};
    public static final String[] LANGS = {"English", "Русский"};

    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("qlx.properties");
    }

    private static int geti(Properties p, String k, int def, int mod) {
        try {
            return Math.floorMod(Integer.parseInt(p.getProperty(k, "" + def)), mod);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int rawi(Properties p, String k, int def) {
        try {
            return Integer.parseInt(p.getProperty(k, "" + def));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static boolean getb(Properties p, String k, boolean def) {
        return Boolean.parseBoolean(p.getProperty(k, "" + def));
    }

    /** One click = a whole look. Does not touch HUD, language or night vision. */
    public static void applyPreset(int p) {
        preset = p;
        boolean min = p == 0, ult = p == 2;
        hat = true;
        hatAnim = 0;
        hatOthers = ult;
        wings = min ? 0 : (ult ? 2 : 1);
        eyes = min ? 0 : (ult ? 2 : 1);
        aura = min ? 0 : (ult ? 4 : 1);
        particles = min ? 0 : (ult ? 2 : 1);
        shape = 3;
        trail = !min;
        outline = true;
        hitbox = !min;
        sky = ult;
        lowFire = true;
        ground = min ? 0 : (ult ? 2 : 1);
        hand = 1;
        eat = min ? 0 : 1;
        skin = true;
        killFx = !min;
        crit = !min;
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (InputStream in = Files.newInputStream(f)) {
            Properties p = new Properties();
            p.load(in);
            theme = geti(p, "theme", theme, Theme.values().length);
            hat = getb(p, "hat", hat);
            hatAnim = geti(p, "hatAnim", hatAnim, 4);
            hatOthers = getb(p, "hatOthers", hatOthers);
            wings = geti(p, "wings", wings, 3);
            eyes = geti(p, "eyes", eyes, 3);
            particles = geti(p, "particles", particles, PARTICLES.length);
            shape = geti(p, "shape", shape, SHAPES.length);
            trail = getb(p, "trail", trail);
            outline = getb(p, "outline", outline);
            hitbox = getb(p, "hitbox", hitbox);
            sky = getb(p, "sky", sky);
            lowFire = getb(p, "lowFire", lowFire);
            ground = geti(p, "ground", ground, GROUND.length);
            hand = geti(p, "hand", hand, HANDS.length);
            eat = geti(p, "eat", eat, EATS.length);
            skin = getb(p, "skin", skin);
            crosshair = getb(p, "crosshair", crosshair);
            hotbar = getb(p, "hotbar", hotbar);
            watermark = getb(p, "watermark", watermark);
            target = getb(p, "target", target);
            targetCard = getb(p, "targetCard", targetCard);
            sounds = getb(p, "sounds", sounds);
            killFx = getb(p, "killFx", killFx);
            crit = getb(p, "crit", crit);
            lang = geti(p, "lang", lang, 2);
            aura = geti(p, "aura", aura, 5);
            nightVision = getb(p, "nightVision", nightVision);
            hotbarDx = rawi(p, "hotbarDx", 0);
            hotbarDy = rawi(p, "hotbarDy", 0);
            cardDx = rawi(p, "cardDx", 0);
            cardDy = rawi(p, "cardDy", 0);
            wmDx = rawi(p, "wmDx", 0);
            wmDy = rawi(p, "wmDy", 0);
            infoHud = getb(p, "infoHud", infoHud);
            armorHud = getb(p, "armorHud", armorHud);
            zoom = getb(p, "zoom", zoom);
            infoDx = rawi(p, "infoDx", 0);
            infoDy = rawi(p, "infoDy", 0);
            armorDx = rawi(p, "armorDx", 0);
            armorDy = rawi(p, "armorDy", 0);
            preset = geti(p, "preset", preset, 3);
        } catch (Exception ignored) {
            // broken config -> keep defaults
        }
    }

    public static void save() {
        try (OutputStream out = Files.newOutputStream(file())) {
            Properties p = new Properties();
            p.setProperty("theme", "" + theme);
            p.setProperty("hat", "" + hat);
            p.setProperty("hatAnim", "" + hatAnim);
            p.setProperty("hatOthers", "" + hatOthers);
            p.setProperty("wings", "" + wings);
            p.setProperty("eyes", "" + eyes);
            p.setProperty("particles", "" + particles);
            p.setProperty("shape", "" + shape);
            p.setProperty("trail", "" + trail);
            p.setProperty("outline", "" + outline);
            p.setProperty("hitbox", "" + hitbox);
            p.setProperty("sky", "" + sky);
            p.setProperty("lowFire", "" + lowFire);
            p.setProperty("ground", "" + ground);
            p.setProperty("hand", "" + hand);
            p.setProperty("eat", "" + eat);
            p.setProperty("skin", "" + skin);
            p.setProperty("crosshair", "" + crosshair);
            p.setProperty("hotbar", "" + hotbar);
            p.setProperty("watermark", "" + watermark);
            p.setProperty("target", "" + target);
            p.setProperty("targetCard", "" + targetCard);
            p.setProperty("sounds", "" + sounds);
            p.setProperty("killFx", "" + killFx);
            p.setProperty("crit", "" + crit);
            p.setProperty("lang", "" + lang);
            p.setProperty("aura", "" + aura);
            p.setProperty("nightVision", "" + nightVision);
            p.setProperty("hotbarDx", "" + hotbarDx);
            p.setProperty("hotbarDy", "" + hotbarDy);
            p.setProperty("cardDx", "" + cardDx);
            p.setProperty("cardDy", "" + cardDy);
            p.setProperty("wmDx", "" + wmDx);
            p.setProperty("wmDy", "" + wmDy);
            p.setProperty("infoHud", "" + infoHud);
            p.setProperty("armorHud", "" + armorHud);
            p.setProperty("zoom", "" + zoom);
            p.setProperty("infoDx", "" + infoDx);
            p.setProperty("infoDy", "" + infoDy);
            p.setProperty("armorDx", "" + armorDx);
            p.setProperty("armorDy", "" + armorDy);
            p.setProperty("preset", "" + preset);
            p.store(out, "QLX settings");
        } catch (Exception ignored) {
            // can't save -> not fatal
        }
    }
}
