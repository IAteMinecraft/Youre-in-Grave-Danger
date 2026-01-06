package net.IAteMinecraft.yigd.packets;

import dev.architectury.networking.NetworkManager;

import io.netty.buffer.Unpooled;
import net.IAteMinecraft.yigd.Yigd;
import net.IAteMinecraft.yigd.components.GraveComponent;
import net.IAteMinecraft.yigd.config.ClaimPriority;
import net.IAteMinecraft.yigd.config.CommandConfig;
import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.data.DeathInfoManager;
import net.IAteMinecraft.yigd.data.GraveStatus;
import net.IAteMinecraft.yigd.util.GraveCompassHelper;

import com.mojang.authlib.GameProfile;

//import me.lucko.fabric.api.permissions.v0.Permissions;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ServerPacketHandler {
    public static void registerReceivers() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_RESTORE_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!player.hasPermissionLevel(config.commandConfig.restorePermissionLevel)) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            UUID graveId = buf.readUuid();
            boolean itemsInGrave = buf.readBoolean();
            boolean itemsDeleted = buf.readBoolean();
            boolean itemsKept = buf.readBoolean();
            boolean itemsDropped = buf.readBoolean();

            server.execute(() -> {
                Optional<GraveComponent> maybeComponent = DeathInfoManager.INSTANCE.getGrave(graveId);
                maybeComponent.ifPresentOrElse(component -> {
                    GameProfile owner = component.getOwner();
                    ServerPlayerEntity restoringPlayer = server.getPlayerManager().getPlayer(owner.getId());
                    if (restoringPlayer == null) {
                        player.sendMessage(Text.translatable("text.yigd.command.restore.fail.offline_player"));
                        return;
                    }

                    component.applyToPlayer(restoringPlayer, restoringPlayer.getServerWorld(), restoringPlayer.getPos(), true, dropRule -> switch (dropRule) {
                        case KEEP -> itemsKept;
                        case DESTROY -> itemsDeleted;
                        case DROP -> itemsDropped;
                        case PUT_IN_GRAVE -> itemsInGrave;
                    });
                    if (itemsInGrave) {
                        component.setStatus(GraveStatus.CLAIMED);

                        component.removeGraveBlock();
                    }

                    player.sendMessage(Text.translatable("text.yigd.command.restore.success"));
                }, () -> player.sendMessage(Text.translatable("text.yigd.command.restore.fail")));
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_ROBBING_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!player.hasPermissionLevel(config.commandConfig.robPermissionLevel)) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            UUID graveId = buf.readUuid();
            boolean itemsInGrave = buf.readBoolean();
            boolean itemsDeleted = buf.readBoolean();
            boolean itemsKept = buf.readBoolean();
            boolean itemsDropped = buf.readBoolean();

            server.execute(() -> {
                Optional<GraveComponent> maybeComponent = DeathInfoManager.INSTANCE.getGrave(graveId);
                maybeComponent.ifPresentOrElse(component -> {
                    component.applyToPlayer((ServerPlayerEntity) player, player.getCommandSource().getWorld(), player.getPos(), false, dropRule -> switch (dropRule) {
                        case KEEP -> itemsKept;
                        case DESTROY -> itemsDeleted;
                        case DROP -> itemsDropped;
                        case PUT_IN_GRAVE -> itemsInGrave;
                    });

                    if (itemsInGrave) {
                        component.setStatus(GraveStatus.CLAIMED);

                        component.removeGraveBlock();
                    }

                    player.sendMessage(Text.translatable("text.yigd.command.rob.success"));
                }, () -> player.sendMessage(Text.translatable("text.yigd.command.rob.fail")));
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_DELETE_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!player.hasPermissionLevel(config.commandConfig.deletePermissionLevel)) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            UUID graveId = buf.readUuid();

            server.execute(() -> {
                ActionResult deleted = DeathInfoManager.INSTANCE.delete(graveId);
                DeathInfoManager.INSTANCE.markDirty();

                String translatable = switch (deleted) {
                    case SUCCESS -> "text.yigd.command.delete.success";
                    case PASS -> "text.yigd.command.delete.pass";
                    case FAIL -> "text.yigd.command.delete.fail";
                    default -> "If you see this, congratulations. You've broken YIGD";
                };
                player.sendMessage(Text.translatable(translatable));
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_LOCKING_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!player.hasPermissionLevel(config.commandConfig.unlockPermissionLevel)) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            UUID graveId = buf.readUuid();

            boolean lockState = buf.readBoolean();
            server.execute(() -> {
                Optional<GraveComponent> component = DeathInfoManager.INSTANCE.getGrave(graveId);
                component.ifPresentOrElse(grave -> grave.setLocked(lockState),
                        () -> player.sendMessage(Text.translatable("text.yigd.command.lock.fail")));
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_OBTAIN_KEYS_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!config.extraFeatures.graveKeys.enabled || !config.extraFeatures.graveKeys.obtainableFromGui) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            UUID graveId = buf.readUuid();
            server.execute(() -> {
                Optional<GraveComponent> component = DeathInfoManager.INSTANCE.getGrave(graveId);
                component.ifPresentOrElse(grave -> {
                    ItemStack key = new ItemStack(Yigd.GRAVE_KEY_ITEM);
                    Yigd.GRAVE_KEY_ITEM.bindStackToGrave(graveId, grave.getOwner(), key);
                    player.giveItemStack(key);
                }, () -> player.sendMessage(Text.translatable("text.yigd.command.obtain_key.fail")));
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_OBTAIN_COMPASS_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!config.extraFeatures.graveCompass.cloneRecoveryCompassWithGUI) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            UUID graveId = buf.readUuid();
            server.execute(() -> {
                Optional<GraveComponent> component = DeathInfoManager.INSTANCE.getGrave(graveId);
                component.ifPresentOrElse(grave -> GraveCompassHelper.giveCompass((ServerPlayerEntity) player, graveId, grave.getPos(), grave.getWorldRegistryKey()),
                        () -> player.sendMessage(Text.translatable("text.yigd.command.obtain_compass.fail")));
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_OVERVIEW_REQUEST_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!player.hasPermissionLevel(config.commandConfig.viewSelfPermissionLevel)) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            UUID graveId = buf.readUuid();
            Optional<GraveComponent> component = DeathInfoManager.INSTANCE.getGrave(graveId);
            component.ifPresentOrElse(grave -> sendGraveOverviewPacket((ServerPlayerEntity) player, grave),
                    () -> player.sendMessage(Text.translatable("text.yigd.command.view_self.fail")));
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.GRAVE_SELECT_REQUEST_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            YigdConfig config = YigdConfig.getConfig();
            if (!player.hasPermissionLevel(config.commandConfig.viewUserPermissionLevel)) {
                player.sendMessage(Text.translatable("text.yigd.command.permission_fail"));
                return;
            }

            GameProfile profile = buf.readGameProfile();
            List<GraveComponent> components = DeathInfoManager.INSTANCE.getBackupData(profile);

            List<LightGraveData> lightGraveData = new ArrayList<>();
            for (GraveComponent component : components) {
                lightGraveData.add(component.toLightData());
            }

            sendGraveSelectionPacket((ServerPlayerEntity) player, profile, lightGraveData);
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, PacketIdentifiers.CONFIG_UPDATE_C2S, (buf, context) -> {
            PlayerEntity player = context.getPlayer();
            MinecraftServer server = player.getServer();

            ClaimPriority claimPriority = buf.readEnumConstant(ClaimPriority.class);
            ClaimPriority robPriority = buf.readEnumConstant(ClaimPriority.class);

            UUID playerId = player.getUuid();
            Yigd.CLAIM_PRIORITIES.put(playerId, claimPriority);
            Yigd.ROB_PRIORITIES.put(playerId, robPriority);

            Yigd.LOGGER.info("Priority overwritten for player {}. Claiming: {} / Robbing: {}", player.getGameProfile().getName(), claimPriority.name(), robPriority.name());
        });
    }

    public static void sendGraveOverviewPacket(ServerPlayerEntity player, GraveComponent component) {
        YigdConfig config = YigdConfig.getConfig();
        CommandConfig commandConfig = YigdConfig.getConfig().commandConfig;
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeNbt(component.toNbt());
        buf.writeBoolean(player.hasPermissionLevel(commandConfig.restorePermissionLevel));
        buf.writeBoolean(player.hasPermissionLevel(commandConfig.robPermissionLevel));
        buf.writeBoolean(player.hasPermissionLevel(commandConfig.deletePermissionLevel));
        buf.writeBoolean(player.hasPermissionLevel(commandConfig.unlockPermissionLevel));

        buf.writeBoolean(config.extraFeatures.graveKeys.enabled && config.extraFeatures.graveKeys.obtainableFromGui);
        buf.writeBoolean(config.extraFeatures.graveCompass.cloneRecoveryCompassWithGUI && player.getInventory().count(Items.RECOVERY_COMPASS) > 0);

        NetworkManager.sendToPlayer(player, PacketIdentifiers.GRAVE_OVERVIEW_S2C, buf);
    }

    public static void sendGraveSelectionPacket(ServerPlayerEntity player, GameProfile ofUser, List<LightGraveData> data) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeInt(data.size());

        for (LightGraveData grave : data) {
            buf.writeNbt(grave.toNbt());
        }
        buf.writeGameProfile(ofUser);

        NetworkManager.sendToPlayer(player, PacketIdentifiers.GRAVE_SELECTION_S2C, buf);
    }

    public static void sendPlayerSelectionPacket(ServerPlayerEntity player, List<LightPlayerData> data) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeInt(data.size());

        for (LightPlayerData playerData : data) {
            buf.writeNbt(playerData.toNbt());
        }

        NetworkManager.sendToPlayer(player, PacketIdentifiers.PLAYER_SELECTION_S2C, buf);
    }

    public static void sendConfigSyncPacket(ServerPlayerEntity player) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        YigdConfig config = YigdConfig.getConfig();
        buf.writeBoolean(config.graveConfig.retrieveMethods.onBreak);
        buf.writeBoolean(config.graveRendering.useGlowingEffect);
        buf.writeInt(config.graveRendering.glowingDistance);
        buf.writeDouble(config.extraFeatures.deathSightEnchant.range);

        NetworkManager.sendToPlayer(player, PacketIdentifiers.CONFIG_SYNC_S2C, buf);
    }
}
