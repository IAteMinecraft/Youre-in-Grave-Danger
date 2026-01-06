package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.IAteMinecraft.yigd.block.entity.GraveBlockEntity;

import net.minecraft.client.network.ClientPlayerEntity;

public interface RenderGlowingGraveEvent {
    Event<RenderGlowingGraveEvent> EVENT = EventFactory.of(events -> (be, player) -> {
        boolean allow = false;
        for (RenderGlowingGraveEvent event : events) {
            allow = allow || event.canRenderOutline(be, player);
        }
        return allow;
    });

    boolean canRenderOutline(GraveBlockEntity be, ClientPlayerEntity player);
}
