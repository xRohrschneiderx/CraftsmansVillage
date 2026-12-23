package com.bettertrading;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    private static final String CATEGORY_CLIENT = "client";

    /** Suchradius des Marktstands in Bloecken (kugelfoermig um den Stand). */
    public static int searchRange = 32;

    /** Nur Client: GUI im Dunkelmodus anzeigen. */
    public static boolean darkMode = false;

    private static Configuration configuration;

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);

        searchRange = configuration.getInt(
            "searchRange",
            Configuration.CATEGORY_GENERAL,
            searchRange,
            1,
            64,
            "Maximaler Radius in Bloecken, den Spieler am Marktstand einstellen koennen (+/- im Fenster)");
        darkMode = configuration
            .getBoolean("darkMode", CATEGORY_CLIENT, darkMode, "Marktstand-Fenster im Dunkelmodus anzeigen");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    /** Umschalten aus der GUI heraus und sofort speichern. */
    public static void setDarkMode(boolean dark) {
        darkMode = dark;
        if (configuration != null) {
            configuration.get(CATEGORY_CLIENT, "darkMode", false)
                .set(dark);
            configuration.save();
        }
    }
}
