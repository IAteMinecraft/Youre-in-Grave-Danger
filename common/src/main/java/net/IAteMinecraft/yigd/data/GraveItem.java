package net.IAteMinecraft.yigd.data;

import net.IAteMinecraft.yigd.util.DropRule;
import net.minecraft.item.ItemStack;

public class GraveItem {
    public ItemStack stack;
    public DropRule dropRule;

    public GraveItem(ItemStack stack, DropRule dropRule) {
        this.stack = stack;
        this.dropRule = dropRule;
    }

    public GraveItem copy() {
        return new GraveItem(this.stack.copy(), this.dropRule);
    }
}