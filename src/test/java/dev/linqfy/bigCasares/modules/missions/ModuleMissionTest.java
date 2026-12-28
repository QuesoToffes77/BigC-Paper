package dev.linqfy.bigCasares.modules.missions;

import dev.linqfy.bigCasares.modules.wheelchair.WheelchairModule;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleMissionTest {

    @Test
    void moduleEventMatchesOnlyItsOwnEventName() {
        MissionDefinition jars = definition(MissionType.MODULE_EVENT, Map.of("module", "caichet", "event", "caichet:jarra"));

        assertTrue(MissionModule.matchesModuleEvent(jars, "caichet:jarra"));
        assertTrue(MissionModule.matchesModuleEvent(jars, "CAICHET:JARRA"));
        assertFalse(MissionModule.matchesModuleEvent(jars, "caichet:botella"));
        assertFalse(MissionModule.matchesModuleEvent(jars, null));
    }

    @Test
    void moduleMissionsLeaveTheRotationWhileTheirModuleIsOff() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("modules.caichet.enabled", false);
        MissionDefinition owned = definition(MissionType.MODULE_EVENT, Map.of("module", "caichet", "event", "caichet:ojo"));
        MissionDefinition plain = definition(MissionType.PLACE_BLOCK_COUNT, Map.of());

        assertFalse(MissionModule.isModuleAvailable(config, owned));
        assertTrue(MissionModule.isModuleAvailable(config, plain));

        config.set("modules.caichet.enabled", true);
        assertTrue(MissionModule.isModuleAvailable(config, owned));
        assertEquals(List.of(owned, plain), MissionCatalog.of(List.of(owned, plain))
            .only(definition -> MissionModule.isModuleAvailable(config, definition)).all());
    }

    @Test
    void bundledConfigShipsFourDailyAndTwoWeeklyCaiChetMissions() throws Exception {
        YamlConfiguration config;
        try (Reader reader = new InputStreamReader(
            ModuleMissionTest.class.getResourceAsStream("/config.yml"), StandardCharsets.UTF_8)) {
            config = YamlConfiguration.loadConfiguration(reader);
        }
        List<MissionDefinition> caichet = new MissionCatalogLoader().load(config).all().stream()
            .filter(definition -> "caichet".equals(definition.params().get("module")))
            .toList();

        assertEquals(4, caichet.stream().filter(definition -> definition.scope() == MissionScope.DAILY).count());
        assertEquals(2, caichet.stream().filter(definition -> definition.scope() == MissionScope.WEEKLY).count());
        for (MissionDefinition definition : caichet) {
            assertEquals(MissionType.MODULE_EVENT, definition.type(), definition.id());
            Object target = definition.params().get("event");
            assertNotNull(target, definition.id());
            assertTrue(String.valueOf(target).startsWith("caichet:"), definition.id());
        }
    }

    @Test
    void bundledConfigShipsTheDailyWheelchairMission() throws Exception {
        YamlConfiguration config;
        try (Reader reader = new InputStreamReader(
            ModuleMissionTest.class.getResourceAsStream("/config.yml"), StandardCharsets.UTF_8)) {
            config = YamlConfiguration.loadConfiguration(reader);
        }
        MissionDefinition craft = new MissionCatalogLoader().load(config).all().stream()
            .filter(definition -> definition.id().equals("daily-wheelchair-craft")).findFirst().orElseThrow();

        assertEquals(MissionScope.DAILY, craft.scope());
        assertEquals(1, craft.goal());
        assertTrue(MissionModule.matchesModuleEvent(craft, WheelchairModule.CRAFT_EVENT));
        assertTrue(MissionModule.isModuleAvailable(config, craft));
        config.set("modules.wheelchair.enabled", false);
        assertFalse(MissionModule.isModuleAvailable(config, craft));
    }

    private static MissionDefinition definition(MissionType type, Map<String, Object> params) {
        return new MissionDefinition("test-" + type.name(), MissionScope.DAILY, "t", "d", type, 1, 1.0, 1, true, params);
    }
}
