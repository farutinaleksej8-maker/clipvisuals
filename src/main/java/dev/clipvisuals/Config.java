package dev.clipvisuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Saves which features are switched on. */
public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("clipvisuals.properties");
    private static final Properties DATA = new Properties();

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader in = Files.newBufferedReader(FILE)) {
            DATA.load(in);
        } catch (IOException e) {
            System.err.println("[ClipVisuals] config not loaded: " + e.getMessage());
        }
    }

    public static boolean on(Feature f) {
        return Boolean.parseBoolean(DATA.getProperty(f.name(), Boolean.toString(f.byDefault)));
    }

    public static void toggle(Feature f) {
        DATA.setProperty(f.name(), Boolean.toString(!on(f)));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            DATA.store(out, "ClipVisuals");
        } catch (IOException e) {
            System.err.println("[ClipVisuals] config not saved: " + e.getMessage());
        }
    }
}
