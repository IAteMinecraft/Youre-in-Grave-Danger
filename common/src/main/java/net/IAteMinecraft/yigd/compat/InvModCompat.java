package net.IAteMinecraft.yigd.compat;

//import net.IAteMinecraft.yigd.compat.misc_compat_mods.CommonProtectionApiCompat;
//import net.IAteMinecraft.yigd.compat.misc_compat_mods.OrpheusCompat;
//import net.IAteMinecraft.yigd.compat.misc_compat_mods.RespawnObelisksCompat;
//import net.IAteMinecraft.yigd.compat.misc_compat_mods.TwilightCompat;
import dev.architectury.platform.Platform;
import net.IAteMinecraft.yigd.config.CompatConfig;
import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.events.LoadModCompatEvent;

// net.fabricmc.loader.api.FabricLoader;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public interface InvModCompat<T> {
    List<InvModCompat<?>> invCompatMods = new ArrayList<>();
    static void reloadModCompat() {
        invCompatMods.clear();
        CompatConfig compatConfig = YigdConfig.getConfig().compatConfig;

        //boolean accessoriesLoaded = compatConfig.enableAccessoriesCompat && Platform.isModLoaded("accessories");

        boolean trinketsPresent = compatConfig.enableTrinketsCompat && Platform.isModLoaded("trinkets");

        //if (accessoriesLoaded)
        //    invCompatMods.add(new AccessoriesCompat());
        if (trinketsPresent && !Platform.isModLoaded("tclayer"))
            invCompatMods.add(new TrinketsCompat());
        //if (compatConfig.enableInventorioCompat && Platform.isModLoaded("inventorio"))
        //    invCompatMods.add(new InventorioCompat());
        //if (Platform.isModLoaded("travelersbackpack")) {
        //    if (compatConfig.enableTravelersBackpackCompat && !(trinketsPresent && TravelersBackpackCompat.isTrinketIntegrationEnabled()))
        //        invCompatMods.add(new TravelersBackpackCompat());
        //}
        //if (compatConfig.enableLevelzCompat && Platform.isModLoaded("levelz"))
        //    invCompatMods.add(new LevelzCompat());
        //if (compatConfig.enableNumismaticOverhaulCompat && Platform.isModLoaded("numismatic-overhaul"))
        //    invCompatMods.add(new NumismaticOverhaulCompat());
        //if (compatConfig.enableOriginsInventoryCompat && Platform.isModLoaded("apoli"))
        //    invCompatMods.add(new OriginsCompat());
        //if (Platform.isModLoaded("beansbackpacks")) {
        //    if (trinketsPresent || compatConfig.enableBeansBackpacksCompat)
        //        BeansBackpacksCompat.prepForTrinkets();
        //    if (compatConfig.enableBeansBackpacksCompat)
        //        invCompatMods.add(new BeansBackpacksCompat());
        //}

        //if (compatConfig.enableProtectionApiCompat && Platform.isModLoaded("common-protection-api"))
        //    CommonProtectionApiCompat.init();
        //if (Platform.isModLoaded("orpheus"))
        //    OrpheusCompat.init();
        //if (compatConfig.enableRespawnObelisksCompat && Platform.isModLoaded("respawnobelisks"))
        //    RespawnObelisksCompat.init();
        //if (Platform.isModLoaded("twilightforest"))
        //    TwilightCompat.init();

        LoadModCompatEvent.EVENT.invoker().onLoadModCompat(invCompatMods);
    }

    String getModName();
    void clear(ServerPlayerEntity player);
    CompatComponent<T> readNbt(NbtCompound nbt);

    CompatComponent<T> getNewComponent(ServerPlayerEntity player);
}
