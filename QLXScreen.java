package dev.qlx;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/** The QLX hub: tabs, sliding rows, floating particles, mouse-wheel control. Fully custom drawn. */
public class QLXScreen extends Screen {
    private static final int PW = 560;
    private static final int PH = 276;
    private static final String[] TABS = {"Player", "World", "HUD", "Combat"};
    private static int lastTab = 0;

    /** click action gets the mouse button, scroll action gets +1 / -1. */
    private record Hit(int x1, int y1, int x2, int y2, IntConsumer click, IntConsumer scroll) {}

    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> anim = new HashMap<>();
    private final List<float[]> amb = new ArrayList<>();
    private long ambLast = System.nanoTime();
    private float open = 0f;
    private float scale = 1f;
    private float tabT = 0f;
    private int tab = lastTab;

    // per-frame drawing state
    private DrawContext c;
    private TextRenderer t;
    private int mx, my, rowI, perCol;

    public QLXScreen() {
        super(Text.literal("QLX"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int top = ((int) (0xC8 * open) << 24) | 0x05060C;
        int bottom = ((int) (0xF0 * open) << 24) | 0x0B0B1A;
        ctx.fillGradient(0, 0, this.width, this.height, top, bottom);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        open += (1f - open) * 0.18f;
        tabT = Math.min(1f, tabT + 0.045f);
        Palette.update();
        renderBackground(ctx, mouseX, mouseY, delta);
        hits.clear();

        float fit = Math.min(1f, Math.min((this.width - 16) / (float) PW, (this.height - 16) / (float) PH));
        scale = fit * (0.93f + 0.07f * open);
        int lx = (int) ((mouseX - this.width / 2f) / scale + PW / 2f);
        int ly = (int) ((mouseY - this.height / 2f) / scale + PH / 2f);

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(this.width / 2f, this.height / 2f, 0f);
        m.scale(scale, scale, 1f);
        m.translate(-PW / 2f, -PH / 2f, 0f);
        c = ctx;
        t = this.textRenderer;
        mx = lx;
        my = ly;
        drawPanel();
        m.pop();
    }

    private void setTab(int n) {
        tab = Math.floorMod(n, TABS.length);
        lastTab = tab;
        tabT = 0f;
    }

    private void drawPanel() {
        int a = Palette.a();
        int b = Palette.b();
        float ph = Palette.phase(1.4);

        // body + glowing gradient border
        c.fill(0, 0, PW, PH, 0xF0101018);
        Ui.hGradient(c, 0, 0, PW, 2, a, b);
        Ui.hGradient(c, 0, PH - 2, PW, PH, b, a);
        c.fillGradient(0, 0, 2, PH, 0xFF000000 | a, 0xFF000000 | b);
        c.fillGradient(PW - 2, 0, PW, PH, 0xFF000000 | b, 0xFF000000 | a);
        ambient();

        // header
        c.fillGradient(2, 2, PW - 2, 46, 0x40000000 | (a & 0xFFFFFF), 0x00000000);
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(16f, 11f, 0f);
        m.scale(3f, 3f, 1f);
        Ui.gradientText(c, t, "QLX", 0, 0, ph, true);
        m.pop();
        c.drawText(t, Lang.t("VISUALS & COSMETICS"), 82, 14, 0xFFE8E8F4, false);
        c.drawText(t, "Fabric 1.21.1  |  " + Lang.t("client-side"), 82, 27, 0xFF7C7C96, false);
        String hint = "RSHIFT / ESC";
        c.drawText(t, hint, PW - 16 - t.getWidth(hint), 20, 0xFF6E6E88, false);
        Ui.hGradient(c, 12, 46, PW - 12, 47, a, b);
        // light sweeping along the header line
        int sw = (int) ((Palette.phase(1.2) / (float) (Math.PI * 2)) * (PW + 120)) - 60;
        Ui.hGradientA(c, Math.max(12, sw), 45, Math.min(PW - 12, sw + 60), 48, Palette.lighten(a, 0.6f), Palette.lighten(b, 0.6f), 0x90);

        // theme grid (3 x 3), wheel = next/previous theme
        c.drawText(t, Lang.t("THEME"), 16, 56, 0xFF8A8AA6, false);
        Theme[] themes = Theme.values();
        for (int i = 0; i < themes.length; i++) {
            themeCard(themes[i], i, 16 + (i % 3) * 66, 70 + (i / 3) * 52, 60, 46);
        }
        c.drawText(t, Lang.t("Active: ") + Theme.byIndex(Config.theme).label, 16, 230, 0xFFB8B8CC, false);
        Ui.hGradient(c, 16, 244, 208, 248, a, b);
        c.drawText(t, Lang.t("Mouse wheel: change values"), 16, 262, 0xFF5C5C74, false);

        // tabs
        for (int i = 0; i < TABS.length; i++) tabButton(i, 226 + i * 80, 52, 76, 16);

        // content
        rowI = 0;
        switch (tab) {
            case 0 -> {
                perCol = 5;
                cycle("Hat", "hat", Config.HAT_VALUES, Config.hat ? 1 + Config.hatAnim : 0, v -> {
                    Config.hat = v > 0;
                    if (v > 0) Config.hatAnim = v - 1;
                });
                toggle("Hat on others", "hatOthers", Config.hatOthers, () -> Config.hatOthers = !Config.hatOthers);
                cycle("Wings", "wings", Config.ME_ALL, Config.wings, v -> Config.wings = v);
                cycle("Glow eyes", "eyes", Config.ME_ALL, Config.eyes, v -> Config.eyes = v);
                cycle("Aura", "aura", Config.AURAS, Config.aura, v -> Config.aura = v);
                cycle("Particles", "particles", Config.PARTICLES, Config.particles, v -> Config.particles = v);
                cycle("Shape", "shape", Config.SHAPES, Config.shape, v -> Config.shape = v);
                cycle("Hand swing", "hand", Config.HANDS, Config.hand, v -> Config.hand = v);
                cycle("Eating", "eat", Config.EATS, Config.eat, v -> Config.eat = v);
            }
            case 1 -> {
                perCol = 5;
                toggle("Block outline", "outline", Config.outline, () -> Config.outline = !Config.outline);
                toggle("Color hitbox", "hitbox", Config.hitbox, () -> Config.hitbox = !Config.hitbox);
                toggle("Themed sky", "sky", Config.sky, () -> Config.sky = !Config.sky);
                toggle("Night vision", "night", Config.nightVision, () -> Config.nightVision = !Config.nightVision);
                toggle("Low fire", "lowFire", Config.lowFire, () -> Config.lowFire = !Config.lowFire);
                toggle("Proj. trail", "trail", Config.trail, () -> Config.trail = !Config.trail);
                cycle("Ground items", "ground", Config.GROUND, Config.ground, v -> Config.ground = v);
                toggle("Inventory skin", "skin", Config.skin, () -> Config.skin = !Config.skin);
                toggle("Zoom", "zoom", Config.zoom, () -> Config.zoom = !Config.zoom);
            }
            case 2 -> {
                perCol = 4;
                toggle("Crosshair", "crosshair", Config.crosshair, () -> Config.crosshair = !Config.crosshair);
                toggle("Hotbar", "hotbar", Config.hotbar, () -> Config.hotbar = !Config.hotbar);
                toggle("Watermark", "watermark", Config.watermark, () -> Config.watermark = !Config.watermark);
                cycle("Language", "lang", Config.LANGS, Config.lang, v -> Config.lang = v);
                toggle("Info panel", "infoHud", Config.infoHud, () -> Config.infoHud = !Config.infoHud);
                toggle("Armor HUD", "armorHud", Config.armorHud, () -> Config.armorHud = !Config.armorHud);
                cycle("Preset", "preset", Config.PRESETS, Config.preset, v -> Config.applyPreset(v));
                button("Move HUD", () -> this.client.setScreen(new QLXHudEditor(this)));
            }
            default -> {
                perCol = 3;
                toggle("Target ring", "target", Config.target, () -> Config.target = !Config.target);
                toggle("Target card", "targetCard", Config.targetCard, () -> Config.targetCard = !Config.targetCard);
                toggle("Hit sounds", "sounds", Config.sounds, () -> Config.sounds = !Config.sounds);
                toggle("Kill effect", "killFx", Config.killFx, () -> Config.killFx = !Config.killFx);
                toggle("Crit particles", "crit", Config.crit, () -> Config.crit = !Config.crit);
            }
        }
        c.drawText(t, Lang.t("Left click: next   |   Right click: previous"), 226, 262, 0xFF5C5C74, false);
    }

    // ---------- floating particles in the background ----------
    private void ambient() {
        long now = System.nanoTime();
        float dt = Math.min((now - ambLast) / 1.0e9f, 0.1f);
        ambLast = now;
        while (amb.size() < 46) {
            amb.add(new float[]{(float) Math.random() * PW, (float) Math.random() * PH,
                    -(8f + (float) Math.random() * 22f), 1f + (float) Math.random() * 2f,
                    (float) Math.random(), (float) Math.random() * 6f});
        }
        float ph = Palette.phase(1.0);
        for (float[] p : amb) {
            p[1] += p[2] * dt;
            p[0] += MathHelper.sin(ph + p[5]) * 6f * dt;
            if (p[1] < -6f) {
                p[1] = PH + 4f;
                p[0] = (float) Math.random() * PW;
            }
            float fade = Math.min(1f, Math.min(p[1] / 30f, (PH - p[1]) / 30f));
            if (fade <= 0f) continue;
            int al = (int) (150 * fade);
            int col = Palette.mix(p[4]);
            int x = (int) p[0], y = (int) p[1], s = (int) p[3];
            c.fill(x - 1, y - 1, x + s + 1, y + s + 1, ((al / 4) << 24) | col);
            c.fill(x, y, x + s, y + s, (al << 24) | Palette.lighten(col, 0.3f));
        }
    }

    // ---------- widgets ----------
    private int rx() {
        return rowI < perCol ? 226 : 394;
    }

    private int ry() {
        return 76 + (rowI < perCol ? rowI : rowI - perCol) * 23;
    }

    private int rw() {
        return rowI < perCol ? 160 : 150;
    }

    /** Rows slide in from the right when a tab opens, one after another. */
    private float slide(int idx) {
        float p = Math.max(0f, Math.min(1f, tabT * 1.8f - idx * 0.1f));
        float e = 1f - (1f - p) * (1f - p) * (1f - p);
        return (1f - e) * 28f;
    }

    private void tabButton(int i, int x, int y, int w, int h) {
        boolean sel = tab == i;
        boolean over = inside(mx, my, x, y, w, h);
        float s = approach("tab" + i, sel ? 1f : 0f, 0.22f);
        float hv = approach("tabh" + i, over ? 1f : 0f, 0.25f);
        Ui.round(c, x, y, x + w, y + h, 0xFF000000 | Palette.lerp(0x16161F, 0x25253A, hv));
        if (s > 0.02f) {
            Ui.hGradientA(c, x + 1, y + 1, x + w - 1, y + h - 1, Palette.a(), Palette.b(), (int) (0xC0 * s));
        }
        String label = Lang.t(TABS[i]);
        c.drawText(t, label, x + w / 2 - t.getWidth(label) / 2, y + 4, sel ? 0xFFFFFFFF : 0xFFB8B8CC, false);
        hits.add(new Hit(x, y, x + w, y + h, btn -> setTab(i), d -> setTab(tab + d)));
    }

    private void themeCard(Theme th, int idx, int x, int y, int w, int h) {
        boolean over = inside(mx, my, x, y, w, h);
        boolean sel = Config.theme == idx;
        float hv = approach("h" + idx, over ? 1f : 0f, 0.25f);
        float sv = approach("s" + idx, sel ? 1f : 0f, 0.2f);

        int accent = Palette.mix(0.5f + 0.5f * MathHelper.sin(Palette.phase(2.0)));
        int border = Palette.lerp(0x2A2A3C, accent, Math.max(sv, hv * 0.6f));
        Ui.round(c, x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000 | border);
        Ui.round(c, x, y, x + w, y + h, 0xFF0C0C12);
        Ui.hGradient(c, x + 1, y + 1, x + w - 1, y + h - 14, th.a, th.b);
        c.fillGradient(x + 1, y + 1, x + w - 1, y + h - 14, 0x00000000, 0x55000000);
        String label = String.format("%02d %s", idx + 1, th.label);
        c.drawText(t, label, x + 5, y + h - 11, sel ? 0xFFFFFFFF : 0xFFB8B8CC, false);

        hits.add(new Hit(x, y, x + w, y + h,
                btn -> {
                    Config.theme = idx;
                    Config.save();
                },
                d -> {
                    Config.theme = Math.floorMod(Config.theme + d, Theme.values().length);
                    Config.save();
                }));
    }

    private void toggle(String label, String key, boolean state, Runnable flip) {
        int idx = rowI, x = rx(), y = ry(), w = rw(), h = 20;
        rowI++;
        boolean over = inside(mx, my, x, y, w, h);
        float hv = approach("r" + key, over ? 1f : 0f, 0.25f);
        float on = approach("t" + key, state ? 1f : 0f, 0.22f);

        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(slide(idx), 0f, 0f);
        Ui.round(c, x, y, x + w, y + h, 0xFF000000 | Palette.lerp(0x16161F, 0x25253A, hv));
        if (on > 0.02f) c.fill(x, y + 3, x + 2, y + h - 3, 0xFF000000 | Palette.a());
        c.drawText(t, Lang.t(label), x + 8, y + 6, 0xFFE6E6F2, false);
        int sw = 22, sh = 10;
        int sx = x + w - sw - 8, sy = y + (h - sh) / 2;
        Ui.round(c, sx, sy, sx + sw, sy + sh, 0xFF000000 | Palette.lerp(0x3A3A4E, Palette.a(), on));
        int kx = sx + 1 + Math.round(on * (sw - sh));
        Ui.round(c, kx, sy + 1, kx + sh - 2, sy + sh - 1, 0xFFFFFFFF);
        m.pop();

        hits.add(new Hit(x, y, x + w, y + h, btn -> {
            flip.run();
            Config.save();
        }, null));
    }

    private void cycle(String label, String key, String[] names, int cur, IntConsumer set) {
        int idx = rowI, x = rx(), y = ry(), w = rw(), h = 20;
        rowI++;
        boolean over = inside(mx, my, x, y, w, h);
        float hv = approach("r" + key, over ? 1f : 0f, 0.25f);

        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(slide(idx), 0f, 0f);
        Ui.round(c, x, y, x + w, y + h, 0xFF000000 | Palette.lerp(0x16161F, 0x25253A, hv));
        c.drawText(t, Lang.t(label), x + 8, y + 6, 0xFFE6E6F2, false);
        String v = "< " + Lang.t(names[cur]) + " >";
        int accent = Palette.mix(0.5f + 0.5f * MathHelper.sin(Palette.phase(2.0)));
        c.drawText(t, v, x + w - 8 - t.getWidth(v), y + 6, 0xFF000000 | accent, false);
        m.pop();

        int n = names.length;
        hits.add(new Hit(x, y, x + w, y + h,
                btn -> {
                    set.accept(btn == 1 ? Math.floorMod(cur - 1, n) : (cur + 1) % n);
                    Config.save();
                },
                d -> {
                    set.accept(Math.floorMod(cur + d, n));
                    Config.save();
                }));
    }

    private void button(String label, Runnable action) {
        int idx = rowI, x = rx(), y = ry(), w = rw(), h = 20;
        rowI++;
        boolean over = inside(mx, my, x, y, w, h);
        float hv = approach("r" + label, over ? 1f : 0f, 0.25f);
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(slide(idx), 0f, 0f);
        Ui.round(c, x, y, x + w, y + h, 0xFF000000 | Palette.lerp(0x16161F, 0x25253A, hv));
        Ui.hGradientA(c, x + 1, y + 1, x + w - 1, y + h - 1, Palette.a(), Palette.b(), (int) (0x30 + 0x40 * hv));
        c.drawText(t, Lang.t(label), x + 8, y + 6, 0xFFFFFFFF, false);
        c.drawText(t, ">", x + w - 14, y + 6, 0xFFFFFFFF, false);
        m.pop();
        hits.add(new Hit(x, y, x + w, y + h, btn -> action.run(), null));
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private float approach(String key, float target, float speed) {
        float v = anim.getOrDefault(key, target);
        v += (target - v) * speed;
        anim.put(key, v);
        return v;
    }

    private double localX(double mouseX) {
        return (mouseX - this.width / 2.0) / scale + PW / 2.0;
    }

    private double localY(double mouseY) {
        return (mouseY - this.height / 2.0) / scale + PH / 2.0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double lx = localX(mouseX), ly = localY(mouseY);
        for (Hit h : hits) {
            if (lx >= h.x1() && lx < h.x2() && ly >= h.y1() && ly < h.y2()) {
                h.click().accept(button);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Mouse wheel: changes the value under the cursor / theme / tab. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount == 0) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        int dir = verticalAmount < 0 ? 1 : -1;
        double lx = localX(mouseX), ly = localY(mouseY);
        for (Hit h : hits) {
            if (h.scroll() != null && lx >= h.x1() && lx < h.x2() && ly >= h.y1() && ly < h.y2()) {
                h.scroll().accept(dir);
                return true;
            }
        }
        setTab(tab + dir); // anywhere else: flip through the tabs
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            this.close();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            setTab(tab - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            setTab(tab + 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
