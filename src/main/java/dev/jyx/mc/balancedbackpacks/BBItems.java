package dev.jyx.mc.balancedbackpacks;

import java.util.Objects;
import java.util.function.Function;

import dev.jyx.mc.balancedbackpacks.items.Backpack;
import dev.jyx.mc.balancedbackpacks.items.BundleBelt;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

@org.jspecify.annotations.NullMarked
public class BBItems {
    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register((creativeTab) -> {
                creativeTab.accept(BBItems.BACKPACK);
                creativeTab.accept(BBItems.BUNDLE_BELT);
            });
    }

    public static Item register(
        ResourceKey<Item> itemKey,
        Function<Item.Properties, Item> itemFactory,
        Item.Properties settings
    ) {
        Item item = Objects.requireNonNull(itemFactory.apply(settings.setId(itemKey)));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }

    public static final Item BACKPACK = register(
        BBItemIds.BACKPACK,
        Backpack::new,
        new Item.Properties().stacksTo(1).equippable(EquipmentSlot.CHEST)
    );
    public static final Item BUNDLE_BELT = register(
        BBItemIds.BUNDLE_BELT,
        BundleBelt::new,
        new Item.Properties().stacksTo(1).equippable(EquipmentSlot.LEGS)
    );
}