package aurora;

import java.awt.Color;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Config {
    static float panelHue = 0.70f, panelLight = 0.18f, accentHue = 0.71f, see = 0.2f, speed = 0.5f;
    static int radius = 6;

    static int panel() {
        int alpha = (int) ((1 - see) * 255);
        return (alpha << 24) | (Color.HSBtoRGB(panelHue, 0.45f, panelLight) & 0xFFFFFF);
    }

    static int accent() {
        return Color.HSBtoRGB(accentHue, 0.6f, 0.95f);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("aurora.properties");
    }

    static void load() {
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file())) {
            p.load(in);
            for (Module m : Module.values()) {
                m.on = Boolean.parseBoolean(p.getProperty(m.name() + ".on", "" + m.on));
                m.x = Integer.parseInt(p.getProperty(m.name() + ".x", "" + m.x));
                m.y = Integer.parseInt(p.getProperty(m.name() + ".y", "" + m.y));
            }
            panelHue = Float.parseFloat(p.getProperty("panelHue", "0.70"));
            panelLight = Float.parseFloat(p.getProperty("panelLight", "0.18"));
            accentHue = Float.parseFloat(p.getProperty("accentHue", "0.71"));
            see = Float.parseFloat(p.getProperty("see", "0.2"));
            speed = Float.parseFloat(p.getProperty("speed", "0.5"));
            radius = Integer.parseInt(p.getProperty("radius", "6"));
        } catch (IOException | NumberFormatException e) {
            // first run or damaged file: keep the defaults
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) {
            p.setProperty(m.name() + ".on", "" + m.on);
            p.setProperty(m.name() + ".x", "" + m.x);
            p.setProperty(m.name() + ".y", "" + m.y);
        }
        p.setProperty("panelHue", "" + panelHue);
        p.setProperty("panelLight", "" + panelLight);
        p.setProperty("accentHue", "" + accentHue);
        p.setProperty("see", "" + see);
        p.setProperty("speed", "" + speed);
        p.setProperty("radius", "" + radius);
        try (Writer out = Files.newBufferedWriter(file())) {
            p.store(out, "Aurora");
        } catch (IOException e) {
            System.err.println("Aurora could not save settings: " + e);
        }
    }
}
