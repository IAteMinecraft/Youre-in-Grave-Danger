package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.IAteMinecraft.yigd.compat.InvModCompat;

import java.util.List;

public interface LoadModCompatEvent {
    Event<LoadModCompatEvent> EVENT = EventFactory.of(events -> mods -> {
        for (LoadModCompatEvent event : events) {
            event.onLoadModCompat(mods);
        }
    });

    void onLoadModCompat(List<InvModCompat<?>> modCompatList);
}
