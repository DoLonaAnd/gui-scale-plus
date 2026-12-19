package com.claudechat.guiscale;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;

/**
 * guiScale codes: 0 = auto, 1..99 = whole scales (vanilla meaning), 100..999 = n/2 (old, 107 = x3.5),
 * 1000+n = n/100 (e.g. 1325 = x3.25).
 * Whole scales >= 4 and all half scales use a relaxed minimum screen size (256 x 192).
 */
public final class Hook {
    public static final int RELAX_W = 256, RELAX_H = 192;
    private static Field fWD, fHD, fW, fH, fS;
    private static boolean failed;

    private static int code() {
        try {
            Minecraft mc = Minecraft.func_71410_x();
            return mc != null && mc.field_71474_y != null ? mc.field_71474_y.field_74335_Z : 0;
        } catch (Throwable t) { return 0; }
    }

    public static double factor(int code) {
        if (code >= 1000) return (code - 1000) / 100.0;
        if (code >= 100) return (code - 100) / 2.0;
        return code;
    }

    /** Code for a scale: 1, 2, 3 keep vanilla codes; anything else is stored as 1000 + scale*100. */
    public static int code(double f) {
        int c = (int) Math.round(f * 100);
        if (c == 100 || c == 200 || c == 300) return c / 100;
        return 1000 + c;
    }

    /** Largest scale the window allows (relaxed minimum), two decimals. */
    public static double maxFactor(Minecraft mc) {
        double m = Math.min(mc.field_71443_c / (double) RELAX_W, mc.field_71440_d / (double) RELAX_H);
        return Math.max(1.0, Math.floor(m * 100) / 100.0);
    }

    private static boolean relaxed() { int c = code(); return c >= 4; }
    public static int minWidth() { return relaxed() ? RELAX_W : 320; }
    public static int minHeight() { return relaxed() ? RELAX_H : 240; }

    /** Overrides the computed size for half-step scales. */
    public static void adjust(Object sr) {
        int c = code();
        if (c < 100 || failed) return;
        try {
            Minecraft mc = Minecraft.func_71410_x();
            double f = factor(c);
            double w = mc.field_71443_c / f, h = mc.field_71440_d / f;
            if (f < 1 || w < RELAX_W || h < RELAX_H) return;
            if (fWD == null) {
                Class<?> k = sr.getClass();
                fWD = acc(k, "field_78332_c", "scaledWidthD");
                fHD = acc(k, "field_78329_d", "scaledHeightD");
                fW = acc(k, "field_78333_a", "scaledWidth");
                fH = acc(k, "field_78331_b", "scaledHeight");
                fS = acc(k, "field_78330_e", "scaleFactor");
            }
            // Whole-number GUI size: drawing (the double size) and mouse / layout code (the int size)
            // must use exactly the same numbers, or the cursor drifts away from what is drawn.
            int iw = (int) Math.round(w), ih = (int) Math.round(h);
            fWD.setDouble(sr, iw);
            fHD.setDouble(sr, ih);
            fW.setInt(sr, iw);
            fH.setInt(sr, ih);
            fS.setInt(sr, Math.max(1, (int) Math.round(f)));
        } catch (Throwable t) {
            failed = true;
            System.out.println("[GUI Scale Plus] half-step scale unavailable: " + t);
        }
    }

    private static Field acc(Class<?> k, String srg, String mcp) throws NoSuchFieldException {
        Field f;
        try { f = k.getDeclaredField(srg); } catch (NoSuchFieldException e) { f = k.getDeclaredField(mcp); }
        f.setAccessible(true);
        try { // drop 'final' so the doubles can be written
            Field mod = Field.class.getDeclaredField("modifiers");
            mod.setAccessible(true);
            mod.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        } catch (Throwable ignored) {}
        return f;
    }
}
