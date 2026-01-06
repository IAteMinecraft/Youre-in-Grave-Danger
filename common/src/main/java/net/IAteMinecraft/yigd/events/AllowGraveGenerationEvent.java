package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.IAteMinecraft.yigd.components.GraveComponent;
import net.IAteMinecraft.yigd.data.DeathContext;

public interface AllowGraveGenerationEvent {
    Event<AllowGraveGenerationEvent> EVENT = EventFactory.of(allowGraveGenerationEvents -> (context, grave) -> {
        boolean allow = true;
        for (AllowGraveGenerationEvent event : allowGraveGenerationEvents) {
            allow = allow && event.allowGeneration(context, grave);
        }
        return allow;
    });

    /**
     * Determines weather or not the grave should generate based on conditions when
     * player has just died. Filters are not yet applied here.
     * @param context Context to how the player died. Used to filter out some death causes if
     *                mod is configured to.
     * @param grave The grave component that would generate the grave
     * @return Weather or not the grave should generate. If true, grave contents are
     * instead dropped.
     */
    boolean allowGeneration(DeathContext context, GraveComponent grave);
}
