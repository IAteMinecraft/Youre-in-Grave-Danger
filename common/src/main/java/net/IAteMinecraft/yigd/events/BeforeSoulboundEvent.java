package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;

public interface BeforeSoulboundEvent {
    Event<BeforeSoulboundEvent> EVENT = EventFactory.of(events -> (oldPlayer, newPlayer) -> {
        for (BeforeSoulboundEvent event : events) {
            event.beforeSoulbound(oldPlayer, newPlayer);
        }
    });

    void beforeSoulbound(ServerPlayerEntity oldPlayer, ServerPlayerEntity newPlayer);
}
