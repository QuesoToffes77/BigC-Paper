package dev.linqfy.bigCasares.modules.mutango;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** In the inventory the boots show their flat icon; in the hand, on the ground and in frames, the 3D model. */
class MutangoBootsIconTest {

    private static final Path ASSETS = Path.of("resourcepack/java/assets/mutango");

    @Test
    void theInventoryShowsTheFlatIconAndEverythingElseTheModel() throws IOException {
        JsonObject model = json(ASSETS.resolve("items/botas_neguechen.json")).getAsJsonObject("model");
        assertEquals("minecraft:display_context", model.get("property").getAsString());
        JsonObject gui = model.getAsJsonArray("cases").get(0).getAsJsonObject();
        assertEquals("gui", gui.get("when").getAsString());
        assertEquals("mutango:item/botas_neguechen_icono", gui.getAsJsonObject("model").get("model").getAsString());
        assertEquals("mutango:item/botas_neguechen", model.getAsJsonObject("fallback").get("model").getAsString());
    }

    @Test
    void theIconUsesTheFlatTexture() throws IOException {
        JsonObject icon = json(ASSETS.resolve("models/item/botas_neguechen_icono.json"));
        assertEquals("mutango:item/botas_neguechen", icon.getAsJsonObject("textures").get("layer0").getAsString());
        assertTrue(Files.isRegularFile(ASSETS.resolve("textures/item/botas_neguechen.png")));
        assertTrue(Files.isRegularFile(ASSETS.resolve("models/item/botas_neguechen.json")), "el modelo 3D sigue");
    }

    private static JsonObject json(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
}
