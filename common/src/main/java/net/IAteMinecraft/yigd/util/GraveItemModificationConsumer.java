package net.IAteMinecraft.yigd.util;

import net.IAteMinecraft.yigd.data.GraveItem;
import net.minecraft.item.ItemStack;

@FunctionalInterface
public interface GraveItemModificationConsumer {
    void accept(ItemStack stack, int slot, GraveItem graveItem);
}
