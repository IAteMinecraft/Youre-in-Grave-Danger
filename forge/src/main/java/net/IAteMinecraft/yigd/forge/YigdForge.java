package net.IAteMinecraft.yigd.forge;

import net.IAteMinecraft.yigd.Yigd;
import dev.architectury.platform.forge.EventBuses;
import net.IAteMinecraft.yigd.client.YigdClient;
import net.IAteMinecraft.yigd.client.render.GraveBlockEntityRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Yigd.MOD_ID)
public final class YigdForge {
    public YigdForge(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        // Submit our event bus to let Architectury API register our content on the right time.
        EventBuses.registerModEventBus(Yigd.MOD_ID, modEventBus);

        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerBlockEntityRenderer(Yigd._GRAVE_BLOCK_ENTITY.get(), GraveBlockEntityRenderer::new);
        });

        // Run our common setup.
        Yigd.init();
    }

    @Mod.EventBusSubscriber(modid = Yigd.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static class ClientModEvents {
        @SubscribeEvent
        static void onClientSetup(FMLClientSetupEvent event) {
            YigdClient.initClient();
        }
    }
}
