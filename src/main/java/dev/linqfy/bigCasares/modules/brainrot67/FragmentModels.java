package dev.linqfy.bigCasares.modules.brainrot67;

import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.bukkit.platform.BukkitAdapter;
import kr.toxicity.model.api.platform.PlatformPlayer;
import kr.toxicity.model.api.tracker.EntityTracker;
import org.bukkit.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.logging.Logger;

/** Pone el modelo de BetterModel sobre el cuerpo de cada entidad. */
final class FragmentModels {

    /** A quien se le muestra el modelo: a los de Bedrock no, que ven el mob vanilla (con el nombre arriba). */
    private final Predicate<UUID> showModelTo;
    private final Logger logger;
    private final Map<UUID, EntityTracker> trackers = new HashMap<>();
    private boolean warned;

    FragmentModels(Predicate<UUID> showModelTo, Logger logger) {
        this.showModelTo = showModelTo;
        this.logger = logger;
    }

    void attach(Entity body, FragmentMob mob) {
        if (trackers.containsKey(body.getUniqueId())) {
            return;
        }
        var renderer = BetterModel.model(mob.modelKey());
        if (renderer.isEmpty()) {
            if (!warned) {
                warned = true;
                logger.warning("Modelo de BetterModel no cargado: " + mob.modelKey()
                    + ". Las entidades de brainrot67 se ven como el mob vanilla.");
            }
            return;
        }
        EntityTracker tracker = renderer.get().getOrCreate(BukkitAdapter.adapt(body));
        restrictViewers(tracker);
        trackers.put(body.getUniqueId(), tracker);
    }

    void detach(UUID bodyId) {
        trackers.remove(bodyId);
    }

    void close(UUID bodyId) {
        EntityTracker tracker = trackers.remove(bodyId);
        if (tracker != null) {
            tracker.close();
        }
    }

    void closeAll() {
        for (EntityTracker tracker : trackers.values()) {
            tracker.close();
        }
        trackers.clear();
    }

    /**
     * {@code EntityTracker.spawnCondition} llego en BetterModel 3.5.0 y BigCasares compila contra 3.2.0: se llama si
     * el servidor lo tiene (como en Don Pollos). Sin el, todos ven el modelo.
     */
    private void restrictViewers(EntityTracker tracker) {
        Predicate<PlatformPlayer> condition = player -> showModelTo.test(player.uuid());
        try {
            tracker.getClass().getMethod("spawnCondition", Predicate.class).invoke(tracker, condition);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            // BetterModel sin spawnCondition
        }
    }
}
