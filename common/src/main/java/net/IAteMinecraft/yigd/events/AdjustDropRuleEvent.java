package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.IAteMinecraft.yigd.components.InventoryComponent;
import net.IAteMinecraft.yigd.data.DeathContext;

public interface AdjustDropRuleEvent {
    Event<AdjustDropRuleEvent> EVENT = EventFactory.of(events -> (inventory, context) -> {
        for (AdjustDropRuleEvent event : events) {
            event.adjustDropRules(inventory, context);
        }
    });

    void adjustDropRules(InventoryComponent inventoryComponent, DeathContext context);
}
