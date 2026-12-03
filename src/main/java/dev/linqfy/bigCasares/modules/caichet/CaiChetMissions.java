package dev.linqfy.bigCasares.modules.caichet;

import dev.linqfy.bigCasares.modules.missions.MissionItemIds;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Lo que el modulo le cuenta a las misiones diarias y semanales: eventos con nombre ("caichet:jarra", "caichet:ojo"...)
 * y como reconocer sus objetos en el inventario ("caichet:llave", "caichet:cuadro"...). Las misiones estan en el
 * config.yml con {@code module: caichet}, asi que solo entran en la rotacion con el modulo prendido.
 */
final class CaiChetMissions {

    static final String OWNER = "caichet";
    static final String PAINTING = "cuadro";

    private CaiChetMissions() {
    }

    static void register() {
        MissionItemIds.register(OWNER, CaiChetMissions::itemId);
    }

    static void unregister() {
        MissionItemIds.unregister(OWNER);
    }

    /** Suma uno al evento (sin el prefijo del modulo) para las misiones de ese jugador que lo piden. */
    static void record(Player player, String event) {
        var missions = CaiChetRuntime.plugin().getMissionModule();
        if (missions != null && missions.isEnabled()) {
            missions.recordModuleEvent(player, eventKey(event), 1);
        }
    }

    static String eventKey(String event) {
        return OWNER + ":" + event;
    }

    private static String itemId(ItemStack item) {
        String id = HotelLoot.idOf(item);
        if (id != null) {
            return eventKey(id);
        }
        if (item.getType() == Material.PAINTING && item.hasData(DataComponentTypes.PAINTING_VARIANT)) {
            var art = item.getData(DataComponentTypes.PAINTING_VARIANT);
            if (art != null && DreamPaintings.idOf(art.key()) != null) {
                return eventKey(PAINTING);
            }
        }
        return null;
    }
}
