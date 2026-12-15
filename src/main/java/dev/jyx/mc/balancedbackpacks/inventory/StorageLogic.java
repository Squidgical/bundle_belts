package dev.jyx.mc.balancedbackpacks.inventory;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;

import dev.jyx.mc.balancedbackpacks.BBItems;
import dev.jyx.mc.balancedbackpacks.BBMod;
import dev.jyx.mc.balancedbackpacks.util.BB;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.greenjab.fixedminecraft.registry.registries.ItemRegistry;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@org.jspecify.annotations.NullMarked
public class StorageLogic {
    @FunctionalInterface
    interface StorageFactory<S extends CustomStorage> {
        @NonNull
        S create(StorageRule rule);
    }

    @FunctionalInterface
    interface Inserter<S> {
        void insert(S storage, int index, ItemStack stack);
    }

    public static void initialize() {
    }

    private static <T extends CustomStorage> AttachmentType<T> customStorageAttachment(
        String idPath,
        StorageFactory<T> factory,
        Inserter<T> insert,
        StorageRule rule
    ) {
        // decode
        Function<List<@NonNull ItemStack>, T> decode = list -> {
            T capacityStorage = factory.create(rule);
            int i = 0;
            for (ItemStack stack : list)
                insert.insert(capacityStorage, i++, stack);
            return capacityStorage;
        };
        // encode
        Function<@Nullable T, List<ItemStack>> encode = storage -> BB
            .nullCoalesce(storage, factory.create(rule)).contents();
        // codec
        Codec<T> codec = Objects
            .requireNonNull(ItemStack.OPTIONAL_CODEC.listOf().xmap(decode, encode));
        // stream
        StreamCodec<RegistryFriendlyByteBuf, T> stream = ItemStack.OPTIONAL_LIST_STREAM_CODEC
            .map(decode, encode);
        // attachment type
        return AttachmentRegistry.<T>create(
            BBMod.id(idPath),
            it -> it.persistent(codec).syncWith(stream, AttachmentSyncPredicate.targetOnly())
                .initializer(() -> factory.create(rule))
        );
    }

    // extra slots for arbitrary items
    private static @Nullable AttachmentType<@NonNull SizedStorage> BACKPACK_GENERAL;

    public static SizedStorage backpackGeneral(Player player) {
        var it = BACKPACK_GENERAL;
        if (it == null)
            it = BACKPACK_GENERAL = customStorageAttachment(
                "backpack_general",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    null,
                    0,
                    9,
                    owner -> owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // capacity-based storage for potions
    private static @Nullable AttachmentType<@NonNull CapacityStorage> BACKPACK_POTIONS;

    public static CapacityStorage backpackPotions(Player player) {
        var it = BACKPACK_POTIONS;
        if (it == null)
            it = BACKPACK_POTIONS = customStorageAttachment(
                "backpack_potions",
                rule -> CapacityStorage.fromRule(rule),
                (storage, index, stack) -> storage.add(stack),
                new StorageRule(
                    ItemPredicate.Builder.item()
                        .of(
                            BuiltInRegistries.ITEM,
                            Items.POTION,
                            Items.SPLASH_POTION,
                            Items.LINGERING_POTION
                        ).build(),
                    64,
                    0,
                    owner -> owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // capacity-based storage for enchanted books
    private static @Nullable AttachmentType<@NonNull CapacityStorage> BACKPACK_ENCHANTED_BOOKS;

    public static CapacityStorage backpackEnchantedBooks(Player player) {
        var it = BACKPACK_ENCHANTED_BOOKS;
        if (it == null)
            it = BACKPACK_ENCHANTED_BOOKS = customStorageAttachment(
                "backpack_enchanted_books",
                rule -> CapacityStorage.fromRule(rule),
                (storage, index, stack) -> storage.add(stack),
                new StorageRule(
                    ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, Items.ENCHANTED_BOOK)
                        .build(),
                    16,
                    0,
                    owner -> owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // mono slot for map book
    private static @Nullable AttachmentType<@NonNull SizedStorage> BACKPACK_MAP_BOOK;

    public static SizedStorage backpackMapBook(Player player) {
        var it = BACKPACK_MAP_BOOK;
        if (it == null)
            it = BACKPACK_MAP_BOOK = customStorageAttachment(
                "backpack_map_book",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, ItemRegistry.MAP_BOOK)
                        .build(),
                    0,
                    1,
                    owner -> owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // mono slot for clock
    private static @Nullable AttachmentType<@NonNull SizedStorage> BACKPACK_CLOCK;

    public static SizedStorage backpackClock(Player player) {
        var it = BACKPACK_CLOCK;
        if (it == null)
            it = BACKPACK_CLOCK = customStorageAttachment(
                "backpack_clock",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, Items.CLOCK).build(),
                    0,
                    1,
                    owner -> owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // mono slot for compass
    private static @Nullable AttachmentType<@NonNull SizedStorage> BACKPACK_COMPASS;

    public static SizedStorage backpackCompass(Player player) {
        var it = BACKPACK_COMPASS;
        if (it == null)
            it = BACKPACK_COMPASS = customStorageAttachment(
                "backpack_compass",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item()
                        .of(BuiltInRegistries.ITEM, Items.COMPASS, Items.RECOVERY_COMPASS).build(),
                    0,
                    1,
                    owner -> owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // extra slots for bundles
    private static @Nullable AttachmentType<@NonNull SizedStorage> BUNDLE_BELT;

    public static SizedStorage bundleBelt(Player player) {
        var it = BUNDLE_BELT;
        if (it == null)
            it = BUNDLE_BELT = customStorageAttachment(
                "bundle_belt",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, ItemTags.BUNDLES)
                        .build(),
                    0,
                    9,
                    owner -> owner.getItemBySlot(EquipmentSlot.LEGS).is(BBItems.BUNDLE_BELT)
                )
            );
        return player.getAttachedOrCreate(it);
    }
}
