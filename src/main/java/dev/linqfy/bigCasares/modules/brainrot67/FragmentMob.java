package dev.linqfy.bigCasares.modules.brainrot67;

import org.bukkit.entity.EntityType;

import java.util.Locale;
import java.util.Optional;

/**
 * Las entidades raras que sueltan un fragmento. Cada una es un mob vanilla (el cuerpo que se ve en Bedrock y el que
 * recibe los golpes) con un modelo de BetterModel encima.
 */
enum FragmentMob {
    /** El creeper de trabajo: su cuerpo es un creeper, asi que se acerca y explota. */
    LABURINI("laburini", "§f§lLaburini Creeperini", EntityType.CREEPER),
    CHANCHO_RAYADO("chancho_rayado", "§8§lChancho Rayado", EntityType.PIG),
    POLLO_OPA("pollo_opa", "§6§lPollo Opa", EntityType.CHICKEN),
    POLLO_ABUENO("pollo_abueno", "§e§lPollo abueno adios master", EntityType.CHICKEN),
    PERUANO("peruano", "§d§lPeruano", EntityType.VILLAGER),
    BOLIVIANO("boliviano", "§a§lBoliviano", EntityType.VILLAGER),
    BUKA("buka", "§9§lBuka", EntityType.VILLAGER),
    TIO_JEFFREY("tio_jeffrey", "§7§lTío Jeffrey", EntityType.VILLAGER),
    /** Un solo cuerpo con cuatro cabezas. */
    LOS_DEVS("los_devs", "§b§lLos Devs", EntityType.VILLAGER);

    private final String id;
    private final String displayName;
    private final EntityType body;

    FragmentMob(String id, String displayName, EntityType body) {
        this.id = id;
        this.displayName = displayName;
        this.body = body;
    }

    String id() {
        return id;
    }

    String displayName() {
        return displayName;
    }

    EntityType body() {
        return body;
    }

    /** Modelo en src/main/resources/bettermodel/models. */
    String modelKey() {
        return "bigcasares_frag_" + id;
    }

    static Optional<FragmentMob> fromId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String wanted = id.toLowerCase(Locale.ROOT);
        for (FragmentMob mob : values()) {
            if (mob.id.equals(wanted)) {
                return Optional.of(mob);
            }
        }
        return Optional.empty();
    }
}
