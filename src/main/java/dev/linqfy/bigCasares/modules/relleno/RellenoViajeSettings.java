package dev.linqfy.bigCasares.modules.relleno;

import org.bukkit.configuration.ConfigurationSection;

/**
 * Lo que dura el viaje del porro.
 *
 * @param nauseaSeconds segundos de náuseas
 * @param facesSeconds  segundos con caras en la pantalla (0 las apaga)
 */
public record RellenoViajeSettings(int nauseaSeconds, int facesSeconds) {

    public static final int DEFAULT_NAUSEA_SECONDS = 60;
    public static final int DEFAULT_FACES_SECONDS = 20;
    public static final int MAX_SECONDS = 600;

    public RellenoViajeSettings {
        nauseaSeconds = Math.max(0, Math.min(MAX_SECONDS, nauseaSeconds));
        facesSeconds = Math.max(0, Math.min(MAX_SECONDS, facesSeconds));
    }

    public static RellenoViajeSettings defaults() {
        return new RellenoViajeSettings(DEFAULT_NAUSEA_SECONDS, DEFAULT_FACES_SECONDS);
    }

    public static RellenoViajeSettings from(ConfigurationSection config) {
        if (config == null) {
            return defaults();
        }
        return new RellenoViajeSettings(
            config.getInt("relleno.porro.nausea-seconds", DEFAULT_NAUSEA_SECONDS),
            config.getInt("relleno.porro.faces-seconds", DEFAULT_FACES_SECONDS));
    }
}
