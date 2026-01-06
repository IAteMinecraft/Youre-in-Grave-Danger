package net.IAteMinecraft.yigd.events;

import net.IAteMinecraft.yigd.Yigd;
import net.IAteMinecraft.yigd.client.render.GraveBlockEntityRenderer;
import net.IAteMinecraft.yigd.config.ExtraFeaturesConfig.DeathSightConfig;
import net.IAteMinecraft.yigd.config.YigdConfig;
import com.mojang.authlib.GameProfile;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class YigdClientEventHandler {
    public static void registerEventCallbacks() {
        RenderGlowingGraveEvent.EVENT.register((be, player) -> {
            YigdConfig config = YigdConfig.getConfig();

            if (!config.graveRendering.useGlowingEffect || !GraveBlockEntityRenderer.syncedGlowing) return false;

            GameProfile graveOwner = be.getGraveSkull();

            double distance = Integer.min(config.graveRendering.glowingDistance, GraveBlockEntityRenderer.syncedGlowingMaxDistance);
            boolean isOwner = graveOwner != null && graveOwner.equals(player.getGameProfile());
            DeathSightConfig deathSightConfig = config.extraFeatures.deathSightEnchant;
            if (deathSightConfig.enabled) {
                ItemStack headStack = player.getEquippedStack(EquipmentSlot.HEAD);
                if (!headStack.isEmpty() && EnchantmentHelper.get(headStack).containsKey(Yigd.DEATH_SIGHT_ENCHANTMENT)) {
                    distance = Double.min(deathSightConfig.range, GraveBlockEntityRenderer.syncedDeathSightDistance);

                    // This doesn't actually mean that the user is the grave owner, but that the graves should light up
                    isOwner = deathSightConfig.targets == DeathSightConfig.GraveTargets.ALL_GRAVES
                            || (graveOwner != null && deathSightConfig.targets == DeathSightConfig.GraveTargets.PLAYER_GRAVES);
                    // If targets are OWN_GRAVES, the owner is already correct
                }
            }

            boolean inRange = be.getPos().isWithinDistance(player.getPos(), distance);

            return isOwner && inRange;
        });
    }
}
