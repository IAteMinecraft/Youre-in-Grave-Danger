package net.IAteMinecraft.yigd.mixin;

import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.data.DeathInfoManager;
import net.IAteMinecraft.yigd.data.GraveStatus;
import net.IAteMinecraft.yigd.util.GraveCompassHelper;
import net.minecraft.entity.Entity;
import net.minecraft.item.CompassItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(CompassItem.class)
public class CompassItemMixin {
    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void onInventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        if (world.isClient()) return;

        // This mixin is to make the grave compass disappear when the grave is broken (or redirect to the closest grave)
        if (!YigdConfig.getConfig().extraFeatures.graveCompass.deleteWhenUnlinked) return;
        NbtCompound itemNbt = stack.getNbt();
        if (itemNbt == null) return;

        if (world.getTime() % 200 == 0) {
            GraveCompassHelper.updateClosestNbt(world.getRegistryKey(), entity.getBlockPos(), entity.getUuid(), stack);
        }

        if (!itemNbt.contains("linked_grave")) return;

        UUID graveId = itemNbt.getUuid("linked_grave");
        DeathInfoManager.INSTANCE.getGrave(graveId).ifPresent(grave -> {
            if (grave.getStatus() != GraveStatus.UNCLAIMED) {
                stack.setCount(0);
            }
        });
    }
}
