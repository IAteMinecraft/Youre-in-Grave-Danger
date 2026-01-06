package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.IAteMinecraft.yigd.components.GraveComponent;

import net.minecraft.block.BlockState;

public interface AllowBlockUnderGraveGenerationEvent {
    Event<AllowBlockUnderGraveGenerationEvent> EVENT = EventFactory.of(events -> (grave, currentUnder) -> {
        boolean allow = true;
        for (AllowBlockUnderGraveGenerationEvent event : events) {
            allow = allow && event.allowBlockGeneration(grave, currentUnder);
        }

        return allow;
    });

    boolean allowBlockGeneration(GraveComponent grave, BlockState currentUnder);
}
