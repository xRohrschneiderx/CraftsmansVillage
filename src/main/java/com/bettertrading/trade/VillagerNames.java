package com.bettertrading.trade;

import java.util.UUID;

/** Feste Namen fuer Dorfbewohner ohne Namensschild, abgeleitet aus der UUID (bleibt ueber Neustarts gleich). */
public final class VillagerNames {

    private static final String[] NAMES = { "Anton", "Berta", "Clemens", "Dora", "Emil", "Frieda", "Gustav", "Hilde",
        "Ida", "Johann", "Karl", "Lotte", "Martin", "Nora", "Otto", "Paula", "Quirin", "Rosa", "Sepp", "Trude",
        "Ulrich", "Vera", "Walter", "Xaver", "Yvonne", "Zenzi", "Albrecht", "Greta", "Hans", "Liesl", "Matthias",
        "Elsa", "Bruno", "Klara", "Fritz", "Agnes", "Konrad", "Mathilde", "Ludwig", "Wilma", "Bernhard", "Gisela",
        "Heinrich", "Irmgard", "Jakob", "Käthe", "Leopold", "Marta", "Norbert", "Ottilie", "Rupert", "Sieglinde",
        "Theo", "Ursula", "Valentin", "Wendelin", "Adelheid", "Balthasar", "Cäcilie", "Dietrich" };

    private VillagerNames() {}

    public static String forUuid(UUID uuid) {
        long h = uuid.getMostSignificantBits() ^ uuid.getLeastSignificantBits();
        return NAMES[(int) Math.floorMod(h, (long) NAMES.length)];
    }
}
