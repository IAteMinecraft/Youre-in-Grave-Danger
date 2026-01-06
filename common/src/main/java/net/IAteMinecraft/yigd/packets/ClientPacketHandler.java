package net.IAteMinecraft.yigd.packets;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.IAteMinecraft.yigd.client.gui.GraveOverviewGui;
import net.IAteMinecraft.yigd.client.gui.GraveSelectionGui;
import net.IAteMinecraft.yigd.client.gui.PlayerSelectionGui;
import net.IAteMinecraft.yigd.client.gui.screens.GraveOverviewScreen;
import net.IAteMinecraft.yigd.client.gui.screens.GraveSelectionScreen;
import net.IAteMinecraft.yigd.client.gui.screens.PlayerSelectionScreen;
import net.IAteMinecraft.yigd.client.render.GraveBlockEntityRenderer;
import net.IAteMinecraft.yigd.components.GraveComponent;
import net.IAteMinecraft.yigd.config.YigdConfig;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClientPacketHandler {
    public static void registerReceivers() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_OVERVIEW_S2C, (buf, context) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            NbtCompound componentNbt = buf.readNbt();
            if (componentNbt == null) return;

            boolean canRestore = buf.readBoolean();
            boolean canRob = buf.readBoolean();
            boolean canDelete = buf.readBoolean();
            boolean canUnlock = buf.readBoolean();
            boolean obtainableKeys = buf.readBoolean();
            boolean obtainableCompass = buf.readBoolean();

            GraveComponent component = GraveComponent.fromNbt(componentNbt, null);

            // Set screen on client thread
            client.execute(() -> client.setScreen(new GraveOverviewScreen(new GraveOverviewGui(component,
                    client.currentScreen, canRestore, canRob, canDelete, canUnlock, obtainableKeys, obtainableCompass))));
        });

        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_SELECTION_S2C, (buf, context) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            int size = buf.readInt();
            List<LightGraveData> data = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                NbtCompound nbtData = buf.readNbt();
                if (nbtData == null) continue;

                data.add(LightGraveData.fromNbt(nbtData));
            }

            GameProfile profile = buf.readGameProfile();

            client.execute(() -> client.setScreen(new GraveSelectionScreen(new GraveSelectionGui(data, profile, client.currentScreen))));
        });

        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.PLAYER_SELECTION_S2C, (buf, context) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            int size = buf.readInt();
            List<LightPlayerData> data = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                NbtCompound nbtData = buf.readNbt();
                if (nbtData == null) continue;

                data.add(LightPlayerData.fromNbt(nbtData));
            }

            client.execute(() -> client.setScreen(new PlayerSelectionScreen(new PlayerSelectionGui(data, client.currentScreen))));
        });

        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.CONFIG_SYNC_S2C, (buf, context) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            boolean breakableGraves = buf.readBoolean();
            boolean glowingGraves = buf.readBoolean();
            int glowingMaxDistance = buf.readInt();
            double deathSightRange = buf.readDouble();

            YigdConfig.getConfig().graveConfig.retrieveMethods.onBreak = breakableGraves;
            GraveBlockEntityRenderer.syncedGlowing = glowingGraves;
            GraveBlockEntityRenderer.syncedGlowingMaxDistance = glowingMaxDistance;
            GraveBlockEntityRenderer.syncedDeathSightDistance = deathSightRange;
        });
    }

    public static void sendRestoreGraveRequestPacket(UUID graveId, boolean itemsInGrave, boolean itemsDeleted, boolean itemsKept, boolean itemsDropped) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeUuid(graveId);
        buf.writeBoolean(itemsInGrave);
        buf.writeBoolean(itemsDeleted);
        buf.writeBoolean(itemsKept);
        buf.writeBoolean(itemsDropped);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_RESTORE_C2S, buf);
    }
    public static void sendRobGraveRequestPacket(UUID graveId, boolean itemsInGrave, boolean itemsDeleted, boolean itemsKept, boolean itemsDropped) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeUuid(graveId);
        buf.writeBoolean(itemsInGrave);
        buf.writeBoolean(itemsDeleted);
        buf.writeBoolean(itemsKept);
        buf.writeBoolean(itemsDropped);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_ROBBING_C2S, buf);
    }
    public static void sendDeleteGraveRequestPacket(UUID graveId) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeUuid(graveId);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_DELETE_C2S, buf);
    }
    public static void sendGraveLockRequestPacket(UUID graveId, boolean locked) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeUuid(graveId);
        buf.writeBoolean(locked);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_LOCKING_C2S, buf);
    }
    public static void sendObtainKeysRequestPacket(UUID graveId) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeUuid(graveId);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_OBTAIN_KEYS_C2S, buf);
    }
    public static void sendObtainCompassRequestPacket(UUID graveId) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeUuid(graveId);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_OBTAIN_COMPASS_C2S, buf);
    }
    public static void sendGraveOverviewRequest(UUID graveId) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeUuid(graveId);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_OVERVIEW_REQUEST_C2S, buf);
    }
    public static void sendGraveSelectionRequest(GameProfile profile) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeGameProfile(profile);
        NetworkManager.sendToServer(PacketIdentifiers.GRAVE_SELECT_REQUEST_C2S, buf);
    }
    public static void sendConfigUpdate(YigdConfig config) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeEnumConstant(config.graveConfig.claimPriority);
        buf.writeEnumConstant(config.graveConfig.graveRobbing.robPriority);

        NetworkManager.sendToServer(PacketIdentifiers.CONFIG_UPDATE_C2S, buf);
    }
}
