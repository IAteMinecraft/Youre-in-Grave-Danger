package net.IAteMinecraft.yigd.events;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;

import net.IAteMinecraft.yigd.Yigd;
import net.IAteMinecraft.yigd.components.GraveComponent;
import net.IAteMinecraft.yigd.components.RespawnComponent;
import net.IAteMinecraft.yigd.config.GraveConfig;
import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.data.DeathInfoManager;
import net.IAteMinecraft.yigd.data.GraveStatus;
import net.IAteMinecraft.yigd.packets.ServerPacketHandler;

import com.mojang.authlib.GameProfile;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ServerEventHandler {
    public static void registerEvents() {
        LifecycleEvent.SERVER_STARTED.register(server -> {
            // Clear and load from new stored data
            DeathInfoManager.INSTANCE.clear();

            ServerWorld overworld = server.getOverworld();
            DeathInfoManager.INSTANCE = (DeathInfoManager) overworld.getPersistentStateManager().getOrCreate(nbt -> DeathInfoManager.fromNbt(nbt, server), DeathInfoManager::new, "yigd_data");
            DeathInfoManager.INSTANCE.markDirty();
        });

        PlayerEvent.PLAYER_CLONE.register((oldPlayer, newPlayer, alive) -> {
            if (alive) return;

            BeforeSoulboundEvent.EVENT.invoker().beforeSoulbound(oldPlayer, newPlayer);

            GameProfile newProfile = newPlayer.getGameProfile();
            Optional<RespawnComponent> respawnComponent = DeathInfoManager.INSTANCE.getRespawnComponent(newProfile);
            respawnComponent.ifPresent(component -> component.apply(newPlayer));

            if (YigdConfig.getConfig().graveConfig.informGraveLocation && respawnComponent.isPresent() && respawnComponent.get().wasGraveGenerated()) {
                List<GraveComponent> graves = new ArrayList<>(DeathInfoManager.INSTANCE.getBackupData(newProfile));
                graves.removeIf(grave -> grave.getStatus() != GraveStatus.UNCLAIMED);
                if (!graves.isEmpty()) {
                    GraveComponent latest = graves.get(graves.size() - 1);
                    BlockPos gravePos = latest.getPos();
                    newPlayer.sendMessage(Text.translatable("text.yigd.message.grave_location",
                            gravePos.getX(), gravePos.getY(), gravePos.getZ(),
                            latest.getWorldRegistryKey().getValue().toString()));
                }
            }
        });

        TickEvent.SERVER_POST.register(server -> {
            List<Runnable> tickFunctions = new ArrayList<>(Yigd.END_OF_TICK);
            Yigd.END_OF_TICK.clear();
            for (Runnable function : tickFunctions) {
                function.run();
            }
        });

        PlayerEvent.PLAYER_QUIT.register((player) -> {
            MinecraftServer server = player.getServer();
            YigdConfig config = YigdConfig.getConfig();
            if (!config.graveConfig.sellOutOfflinePeople) return;

            GameProfile loggedOffProfile = player.getGameProfile();
            List<GraveComponent> loggedOffGraves = DeathInfoManager.INSTANCE.getBackupData(loggedOffProfile);
            List<GraveComponent> loggedOffUnclaimed = new ArrayList<>(loggedOffGraves);
            loggedOffGraves.removeIf(c -> c.getStatus() == GraveStatus.UNCLAIMED);
            if (!loggedOffUnclaimed.isEmpty()) {
                GraveComponent component = loggedOffUnclaimed.get(0);
                BlockPos lastGravePos = component.getPos();
                server.sendMessage(Text.translatable("text.yigd.message.sellout_player",
                        loggedOffProfile.getName(), lastGravePos.getX(), lastGravePos.getY(), lastGravePos.getZ(),
                        component.getWorldRegistryKey().getValue().toString()));
            }
        });
        PlayerEvent.PLAYER_JOIN.register((player) -> {
            GraveConfig.GraveRobbing robConfig = YigdConfig.getConfig().graveConfig.graveRobbing;
            UUID joiningId = player.getUuid();

            ServerPacketHandler.sendConfigSyncPacket(player);

            if (!Yigd.NOT_NOTIFIED_ROBBERIES.containsKey(joiningId)) return;

            // Check if notifying when robbed is not required, since it has to be set to true for players to be added to NOT_NOTIFIED_ROBBERIES
            if (robConfig.tellWhoRobbed) {
                List<String> robbedBy = Yigd.NOT_NOTIFIED_ROBBERIES.remove(joiningId);
                for (String robber : robbedBy) {
                    player.sendMessage(Text.translatable("text.yigd.message.inform_robbery.with_details", robber));
                }
            } else {
                Yigd.NOT_NOTIFIED_ROBBERIES.remove(joiningId);
                player.sendMessage(Text.translatable("text.yigd.message.inform_robbery"));
            }
        });
    }
}
