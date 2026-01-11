package net.IAteMinecraft.yigd.fabric.client;

import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import net.IAteMinecraft.yigd.Yigd;
import net.IAteMinecraft.yigd.client.YigdClient;
import net.IAteMinecraft.yigd.client.render.GraveBlockEntityRenderer;
import net.fabricmc.api.ClientModInitializer;

public final class YigdFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(Yigd._GRAVE_BLOCK_ENTITY.get(), GraveBlockEntityRenderer::new);

        // This entrypoint is suitable for setting up client-specific logic, such as rendering.
        YigdClient.initClient();
    }
}
