package dev.qlx;

/** The 9 colour themes. Each one is a smooth gradient between two colours. */
public enum Theme {
    MONO("Mono",       0x2B2B2B, 0xE8E8E8),
    GALAXY("Galaxy",   0x7A22FF, 0x3A5BFF),
    NATURE("Nature",   0xA4FF10, 0x22B33A),
    OCEAN("Ocean",     0x1534FF, 0x2A6BFF),
    ARCTIC("Arctic",   0x4DE0FF, 0x2F6BFF),
    CRIMSON("Crimson", 0xFF1A1A, 0x8A0000),
    TOXIC("Toxic",     0xF5E610, 0x6BD81C),
    SUNSET("Sunset",   0xFF8A1F, 0xFFD04D),
    DREAM("Dream",     0xFF5ED8, 0x8F55FF);

    public final String label;
    public final int a;
    public final int b;

    Theme(String label, int a, int b) {
        this.label = label;
        this.a = a;
        this.b = b;
    }

    public static Theme byIndex(int i) {
        Theme[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}
