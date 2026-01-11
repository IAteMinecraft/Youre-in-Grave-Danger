package net.IAteMinecraft.yigd;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableSet;
import com.ibm.icu.text.CaseMap;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.registry.CreativeTabOutput;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;

import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrarManager;
import dev.architectury.registry.registries.RegistrySupplier;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

import net.IAteMinecraft.yigd.block.GraveBlock;
import net.IAteMinecraft.yigd.block.entity.GraveBlockEntity;
import net.IAteMinecraft.yigd.compat.InvModCompat;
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
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Supplier;

public final class Yigd {
    public static final String MOD_ID = "yigd";

    public static Logger LOGGER = LoggerFactory.getLogger("YIGD");

    public static final Supplier<RegistrarManager> MANAGER = Suppliers.memoize(() -> RegistrarManager.get(MOD_ID));

    public static Registrar<Block>              BLOCKS =           MANAGER.get().get(RegistryKeys.BLOCK);
    public static Registrar<Item>               ITEMS =            MANAGER.get().get(RegistryKeys.ITEM);
    public static Registrar<Enchantment>        ENCHANTMENTS =     MANAGER.get().get(RegistryKeys.ENCHANTMENT);
    public static Registrar<BlockEntityType<?>> BLOCKENTITYTYPES = MANAGER.get().get(RegistryKeys.BLOCK_ENTITY_TYPE);
    public static Registrar<ItemGroup>          ITEMGROUPS =       MANAGER.get().get(RegistryKeys.ITEM_GROUP);


    public static RegistrySupplier<GraveBlock>                        _GRAVE_BLOCK;
    public static RegistrySupplier<BlockEntityType<GraveBlockEntity>> _GRAVE_BLOCK_ENTITY;
    public static RegistrySupplier<DeathScrollItem>                   _DEATH_SCROLL_ITEM;
    public static RegistrySupplier<GraveKeyItem>                      _GRAVE_KEY_ITEM;
    public static RegistrySupplier<SoulboundEnchantment>              _SOULBOUND_ENCHANTMENT;
    public static RegistrySupplier<DeathSightEnchantment>             _DEATH_SIGHT_ENCHANTMENT;

    // TODO add translatable
    public static RegistrySupplier<ItemGroup> TAB;

    public static GraveBlock GRAVE_BLOCK;
    public static BlockEntityType<GraveBlockEntity> GRAVE_BLOCK_ENTITY;

    // Optional registries
    public static DeathScrollItem DEATH_SCROLL_ITEM;
    public static GraveKeyItem GRAVE_KEY_ITEM;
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
        LifecycleEvent.SETUP.register(() -> {
            GRAVE_BLOCK             = _GRAVE_BLOCK       .get();
            GRAVE_BLOCK_ENTITY      = _GRAVE_BLOCK_ENTITY.get();
            DEATH_SCROLL_ITEM       = _DEATH_SCROLL_ITEM .get();
            GRAVE_KEY_ITEM          = _GRAVE_KEY_ITEM    .get();

            YigdConfig config = YigdConfig.getConfig();
            if (config.extraFeatures.soulboundEnchant.enabled) {
                SOULBOUND_ENCHANTMENT = _SOULBOUND_ENCHANTMENT.get();
            }
            if (config.extraFeatures.deathSightEnchant.enabled) {
                DEATH_SIGHT_ENCHANTMENT = _DEATH_SIGHT_ENCHANTMENT.get();
            }
        });
        InvModCompat.reloadModCompat();
        // Makes sure proper mod compatibilities are loaded (on world load to check mods' config)
        LifecycleEvent.SERVER_STARTED.register(server -> InvModCompat.reloadModCompat());

        YigdServerEventHandler.registerEventCallbacks();
        ServerEventHandler.registerEvents();
        ServerPacketHandler.registerReceivers();
        YigdResourceHandler.init();

        YigdCommands.register();
    }

    static {
        AutoConfig.register(YigdConfig.class, GsonConfigSerializer::new);

        _GRAVE_BLOCK = BLOCKS.register(
                new Identifier(MOD_ID, "grave"),
                () -> new GraveBlock(AbstractBlock.Settings.create()
                    .strength(-1.0f, 3600000.0f)
                    .nonOpaque())
        );
        ITEMS.register(new Identifier(MOD_ID, "grave"), () -> new BlockItem(_GRAVE_BLOCK.get(), new Item.Settings()));
        _DEATH_SCROLL_ITEM = ITEMS.register(new Identifier(MOD_ID, "death_scroll"), () -> new DeathScrollItem(new Item.Settings()));
        _GRAVE_KEY_ITEM    = ITEMS.register(new Identifier(MOD_ID, "grave_key"),    () -> new GraveKeyItem(new Item.Settings()));
        //RegistrySupplier<Item> TEST_ITEM = ITEMS.register(new Identifier(MOD_ID, "test_item"), () -> new Item(new Item.Settings()));

        _GRAVE_BLOCK_ENTITY = BLOCKENTITYTYPES.register(
                new Identifier(MOD_ID, "grave_block_entity"),
                () -> BlockEntityType.Builder.create(GraveBlockEntity::new, _GRAVE_BLOCK.get()).build(Util.getChoiceType(TypeReferences.BLOCK_ENTITY, "grave_block_entity"))
        );

        YigdConfig config = YigdConfig.getConfig();
        if (config.extraFeatures.soulboundEnchant.enabled) {
            _SOULBOUND_ENCHANTMENT = ENCHANTMENTS.register(
                new Identifier(MOD_ID, "soulbound"),
                () -> new SoulboundEnchantment(Enchantment.Rarity.VERY_RARE)
            );
        }
        if (config.extraFeatures.deathSightEnchant.enabled) {
            _DEATH_SIGHT_ENCHANTMENT = ENCHANTMENTS.register(
                new Identifier(MOD_ID, "death_sight"),
                () -> new DeathSightEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.HEAD)
            );
        }

        TAB = ITEMGROUPS.register(
            new Identifier(MOD_ID, "creative_tab"),
            () -> CreativeTabRegistry.create(Text.of("You're in Grave Danger"), () -> _GRAVE_BLOCK.get().asItem().getDefaultStack())
        );

        CreativeTabRegistry.modify(CreativeTabRegistry.defer(TAB.getKey()), (flags, output, canUseGameMasterBlocks) -> {
            output.add(_GRAVE_BLOCK.get().asItem().getDefaultStack());

            output.add(_DEATH_SCROLL_ITEM.get());
            output.add(_GRAVE_KEY_ITEM.get());
            //output.add(TEST_ITEM.get());
        });
    }
}
