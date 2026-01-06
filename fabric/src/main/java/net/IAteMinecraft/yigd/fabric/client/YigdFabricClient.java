package net.IAteMinecraft.yigd.fabric.client;

import net.IAteMinecraft.yigd.client.YigdClient;
import net.fabricmc.api.ClientModInitializer;

public final class YigdFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // This entrypoint is suitable for setting up client-specific logic, such as rendering.
        YigdClient.initClient();
    }
}
