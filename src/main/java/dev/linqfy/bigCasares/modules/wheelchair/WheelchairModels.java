package dev.linqfy.bigCasares.modules.wheelchair;

import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.animation.AnimationIterator;
import kr.toxicity.model.api.animation.AnimationModifier;
import kr.toxicity.model.api.bukkit.platform.BukkitAdapter;
import kr.toxicity.model.api.platform.PlatformPlayer;
import kr.toxicity.model.api.tracker.EntityTracker;
import kr.toxicity.model.api.tracker.ModelRotation;
import kr.toxicity.model.api.tracker.ModelScaler;
import kr.toxicity.model.api.tracker.TrackerModifier;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.logging.Logger;

/**
 * El modelo de la silla y, mientras dura el backflip, el cuerpo del jugador girando con ella: un pasajero vanilla no
 * se puede inclinar, así que BetterModel lo reemplaza por su skin articulada y al terminar vuelve.
 */
final class WheelchairModels {

    static final String CHAIR = "bigcasares_wheelchair";
    static final String RIDER = "bigcasares_wheelchair_rider";
    private static final String BACKFLIP = "backflip";
    private static final String HURT = "hurt";

    /** A quién se le muestran los modelos: a los de Bedrock no, que ven el animal que la mueve. */
    private final Predicate<UUID> showModelTo;
    private final Logger logger;
    /** Concurrente porque BetterModel avisa el final de una animación desde su propio hilo. */
    private final Map<UUID, EntityTracker> flippingRiders = new ConcurrentHashMap<>();
    private final FlipGhosts ghosts = new FlipGhosts();
    private boolean warned;

    WheelchairModels(Predicate<UUID> showModelTo, Logger logger) {
        this.showModelTo = showModelTo;
        this.logger = logger;
    }

    void attach(Entity chair) {
        tracker(chair);
    }

    void hurt(Entity chair) {
        tracker(chair).ifPresent(tracker -> tracker.animate(HURT, AnimationModifier.DEFAULT_WITH_PLAY_ONCE));
    }

    void backflip(Entity chair, Player rider, float speed) {
        AnimationModifier once = AnimationModifier.builder()
            .type(AnimationIterator.Type.PLAY_ONCE)
            .speed(speed)
            .build();
        tracker(chair).ifPresent(tracker -> tracker.animate(BACKFLIP, once));
        if (rider != null && !rider.isInvisible()) {
            flipRider(rider, once);
        }
    }

    private void flipRider(Player rider, AnimationModifier once) {
        UUID id = rider.getUniqueId();
        restoreRider(id);
        BetterModel.limb(RIDER).ifPresent(renderer -> WheelchairSkins.ready(rider).ifPresent(skin -> {
            EntityTracker tracker = renderer.getOrCreate(
                BukkitAdapter.adapt(rider), skin, TrackerModifier.DEFAULT, this::restrictViewers);
            flippingRiders.put(id, tracker);
            if (!tracker.animate(BACKFLIP, once, () -> finish(id, tracker))) {
                finish(id, tracker);
            }
        }));
    }

    /** Vuelve a mostrar al jugador: se bajó, se fue o la silla se rompió en medio del giro. */
    void restoreRider(UUID rider) {
        EntityTracker tracker = flippingRiders.get(rider);
        if (tracker != null) {
            finish(rider, tracker);
        }
    }

    void restoreRiders() {
        flippingRiders.keySet().forEach(this::restoreRider);
        tick();
    }

    void tick() {
        ghosts.update(Set.copyOf(flippingRiders.keySet()));
    }

    private void finish(UUID rider, EntityTracker tracker) {
        flippingRiders.remove(rider, tracker);
        tracker.close();
    }

    void detach(Entity chair) {
        BetterModel.registry(BukkitAdapter.adapt(chair)).ifPresent(registry -> registry.remove(CHAIR));
    }

    private Optional<EntityTracker> tracker(Entity chair) {
        var renderer = BetterModel.model(CHAIR);
        if (renderer.isEmpty() && !warned) {
            warned = true;
            logger.warning("[Wheelchair] Modelo de BetterModel no cargado: " + CHAIR);
        }
        return renderer.map(model -> model.getOrCreate(
            BukkitAdapter.adapt(chair), TrackerModifier.DEFAULT, tracker -> {
                // el animal está achicado para que el asiento quede a la altura justa; el modelo ya viene a escala
                tracker.scaler(ModelScaler.value(1.0F));
                // sin esto el cuerpo gira hacia donde avanza, y marcha atrás la silla se daría vuelta
                tracker.rotation(() -> new ModelRotation(0.0F, chair.getYaw()));
                restrictViewers(tracker);
            }));
    }

    /**
     * {@code EntityTracker.spawnCondition} llegó en BetterModel 3.5.0 y BigCasares compila contra 3.2.0: se llama si
     * el servidor lo tiene. Sin él, todos ven el modelo.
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
