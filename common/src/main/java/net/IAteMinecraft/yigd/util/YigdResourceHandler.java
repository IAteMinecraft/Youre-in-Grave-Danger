package net.IAteMinecraft.yigd.util;

import dev.architectury.registry.ReloadListenerRegistry;
import net.IAteMinecraft.yigd.Yigd;
import net.IAteMinecraft.yigd.block.GraveBlock;
import net.IAteMinecraft.yigd.client.render.GraveBlockEntityRenderer;
import net.IAteMinecraft.yigd.components.GraveComponent;
import net.IAteMinecraft.yigd.data.GraveyardData;

import com.google.gson.*;

import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3i;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

public class YigdResourceHandler {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Identifier.class, (JsonDeserializer<Identifier>) (elem, type, context) -> new Identifier(elem.getAsString()))
            .registerTypeAdapter(Vec3i.class, (JsonDeserializer<Vec3i>) (elem, type, context) -> new Vec3i(
                    elem.getAsJsonArray().get(0).getAsInt(),
                    elem.getAsJsonArray().get(1).getAsInt(),
                    elem.getAsJsonArray().get(2).getAsInt()))
            .create();

    public static void init() {
        ReloadListenerRegistry.register(ResourceType.CLIENT_RESOURCES, new GraveResourceLoader());
        ReloadListenerRegistry.register(ResourceType.SERVER_DATA, new GraveServerModelLoader());
        ReloadListenerRegistry.register(ResourceType.SERVER_DATA, new GraveyardDataLoader());
        ReloadListenerRegistry.register(ResourceType.SERVER_DATA, new GraveAreaOverrideLoader());
    }

    private static class GraveResourceLoader implements SynchronousResourceReloader {
        @Override
        public String getName() {
            return new Identifier(Yigd.MOD_ID, "custom_grave_model").toString();
        }

        @Override
        public void reload(ResourceManager manager) {
            Identifier resourceLocation = new Identifier(Yigd.MOD_ID, "models/block/grave.json");
            List<Resource> resources = manager.getAllResources(resourceLocation);

            for (Resource resource : resources) {
                try (InputStream is = resource.getInputStream()) {
                    Yigd.LOGGER.info("Reloading grave model (client)");
                    JsonObject resourceJson = (JsonObject) JsonParser.parseReader(new InputStreamReader(is));
                    GraveBlockEntityRenderer.reloadModelFromJson(resourceJson);
                    GraveBlock.reloadShapeFromJson(resourceJson);

                    Yigd.LOGGER.info("Grave model and shape reload successful (client)");
                }
                catch (IOException | ClassCastException | NullPointerException e) {
                    Yigd.LOGGER.error("Could not load resource `%s` from resource pack `%s`".formatted(resourceLocation, resource.getResourcePackName()), e);
                }
            }
        }
    }

    private static class GraveServerModelLoader implements SynchronousResourceReloader {
        @Override
        public String getName() {
            return new Identifier(Yigd.MOD_ID, "custom_server_grave_shape").toString();
        }

        @Override
        public void reload(ResourceManager manager) {
            Identifier resourceLocation = new Identifier(Yigd.MOD_ID, "custom/grave_shape.json");
            List<Resource> resources = manager.getAllResources(resourceLocation);

            for (Resource resource : resources) {
                try (InputStream is = resource.getInputStream()) {
                    Yigd.LOGGER.info("Reloading grave shape (server)");
                    JsonObject resourceJson = (JsonObject) JsonParser.parseReader(new InputStreamReader(is));
                    GraveBlock.reloadShapeFromJson(resourceJson);

                    Yigd.LOGGER.info("Grave model and shape reload successful (server)");
                }
                catch (IOException | ClassCastException | NullPointerException e) {
                    Yigd.LOGGER.error("Could not load resource `%s` from datapack `%s`".formatted(resourceLocation, resource.getResourcePackName()), e);
                }
            }
        }
    }
    private static class GraveyardDataLoader implements SynchronousResourceReloader {
        @Override
        public String getName() {
            return new Identifier(Yigd.MOD_ID, "graveyard").toString();
        }

        @Override
        public void reload(ResourceManager manager) {
            Identifier resourceLocation = new Identifier(Yigd.MOD_ID, "custom/graveyard.json");
            List<Resource> resources = manager.getAllResources(resourceLocation);

            for (Resource resource : resources) {
                try (InputStream is = resource.getInputStream()) {
                    Yigd.LOGGER.info("Reloading YIGD graveyard data (server)");
                    GraveComponent.graveyardData = GSON.fromJson(new InputStreamReader(is), GraveyardData.class);
                    GraveComponent.graveyardData.handlePoint2Point();

                    Yigd.LOGGER.info("Graveyard data successfully reloaded (server)");
                }
                catch (IOException | ClassCastException | NullPointerException e) {
                    Yigd.LOGGER.error("Could not load resource `%s` from datapack `%s`".formatted(resourceLocation, resource.getResourcePackName()), e);
                }
            }
        }
    }
    private static class GraveAreaOverrideLoader implements SynchronousResourceReloader {
        @Override
        public String getName() {
            return new Identifier(Yigd.MOD_ID, "grave_area_override").toString();
        }

        @Override
        public void reload(ResourceManager manager) {
            Identifier resourceLocation = new Identifier(Yigd.MOD_ID, "custom/grave_areas.json");
            List<Resource> resources = manager.getAllResources(resourceLocation);

            for (Resource resource : resources) {
                try (InputStream is = resource.getInputStream()) {
                    Yigd.LOGGER.info("Reloading YIGD grave area overrides (server)");
                    GraveOverrideAreas.INSTANCE = GSON.fromJson(new InputStreamReader(is), GraveOverrideAreas.class);

                    Yigd.LOGGER.info("Grave area overrides successfully reloaded (server)");
                }
                catch (IOException | ClassCastException | NullPointerException e) {
                    Yigd.LOGGER.error("Could not load resource `%s` from datapack `%s`".formatted(resourceLocation, resource.getResourcePackName()), e);
                }
            }
        }
    }
}
