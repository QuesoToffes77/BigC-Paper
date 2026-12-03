package dev.linqfy.bigCasares.modules.missions;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Lets other modules name their own items for {@link MissionType#HOLD_MODULE_ITEM}. Each module registers one
 * resolver that returns an id such as "caichet:llave" for its items and null for anything else.
 */
public final class MissionItemIds {

    private static final Map<String, Function<ItemStack, String>> RESOLVERS = new ConcurrentHashMap<>();

    private MissionItemIds() {
    }

    public static void register(String owner, Function<ItemStack, String> resolver) {
        RESOLVERS.put(owner, resolver);
    }

    public static void unregister(String owner) {
        RESOLVERS.remove(owner);
    }

    static String idOf(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return null;
        }
        for (Function<ItemStack, String> resolver : RESOLVERS.values()) {
            String id = resolver.apply(item);
            if (id != null) {
                return id;
            }
        }
        return null;
    }

    static int count(Player player, String id) {
        int total = 0;
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack != null && id.equalsIgnoreCase(idOf(stack))) {
                total += stack.getAmount();
            }
        }
        return total;
    }
}
