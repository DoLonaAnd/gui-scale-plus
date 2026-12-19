package com.claudechat.guiscale;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;

/** Lets the player type any GUI scale (e.g. 3.25) or step it with buttons. */
public class GuiScaleInput extends GuiScreen {
    private final GuiScreen parent;
    private final GuiScalePlus mod;
    private GuiTextField field;
    private String msg = "";

    public GuiScaleInput(GuiScreen parent, GuiScalePlus mod) { this.parent = parent; this.mod = mod; }

    private int current() { return field_146297_k.field_71474_y.field_74335_Z; }
    private double currentFactor() {
        int c = current();
        return c == 0 ? 0 : Hook.factor(c);
    }

    @Override
    public void func_73866_w_() {
        field_146292_n.clear();
        int cx = field_146294_l / 2, y = field_146295_m / 2 - 50;
        String old = field != null ? field.func_146179_b() : (current() == 0 ? "" : GuiScalePlus.fmt(currentFactor()));
        field = new GuiTextField(0, field_146289_q, cx - 50, y + 22, 100, 20);
        field.func_146203_f(6);
        field.func_146180_a(old);
        field.func_146195_b(true);
        for (int i = 0; i < STEPS.length; i++) {
            double d = STEPS[i];
            String t = (d > 0 ? "+" : "") + GuiScalePlus.fmt(d);
            field_146292_n.add(new GuiButton(10 + i, cx - 101 + i * 34, y + 46, 32, 20, t));
        }
        field_146292_n.add(new GuiButton(3, cx - 100, y + 70, 98, 20, "自動"));
        field_146292_n.add(new GuiButton(4, cx + 2, y + 70, 98, 20, "適用"));
        field_146292_n.add(new GuiButton(5, cx - 100, y + 96, 200, 20, "完了"));
    }

    private static final double[] STEPS = { -0.5, -0.1, -0.05, 0.05, 0.1, 0.5 };

    private void apply(double f) {
        double max = Hook.maxFactor(field_146297_k);
        msg = "";
        if (f < 1) { f = 1; msg = "§e最小は ×1 です"; }
        if (f > max) { f = max; msg = "§eこのウィンドウでは ×" + GuiScalePlus.fmt(max) + " が最大です"; }
        f = Math.round(f * 100) / 100.0;
        set(Hook.code(f));
        field.func_146180_a(GuiScalePlus.fmt(f));
    }

    private void set(int code) {
        field_146297_k.field_71474_y.field_74335_Z = code;
        mod.applied(code);
        try { field_146297_k.field_71474_y.getClass().getMethod("func_74303_b").invoke(field_146297_k.field_71474_y); } catch (Throwable ignored) {}
        ScaledResolution sr = new ScaledResolution(field_146297_k);
        func_146280_a(field_146297_k, sr.func_78326_a(), sr.func_78328_b());
    }

    private Double parse() {
        try { return Double.parseDouble(field.func_146179_b().trim().replace(',', '.').replace("×", "")); }
        catch (Exception e) { return null; }
    }

    @Override
    protected void func_146284_a(GuiButton b) throws IOException {
        switch (b.field_146127_k) {
            case 3: set(0); field.func_146180_a(""); msg = ""; break;
            case 4: { Double v = parse(); if (v == null) msg = "§c数値を入力してください（例: 3.25）"; else apply(v); break; }
            case 5: field_146297_k.func_147108_a(parent); break;
            default:
                int i = b.field_146127_k - 10;
                if (i >= 0 && i < STEPS.length) {
                    Double v = parse();
                    double base = v != null ? v : (currentFactor() > 0 ? currentFactor() : 3);
                    apply(base + STEPS[i]);
                }
        }
    }

    @Override
    protected void func_73869_a(char c, int key) throws IOException {
        if (key == 1) { field_146297_k.func_147108_a(parent); return; }       // Esc
        if (key == 28 || key == 156) { Double v = parse(); if (v != null) apply(v); return; } // Enter
        if (Character.isDigit(c) || c == '.' || c == ',' || c < 32 || key == 14 || key == 211 || key == 203 || key == 205)
            field.func_146201_a(c, key);
    }

    @Override
    protected void func_73864_a(int x, int y, int b) throws IOException {
        super.func_73864_a(x, y, b);
        field.func_146192_a(x, y, b);
    }

    @Override public void func_73876_c() { field.func_146178_a(); }

    @Override
    public void func_73863_a(int mx, int my, float pt) {
        func_146276_q_();
        int cx = field_146294_l / 2, y = field_146295_m / 2 - 50;
        func_73732_a(field_146289_q, "GUIの大きさ", cx, y - 14, 0xFFFFFF);
        String cur = current() == 0 ? "自動" : "×" + GuiScalePlus.fmt(currentFactor());
        func_73732_a(field_146289_q, "§7現在: §f" + cur + "§7（このウィンドウの最大 ×" + GuiScalePlus.fmt(Hook.maxFactor(field_146297_k)) + "）", cx, y + 4, 0xFFFFFF);
        field.func_146194_f();
        if (!msg.isEmpty()) func_73732_a(field_146289_q, msg, cx, y + 122, 0xFFFFFF);
        func_73732_a(field_146289_q, "§8×1・×2・×3以外はドットが少し不揃いになります", cx, y + 136, 0xFFFFFF);
        super.func_73863_a(mx, my, pt);
    }
}
