package dev.qlx;

/**
 * Current animated colours. When the theme changes the colours slide smoothly
 * towards the new ones instead of jumping.
 */
public final class Palette {
    private static final float[] A = new float[3];
    private static final float[] B = new float[3];
    private static boolean ready;
    private static long last = System.nanoTime();

    private Palette() {}

    public static void update() {
        Theme t = Theme.byIndex(Config.theme);
        if (!ready) {
            for (int i = 0; i < 3; i++) {
                A[i] = chan(t.a, i);
                B[i] = chan(t.b, i);
            }
            ready = true;
        }
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.1f);
        last = now;
        float k = 1f - (float) Math.exp(-dt * 6f);
        for (int i = 0; i < 3; i++) {
            A[i] += (chan(t.a, i) - A[i]) * k;
            B[i] += (chan(t.b, i) - B[i]) * k;
        }
    }

    private static float chan(int rgb, int i) {
        return (rgb >> (16 - 8 * i)) & 255;
    }

    private static void ensure() {
        if (!ready) update();
    }

    public static int a() {
        ensure();
        return pack(A[0], A[1], A[2]);
    }

    public static int b() {
        ensure();
        return pack(B[0], B[1], B[2]);
    }

    /** Colour between A (t=0) and B (t=1). */
    public static int mix(float t) {
        ensure();
        t = Math.max(0f, Math.min(1f, t));
        return pack(A[0] + (B[0] - A[0]) * t, A[1] + (B[1] - A[1]) * t, A[2] + (B[2] - A[2]) * t);
    }

    /** Seamless looping phase in [0, 2*PI). */
    public static float phase(double speed) {
        return (float) ((System.nanoTime() / 1_000_000_000.0 * speed) % (Math.PI * 2));
    }

    public static int pack(float r, float g, float b) {
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    private static int clamp(float v) {
        return Math.max(0, Math.min(255, Math.round(v)));
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        float r = ((c1 >> 16) & 255) + (((c2 >> 16) & 255) - ((c1 >> 16) & 255)) * t;
        float g = ((c1 >> 8) & 255) + (((c2 >> 8) & 255) - ((c1 >> 8) & 255)) * t;
        float b = (c1 & 255) + ((c2 & 255) - (c1 & 255)) * t;
        return pack(r, g, b);
    }

    public static int shade(int rgb, float f) {
        return pack(((rgb >> 16) & 255) * f, ((rgb >> 8) & 255) * f, (rgb & 255) * f);
    }

    public static int lighten(int rgb, float t) {
        return lerp(rgb, 0xFFFFFF, t);
    }
}
