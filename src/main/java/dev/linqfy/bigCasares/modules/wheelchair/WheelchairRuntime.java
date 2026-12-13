package dev.linqfy.bigCasares.modules.wheelchair;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Las sillas del mundo. Cada una es un chancho sin voluntad con el modelo encima: pone la física, los golpes y el
 * asiento, y el servidor lo mueve con las teclas del que está sentado. No es un caballo porque, con el modelo de
 * BetterModel puesto, el cliente no lo deja manejar.
 */
final class WheelchairRuntime {

    /** Clave que todos los módulos usan para no tocar las entidades de los demás. */
    private static final String CUSTOM_ENTITY_KEY = "custom_entity";
    /** Con esta escala el punto donde se sienta el jugador coincide con el asiento del modelo. */
    private static final double BODY_SCALE = 0.831;
    /** Con menos de un corazón entero el cliente no dibuja vida de montura, y se sigue viendo la comida. */
    private static final double NO_HEARTS = 1.0;
    /** Sube un bloque sin saltar, como un caballo. */
    private static final double STEP_HEIGHT = 1.0;
    private static final double MAX_MOVE = 8.0;
    private static final double BODY_WIDTH = 0.7;
    private static final double BODY_HEIGHT = 0.8;

    private final WheelchairItem item;
    private final WheelchairSettings settings;
    private final WheelchairModels models;
    private final WheelchairHits hits = new WheelchairHits();
    /** Las sillas con alguien sentado y dónde estaban en el tick anterior. */
    private final Map<Pig, Vector> driven = new HashMap<>();
    private final NamespacedKey chairKey;
    private final NamespacedKey customEntityKey;

    WheelchairRuntime(Plugin plugin, WheelchairItem item, WheelchairSettings settings, WheelchairModels models) {
        this.item = item;
        this.settings = settings;
        this.models = models;
        this.chairKey = new NamespacedKey(plugin, WheelchairItem.ID);
        this.customEntityKey = new NamespacedKey(plugin, CUSTOM_ENTITY_KEY);
    }

    boolean isChair(Entity entity) {
        return entity instanceof Pig && entity.getPersistentDataContainer().has(chairKey, PersistentDataType.BYTE);
    }

    boolean isItem(ItemStack stack) {
        return item.matches(stack);
    }

    /** Coloca una silla si entra. No descuenta el ítem. */
    boolean place(Location at) {
        World world = at.getWorld();
        double half = BODY_WIDTH / 2.0;
        BoundingBox body = new BoundingBox(at.getX() - half, at.getY() + 0.01, at.getZ() - half,
            at.getX() + half, at.getY() + BODY_HEIGHT, at.getZ() + half);
        if (world.hasCollisionsIn(body) || !world.getNearbyEntities(body, this::isChair).isEmpty()) {
            return false;
        }
        Pig chair = world.spawn(at, Pig.class, this::setUp);
        if (!chair.isValid()) {
            return false;
        }
        world.playSound(at, Sound.BLOCK_METAL_PLACE, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        return true;
    }

    private void setUp(Pig chair) {
        chair.getPersistentDataContainer().set(chairKey, PersistentDataType.BYTE, (byte) 1);
        chair.getPersistentDataContainer().set(customEntityKey, PersistentDataType.STRING, WheelchairItem.ID);
        chair.customName(Component.text("Silla de Ruedas"));
        chair.setCustomNameVisible(false);
        chair.setPersistent(true);
        chair.setRemoveWhenFarAway(false);
        chair.setAdult();
        chair.setBreed(false);
        chair.setSilent(true);
        chair.setCanPickupItems(false);
        prepare(chair);
    }

    private void prepare(Pig chair) {
        // sin objetivos propios no camina sola ni sigue zanahorias, pero la física anda igual
        chair.setAware(false);
        // cada golpe cuenta, como en un bote: sin el respiro que tienen los animales entre uno y otro
        chair.setMaximumNoDamageTicks(0);
        setBase(chair, Attribute.SCALE, BODY_SCALE);
        setBase(chair, Attribute.STEP_HEIGHT, STEP_HEIGHT);
        setBase(chair, Attribute.MAX_HEALTH, NO_HEARTS);
        chair.setHealth(NO_HEARTS);
    }

    private static void setBase(LivingEntity entity, Attribute attribute, double value) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    /** Una silla que se acaba de cargar (o que ya estaba al recargar el plugin). */
    void track(Entity entity) {
        if (isChair(entity) && entity.isValid()) {
            prepare((Pig) entity);
            models.attach(entity);
            if (!riders(entity).isEmpty()) {
                driven.put((Pig) entity, entity.getLocation().toVector());
            }
        }
    }

    void trackLoaded() {
        for (World world : Bukkit.getWorlds()) {
            world.getEntitiesByClass(Pig.class).forEach(this::track);
        }
    }

    void forget(Entity chair) {
        hits.forget(chair.getUniqueId());
        driven.remove(chair);
    }

    void mount(Entity chair, Player player) {
        if (chair.isEmpty() && chair.addPassenger(player)) {
            WheelchairSkins.preload(player);
            driven.put((Pig) chair, chair.getLocation().toVector());
        }
    }

    /** Un tick de todas las sillas con alguien sentado. */
    void tick() {
        models.tick();
        driven.keySet().removeIf(chair -> !chair.isValid() || riders(chair).isEmpty());
        driven.replaceAll((chair, previous) -> drive(chair, riders(chair).getFirst(), previous));
    }

    /** @return dónde está ahora */
    private Vector drive(Pig chair, Player rider, Vector previous) {
        Vector position = chair.getLocation().toVector();
        // lo que avanzó de verdad: la velocidad de la entidad ya viene frenada por la fricción del piso
        Vector moved = position.clone().subtract(previous).setY(chair.getVelocity().getY());
        if (moved.lengthSquared() > MAX_MOVE * MAX_MOVE) {
            moved = chair.getVelocity(); // la teletransportaron
        }
        Input input = rider.getCurrentInput();
        float yaw = rider.getYaw();
        chair.setRotation(yaw, 0.0F);
        chair.setBodyYaw(yaw);
        Vector velocity = WheelchairDrive.steer(moved, yaw,
            axis(input.isForward(), input.isBackward()), axis(input.isLeft(), input.isRight()),
            settings.speed(), chair.isOnGround());
        boolean jumping = input.isJump() && chair.isOnGround();
        if (jumping) {
            velocity.setY(settings.jumpStrength());
        }
        chair.setVelocity(velocity);
        if (jumping) {
            jump(chair, rider);
        }
        return position;
    }

    private static int axis(boolean positive, boolean negative) {
        return (positive ? 1 : 0) - (negative ? 1 : 0);
    }

    private void jump(Entity chair, Player rider) {
        models.backflip(chair, rider, WheelchairJump.animationSpeed(settings.jumpStrength()));
        chair.getWorld().playSound(chair.getLocation(), Sound.ENTITY_SLIME_JUMP, SoundCategory.NEUTRAL, 1.0F, 1.0F);
    }

    void dismounted(Entity rider) {
        models.restoreRider(rider.getUniqueId());
    }

    /** Un golpe. En creativo se rompe de una y no deja nada, como un bote. */
    void hit(Entity chair, double damage, boolean creative) {
        boolean broken = hits.hit(chair.getUniqueId(), damage, Bukkit.getCurrentTick());
        if (creative || broken) {
            breakChair(chair, !creative);
            return;
        }
        models.hurt(chair);
        chair.getWorld().playSound(chair.getLocation(), Sound.BLOCK_METAL_HIT, SoundCategory.NEUTRAL, 1.0F, 0.9F);
    }

    private void breakChair(Entity chair, boolean drop) {
        World world = chair.getWorld();
        Location at = chair.getLocation();
        riders(chair).forEach(this::dismounted);
        chair.eject();
        chair.remove();
        world.playSound(at, Sound.BLOCK_METAL_BREAK, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        world.spawnParticle(Particle.BLOCK, at.clone().add(0.0, 0.5, 0.0), 24, 0.3, 0.3, 0.3,
            Material.IRON_BLOCK.createBlockData());
        if (drop) {
            world.dropItemNaturally(at, item.createItemStack(1));
        }
    }

    private static List<Player> riders(Entity chair) {
        return chair.getPassengers().stream()
            .filter(Player.class::isInstance)
            .map(Player.class::cast)
            .toList();
    }

    void shutdown() {
        driven.clear();
        models.restoreRiders();
        for (World world : Bukkit.getWorlds()) {
            world.getEntitiesByClass(Pig.class).stream().filter(this::isChair).forEach(models::detach);
        }
    }
}
