package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;

import net.IAteMinecraft.yigd.data.DeathContext;
import net.IAteMinecraft.yigd.util.DropRule;
import net.IAteMinecraft.yigd.util.GraveOverrideAreas;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

public interface DropRuleEvent {
    Event<DropRuleEvent> EVENT = EventFactory.of(destroyItems -> (item, slot, context, modify) -> {
        for (DropRuleEvent event : destroyItems) {
            DropRule dropRule = event.getDropRule(item, slot, context, modify);
            if (dropRule != GraveOverrideAreas.INSTANCE.defaultDropRule) {
                return dropRule;
            }
        }
        return GraveOverrideAreas.INSTANCE.defaultDropRule;
    });

    DropRule getDropRule(ItemStack item, int slot, @Nullable DeathContext deathContext, boolean modify);
}
