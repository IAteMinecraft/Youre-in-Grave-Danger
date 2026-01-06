package net.IAteMinecraft.yigd.events;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.IAteMinecraft.yigd.components.GraveComponent;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public interface GraveClaimEvent {
    Event<GraveClaimEvent> EVENT = EventFactory.of(graveClaimEvents -> (player, world, pos, grave, tool) -> {
        boolean allow = false;
        for (GraveClaimEvent claimEvent : graveClaimEvents) {
            allow = allow || claimEvent.canClaim(player, world, pos, grave, tool);
        }
        return allow;
    });

    boolean canClaim(ServerPlayerEntity player, ServerWorld world, BlockPos pos, GraveComponent grave, ItemStack tool);
}
