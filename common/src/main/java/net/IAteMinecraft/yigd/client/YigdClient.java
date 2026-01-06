package net.IAteMinecraft.yigd.client;

import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;

import net.IAteMinecraft.yigd.Yigd;
import net.IAteMinecraft.yigd.client.render.GraveBlockEntityRenderer;
import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.events.YigdClientEventHandler;
import net.IAteMinecraft.yigd.packets.ClientPacketHandler;

public class YigdClient {
    static public void initClient() {
        BlockEntityRendererRegistry.register(Yigd.GRAVE_BLOCK_ENTITY, GraveBlockEntityRenderer::new);

        ClientPacketHandler.registerReceivers();
        YigdClientEventHandler.registerEventCallbacks();

        // There is no event handler for standard minecraft client events, so this is used here
        PlayerEvent.PLAYER_JOIN.register((player) -> ClientPacketHandler.sendConfigUpdate(YigdConfig.getConfig()));
    }
}