package net.IAteMinecraft.yigd.mixin;

import net.IAteMinecraft.yigd.Yigd;
import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.packets.ClientPacketHandler;

import me.shedaniel.clothconfig2.gui.AbstractConfigScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractConfigScreen.class)
public class AbstractConfigScreenMixin {
    @Inject(method = "saveAll", at = @At(value = "RETURN"), remap = false)
    private void updateConfig(boolean openOtherScreens, CallbackInfo ci) {
        YigdConfig config = YigdConfig.getConfig();

        try {
            ClientPacketHandler.sendConfigUpdate(config);
            Yigd.LOGGER.info("Synced client priority configs to server");
        }
        catch (IllegalStateException e) {
            Yigd.LOGGER.warn("Tried to sync client config, but didn't find a server to sync to");
        }
    }
}
