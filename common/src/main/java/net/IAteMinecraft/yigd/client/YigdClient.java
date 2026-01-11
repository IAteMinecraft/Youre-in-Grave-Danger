package net.IAteMinecraft.yigd.client;

import dev.architectury.event.events.common.PlayerEvent;

import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.events.YigdClientEventHandler;
import net.IAteMinecraft.yigd.packets.ClientPacketHandler;

public class YigdClient {
    static public void initClient() {
        //Don't do here as platform-agnostic methods have not been implemented
        //BlockEntityRendererRegistry.register(Yigd.GRAVE_BLOCK_ENTITY, GraveBlockEntityRenderer::new);

        ClientPacketHandler.registerReceivers();
        YigdClientEventHandler.registerEventCallbacks();

        // There is no event handler for standard minecraft client events, so this is used here
        // Use respawn, because PLAYER_JOIN gets fired too early
        PlayerEvent.PLAYER_RESPAWN.register((player, conqueredEnd) -> ClientPacketHandler.sendConfigUpdate(YigdConfig.getConfig()));
    }
}