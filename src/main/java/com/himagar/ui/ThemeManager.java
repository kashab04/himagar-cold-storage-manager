package com.himagar.ui;

import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import com.himagar.i18n.Messages;

import java.awt.Color;
import java.awt.Font;
import java.awt.Window;

/**
 * Switches between light and dark themes.
 * Uses FlatLaf if its JAR is on the classpath (e.g. when run with Maven),
 * otherwise falls back to Java's built-in Nimbus, so the app also runs
 * as a single JAR with no extra libraries.
 */
final class ThemeManager {

    private ThemeManager() {
    }

    static void apply(boolean dark) {
        if (!tryFlatLaf(dark)) {
            applyNimbus(dark);
        }
        // Bangla letters need a slightly bigger size to read as clearly as English
        UIManager.getLookAndFeelDefaults().put("defaultFont",
                new FontUIResource(Font.SANS_SERIF, Font.PLAIN, Messages.isBangla() ? 15 : 13));
        for (Window w : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(w);
        }
    }

    private static boolean tryFlatLaf(boolean dark) {
        try {
            String name = dark ? "com.formdev.flatlaf.FlatDarkLaf" : "com.formdev.flatlaf.FlatLightLaf";
            LookAndFeel laf = (LookAndFeel) Class.forName(name).getDeclaredConstructor().newInstance();
            UIManager.setLookAndFeel(laf);
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            return true;
        } catch (ReflectiveOperationException | ClassCastException | javax.swing.UnsupportedLookAndFeelException e) {
            return false;
        }
    }

    private static void applyNimbus(boolean dark) {
        if (dark) {
            put("control", 0x2B2D31);
            put("nimbusBase", 0x1E1F22);
            put("nimbusLightBackground", 0x313338);
            put("text", 0xE6E6E6);
            put("nimbusFocus", 0x4A90D9);
            put("nimbusSelectionBackground", 0x3D6FB0);
            put("nimbusSelectedText", 0xFFFFFF);
            put("nimbusDisabledText", 0x8A8A8A);
            put("info", 0x3A3C42);
            put("nimbusBlueGrey", 0x4A4D55);
            put("Table.alternateRowColor", 0x2F3136);
            put("Table.background", 0x313338);
        } else {
            put("control", 0xF2F4F7);
            put("nimbusBase", 0x33628C);
            put("nimbusLightBackground", 0xFFFFFF);
            put("text", 0x1F1F1F);
            put("nimbusFocus", 0x73A4D1);
            put("nimbusSelectionBackground", 0x39698A);
            put("nimbusSelectedText", 0xFFFFFF);
            put("nimbusDisabledText", 0x8E8F91);
            put("info", 0xF2F2BD);
            put("nimbusBlueGrey", 0xA9B0BE);
            put("Table.alternateRowColor", 0xF5F7FA);
            put("Table.background", 0xFFFFFF);
        }
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (javax.swing.UnsupportedLookAndFeelException e) {
            // keep whatever look and feel is active
        }
    }

    private static void put(String key, int rgb) {
        UIManager.put(key, new ColorUIResource(new Color(rgb)));
    }
}
