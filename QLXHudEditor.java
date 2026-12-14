package dev.qlx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

/** Drag the hotbar, the target card and the watermark with the mouse. */
public class QLXHudEditor extends Screen {
    private final Screen parent;
    private int dragging = -1;
    private double accX, accY;

    public QLXHudEditor(Screen parent) {
        super(Text.literal("QLX HUD"));
        this.parent = parent;
    }

    private int[][] rects() {
        return new int[][]{
                QLXHudLayout.hotbar(this.width, this.height),
                QLXHudLayout.card(this.width, this.height),
                QLXHudLayout.watermark(this.client, this.width, this.height),
                QLXHudLayout.info(this.client, this.width, this.height),
                QLXHudLayout.armor(this.width, this.height)
        };
    }

    private static final String[] NAMES = {"Hotbar", "Target", "Watermark", "Info", "Armor"};

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x66050510);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        Palette.update();
        int a = Palette.a(), b = Palette.b();
        // faint centre guides
        ctx.fill(this.width / 2, 0, this.width / 2 + 1, this.height, 0x22FFFFFF);
        ctx.fill(0, this.height / 2, this.width, this.height / 2 + 1, 0x22FFFFFF);

        int[][] rs = rects();
        for (int i = 0; i < rs.length; i++) {
            int[] r = rs[i];
            boolean hov = mouseX >= r[0] && mouseX < r[0] + r[2] && mouseY >= r[1] && mouseY < r[1] + r[3];
            int al = (dragging == i || hov) ? 0x55 : 0x2A;
            ctx.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], (al << 24) | Palette.mix(0.5f + 0.5f * MathHelper.sin(Palette.phase(2.0) + i)));
            Ui.hGradient(ctx, r[0], r[1], r[0] + r[2], r[1] + 1, a, b);
            Ui.hGradient(ctx, r[0], r[1] + r[3] - 1, r[0] + r[2], r[1] + r[3], b, a);
            ctx.fill(r[0], r[1], r[0] + 1, r[1] + r[3], 0xFF000000 | a);
            ctx.fill(r[0] + r[2] - 1, r[1], r[0] + r[2], r[1] + r[3], 0xFF000000 | b);
            String label = Lang.t(NAMES[i]);
            ctx.drawText(this.textRenderer, label, r[0] + r[2] / 2 - this.textRenderer.getWidth(label) / 2,
                    r[1] + r[3] / 2 - 4, 0xFFFFFFFF, true);
        }
        String hint = Lang.t("Drag elements with the mouse   |   R - reset   |   ESC - save");
        ctx.drawText(this.textRenderer, hint, this.width / 2 - this.textRenderer.getWidth(hint) / 2,
                this.height / 2 - 40, 0xFFE8E8F4, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int[][] rs = rects();
        for (int i = rs.length - 1; i >= 0; i--) {
            int[] r = rs[i];
            if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) {
                dragging = i;
                accX = 0;
                accY = 0;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging < 0) return super.mouseDragged(mx, my, button, dx, dy);
        accX += dx;
        accY += dy;
        int ix = (int) accX, iy = (int) accY;
        accX -= ix;
        accY -= iy;
        int[] r = rects()[dragging];
        // keep the element fully on screen
        ix = MathHelper.clamp(r[0] + ix, 0, this.width - r[2]) - r[0];
        iy = MathHelper.clamp(r[1] + iy, 0, this.height - r[3]) - r[1];
        switch (dragging) {
            case 0 -> { Config.hotbarDx += ix; Config.hotbarDy += iy; }
            case 1 -> { Config.cardDx += ix; Config.cardDy += iy; }
            case 2 -> { Config.wmDx += ix; Config.wmDy += iy; }
            case 3 -> { Config.infoDx += ix; Config.infoDy += iy; }
            default -> { Config.armorDx += ix; Config.armorDy += iy; }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (dragging >= 0) {
            dragging = -1;
            Config.save();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_R) {
            Config.hotbarDx = Config.hotbarDy = Config.cardDx = Config.cardDy = Config.wmDx = Config.wmDy = Config.infoDx = Config.infoDy = Config.armorDx = Config.armorDy = 0;
            Config.save();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        Config.save();
        this.client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
