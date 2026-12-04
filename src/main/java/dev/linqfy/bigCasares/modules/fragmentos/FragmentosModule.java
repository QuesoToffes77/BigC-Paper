package dev.linqfy.bigCasares.modules.fragmentos;

import dev.linqfy.bigCasares.BigCasares;
import dev.linqfy.bigCasares.module.PluginModule;
import dev.linqfy.bigCasares.module.runtime.BukkitRuntimeRegistrations;
import dev.linqfy.bigCasares.module.runtime.RuntimeRegistrationScope;
import dev.linqfy.bigCasares.modules.missions.MissionModule;
import dev.linqfy.bigCasares.modules.missions.MissionType;
import dev.linqfy.bigCasares.modules.model.BetterModelAssetInstaller;
import dev.linqfy.bigCasares.platform.ClientPlatform;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.function.Predicate;

/**
 * Entidades raras (Laburini Creeperini, Chancho Rayado, los pollos, el Peruano, el Boliviano, Buka, el Tío Jeffrey y Los Devs)
 * que al morir sueltan un fragmento; con nueve se arma la Pechera del Coleccionista.
 */
public final class FragmentosModule implements PluginModule {

    public static final String MODULE_ID = "fragmentos";
    /** Despues del arranque BetterModel todavia puede estar cargando: se reinstalan los modelos (como la lluvia acida). */
    private static final long DELAYED_MODEL_INSTALL_TICKS = 60L;

    private final BigCasares plugin;
    private RuntimeRegistrationScope compatibilityScope;

    public FragmentosModule(BigCasares plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return MODULE_ID;
    }

    @Override
    public void onEnable() {
        RuntimeRegistrationScope scope = new RuntimeRegistrationScope();
        compatibilityScope = scope;
        onEnable(scope);
    }

    @Override
    public void onEnable(RuntimeRegistrationScope scope) {
        if (plugin == null) {
            return;
        }
        FragmentSettings settings = FragmentSettings.load(plugin.getConfig());
        BukkitRuntimeRegistrations registrations = new BukkitRuntimeRegistrations(plugin, scope);
        BetterModelAssetInstaller.installFragmentModels(plugin);
        registrations.scheduleDelayed("fragmentos-model-reinstall",
            () -> BetterModelAssetInstaller.installFragmentModels(plugin), DELAYED_MODEL_INSTALL_TICKS);

        Predicate<UUID> javaClient = player -> plugin.resolvePlayerPlatform(player) != ClientPlatform.BEDROCK;
        FragmentModels models = new FragmentModels(javaClient, plugin.getLogger());
        FragmentRuntime runtime = new FragmentRuntime(plugin, settings, models);
        FragmentItems items = new FragmentItems(plugin);
        FragmentJumpscare jumpscare = new FragmentJumpscare(javaClient,
            player -> missionProgress(player, MissionType.LABURINI_JUMPSCARE));
        registrations.ownCleanup("fragmentos-runtime", runtime::shutdown);
        registrations.ownCleanup("fragmentos-jumpscare", jumpscare::shutdown);
        registrations.registerRecipe("fragmentos-pechera-recipe", items.recipeKey(), items.recipe());
        registrations.registerListener("fragmentos-listener",
            new FragmentListener(plugin, runtime, items, jumpscare,
                killer -> missionProgress(killer, MissionType.KILL_FRAGMENT_ENTITY), registrations::guard));
        registrations.scheduleRepeating("fragmentos-jumpscare-tick", jumpscare::tick,
            1L, 1L);
        PluginCommand command = plugin.getCommand("fragmentos");
        if (command != null) {
            FragmentCommand handler = new FragmentCommand(runtime, items);
            registrations.bindCommand("fragmentos-command", command, handler, handler);
        }
        // las que ya estaban cargadas (despues de recargar el plugin)
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                runtime.track(entity);
            }
        }
        registrations.scheduleRepeating("fragmentos-spawn", () -> runtime.spawnTick(Bukkit.getOnlinePlayers()),
            settings.spawnIntervalTicks(), settings.spawnIntervalTicks());
        registrations.scheduleRepeating("fragmentos-cleanup", runtime::cleanupTick,
            FragmentRuntime.CLEANUP_PERIOD_TICKS, FragmentRuntime.CLEANUP_PERIOD_TICKS);
    }

    /** Suma a las misiones que lo piden; si el modulo de misiones esta apagado no pasa nada. */
    private void missionProgress(Player player, MissionType type) {
        MissionModule missions = plugin.getMissionModule();
        if (missions != null && missions.isEnabled()) {
            missions.incrementWhere(player, type, definition -> true, 1);
        }
    }

    @Override
    public void onDisable() {
        RuntimeRegistrationScope scope = compatibilityScope;
        compatibilityScope = null;
        if (scope != null) {
            scope.close();
        }
    }
}
