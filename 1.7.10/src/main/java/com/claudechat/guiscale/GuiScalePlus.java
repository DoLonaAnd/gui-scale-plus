package com.claudechat.guiscale;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionsRowList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Lets the video settings "GUI Scale" button go beyond Large (x3): Auto, x1, x2, x3, x4 ... up to
 * the largest scale the window allows, then back to Auto. Vanilla already honours any guiScale
 * value stored in options.txt; this only extends the button cycle and its label.
 */
@Mod(modid = "guiscaleplus", name = "GUI Scale Plus", version = GuiScalePlus.VERSION, acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*")
public class GuiScalePlus {
    public static final String VERSION = "1.0.0";
    private int known = -1;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (!(e.gui instanceof GuiVideoSettings)) return;
        Minecraft mc = Minecraft.func_71410_x();
        if (known < 0) known = mc.field_71474_y.field_74335_Z;
        relabel(e.gui, mc);
    }

    /** 1.7.10: option rows are clicked outside the button events, so watch the value every frame. */
    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Pre e) {
        if (!(e.gui instanceof GuiVideoSettings)) return;
        Minecraft mc = Minecraft.func_71410_x();
        int now = mc.field_71474_y.field_74335_Z;
        if (known < 0) { known = now; return; }
        if (now == known) return;
        // the vanilla GUI scale button was clicked: undo its step and open the input screen instead
        mc.field_71474_y.field_74335_Z = known;
        mc.func_147108_a(new GuiScaleInput(e.gui, this));
    }

    void applied(int code) { known = code; }

    static String label(int v) {
        String name = I18n.func_135052_a("options.guiScale");
        String val;
        switch (v) {
            case 0: val = I18n.func_135052_a("options.guiScale.auto"); break;
            case 1: val = I18n.func_135052_a("options.guiScale.small"); break;
            case 2: val = I18n.func_135052_a("options.guiScale.normal"); break;
            case 3: val = I18n.func_135052_a("options.guiScale.large"); break;
            default:
                double f = Hook.factor(v);
                val = "×" + fmt(f);
        }
        return name + ": " + val;
    }

    static String fmt(double f) {
        String t = String.format("%.2f", f);
        while (t.endsWith("0")) t = t.substring(0, t.length() - 1);
        if (t.endsWith(".")) t = t.substring(0, t.length() - 1);
        return t;
    }

    /** Finds the GUI scale option button inside the video settings list and fixes its text. */
    private static void relabel(GuiScreen gui, Minecraft mc) {
        try {
            for (Class<?> c = gui.getClass(); c != null && c != GuiScreen.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!net.minecraft.client.gui.GuiListExtended.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object list = f.get(gui);
                    if (list != null) relabelList(list, mc);
                }
            }
        } catch (Throwable t) {
            // label is cosmetic; ignore
        }
    }

    private static void relabelList(Object list, Minecraft mc) throws IllegalAccessException {
        for (Class<?> c = list.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!List.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object rows = f.get(list);
                if (!(rows instanceof List)) continue;
                for (Object row : (List<?>) rows) {
                    if (row == null) continue;
                    for (Field bf : row.getClass().getDeclaredFields()) {
                        if (!GuiButton.class.isAssignableFrom(bf.getType())) continue;
                        bf.setAccessible(true);
                        Object b = bf.get(row);
                        if (b instanceof GuiOptionButton) {
                            Object opt = ((GuiOptionButton) b).func_146136_c();
                            if (opt instanceof Enum && "GUI_SCALE".equals(((Enum<?>) opt).name()))
                                ((GuiButton) b).field_146126_j = label(mc.field_71474_y.field_74335_Z);
                        }
                    }
                }
            }
        }
    }
}
