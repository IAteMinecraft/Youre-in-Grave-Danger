package net.IAteMinecraft.yigd;

import dev.architectury.registry.CreativeTabRegistry;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

import net.IAteMinecraft.yigd.block.GraveBlock;
import net.IAteMinecraft.yigd.block.entity.GraveBlockEntity;
import net.IAteMinecraft.yigd.config.ClaimPriority;
import net.IAteMinecraft.yigd.config.YigdConfig;
import net.IAteMinecraft.yigd.enchantment.DeathSightEnchantment;
import net.IAteMinecraft.yigd.enchantment.SoulboundEnchantment;
import net.IAteMinecraft.yigd.events.ServerEventHandler;
import net.IAteMinecraft.yigd.events.YigdServerEventHandler;
import net.IAteMinecraft.yigd.item.DeathScrollItem;
import net.IAteMinecraft.yigd.item.GraveKeyItem;
import net.IAteMinecraft.yigd.packets.ServerPacketHandler;
import net.IAteMinecraft.yigd.util.YigdCommands;
import net.IAteMinecraft.yigd.util.YigdResourceHandler;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public final class Yigd {
    public static final String MOD_ID = "yigd";

    public static Logger LOGGER = LoggerFactory.getLogger("YIGD");

    public static GraveBlock GRAVE_BLOCK = new GraveBlock(AbstractBlock.Settings.create().strength(-1.0f, 3600000.0f).nonOpaque());
    public static BlockEntityType<GraveBlockEntity> GRAVE_BLOCK_ENTITY;

    // Optional registries
    public static DeathScrollItem DEATH_SCROLL_ITEM = new DeathScrollItem(new Item.Settings());
    public static GraveKeyItem GRAVE_KEY_ITEM = new GraveKeyItem(new Item.Settings());
    public static SoulboundEnchantment SOULBOUND_ENCHANTMENT;
    public static DeathSightEnchantment DEATH_SIGHT_ENCHANTMENT;

    /**
     * Any runnable added to this list will be executed on the end of the current server tick.
     * Use if runnable is required to run before some other event that would have otherwise ran before.
     */
    public static List<Runnable> END_OF_TICK = new ArrayList<>();

    public static Map<UUID, List<String>> NOT_NOTIFIED_ROBBERIES = new HashMap<>();
    public static Map<UUID, ClaimPriority> CLAIM_PRIORITIES = new HashMap<>();
    public static Map<UUID, ClaimPriority> ROB_PRIORITIES = new HashMap<>();

    public static void init() {
        AutoConfig.register(YigdConfig.class, GsonConfigSerializer::new);

        GRAVE_BLOCK_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, new Identifier(MOD_ID, "grave_block_entity"), BlockEntityType.Builder.create(GraveBlockEntity::new, GRAVE_BLOCK).build(Util.getChoiceType(TypeReferences.BLOCK_ENTITY, "grave_block_entity")));

        Registry.register(Registries.BLOCK, new Identifier(MOD_ID, "grave"), GRAVE_BLOCK);
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "grave"), new BlockItem(GRAVE_BLOCK, new Item.Settings()));

        YigdConfig config = YigdConfig.getConfig();
        if (config.extraFeatures.soulboundEnchant.enabled) {
            SOULBOUND_ENCHANTMENT = new SoulboundEnchantment(Enchantment.Rarity.VERY_RARE);
            Registry.register(Registries.ENCHANTMENT, new Identifier(MOD_ID, "soulbound"), SOULBOUND_ENCHANTMENT);
        }
        if (config.extraFeatures.deathSightEnchant.enabled) {
            DEATH_SIGHT_ENCHANTMENT = new DeathSightEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.HEAD);
            Registry.register(Registries.ENCHANTMENT, new Identifier(MOD_ID, "death_sight"), DEATH_SIGHT_ENCHANTMENT);
        }
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "death_scroll"), DEATH_SCROLL_ITEM);
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "grave_key"), GRAVE_KEY_ITEM);

        CreativeTabRegistry.modifyBuiltin(Registries.ITEM_GROUP.getOrThrow(ItemGroups.FUNCTIONAL), (featureSet, creativeTabOutput, canUseGameMasterBlocks) -> {
            creativeTabOutput.add(GRAVE_BLOCK.asItem());

            creativeTabOutput.add(DEATH_SCROLL_ITEM.getDefaultStack());
            creativeTabOutput.add(GRAVE_KEY_ITEM.getDefaultStack());
        });

        //InvModCompat.reloadModCompat();
        // Makes sure proper mod compatibilities are loaded (on world load to check mods' config)
        //LifecycleEvent.SERVER_STARTED.register(server -> InvModCompat.reloadModCompat());

        YigdServerEventHandler.registerEventCallbacks();
        ServerEventHandler.registerEvents();
        ServerPacketHandler.registerReceivers();
        YigdResourceHandler.init();

        YigdCommands.register();
    }
}
