package dev.linqfy.bigCasares.modules.relleno;

import org.bukkit.configuration.ConfigurationSection;

/**
 * Lo que hace el porro.
 *
 * @param effectSeconds  segundos que duran los efectos (0 los apaga)
 * @param nauseaLevel    nivel de náuseas (0 sin náuseas)
 * @param slownessLevel  nivel de lentitud (0 sin lentitud)
 * @param hungerLevel    nivel de hambre (0 sin hambre)
 * @param facesSeconds   segundos con caras en la pantalla (0 las apaga)
 */
public record RellenoViajeSettings(int effectSeconds, int nauseaLevel, int slownessLevel, int hungerLevel,
                                   int facesSeconds) {

    public static final int DEFAULT_EFFECT_SECONDS = 60;
    public static final int DEFAULT_NAUSEA_LEVEL = 3;
    public static final int DEFAULT_SLOWNESS_LEVEL = 2;
    public static final int DEFAULT_HUNGER_LEVEL = 1;
    public static final int DEFAULT_FACES_SECONDS = 20;
    public static final int MAX_SECONDS = 600;
    public static final int MAX_LEVEL = 10;

    public RellenoViajeSettings {
        effectSeconds = clamp(effectSeconds, MAX_SECONDS);
        nauseaLevel = clamp(nauseaLevel, MAX_LEVEL);
        slownessLevel = clamp(slownessLevel, MAX_LEVEL);
        hungerLevel = clamp(hungerLevel, MAX_LEVEL);
        facesSeconds = clamp(facesSeconds, MAX_SECONDS);
    }

    public static RellenoViajeSettings defaults() {
        return new RellenoViajeSettings(DEFAULT_EFFECT_SECONDS, DEFAULT_NAUSEA_LEVEL, DEFAULT_SLOWNESS_LEVEL,
            DEFAULT_HUNGER_LEVEL, DEFAULT_FACES_SECONDS);
    }

    public static RellenoViajeSettings from(ConfigurationSection config) {
        if (config == null) {
            return defaults();
        }
        return new RellenoViajeSettings(
            config.getInt("relleno.porro.effect-seconds", DEFAULT_EFFECT_SECONDS),
            config.getInt("relleno.porro.nausea-level", DEFAULT_NAUSEA_LEVEL),
            config.getInt("relleno.porro.slowness-level", DEFAULT_SLOWNESS_LEVEL),
            config.getInt("relleno.porro.hunger-level", DEFAULT_HUNGER_LEVEL),
            config.getInt("relleno.porro.faces-seconds", DEFAULT_FACES_SECONDS));
    }

    /** Ticks que duran los efectos. */
    int effectTicks() {
        return effectSeconds * 20;
    }

    private static int clamp(int value, int max) {
        return Math.max(0, Math.min(max, value));
    }
}
