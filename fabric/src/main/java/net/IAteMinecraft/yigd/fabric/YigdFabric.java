package net.IAteMinecraft.yigd.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.IAteMinecraft.yigd.Yigd;
import net.fabricmc.api.ModInitializer;

public final class YigdFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Run our common setup.
        Yigd.init();
    }
}
