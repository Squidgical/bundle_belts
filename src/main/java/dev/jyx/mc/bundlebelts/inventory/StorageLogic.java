package dev.jyx.mc.bundlebelts.inventory;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;

import dev.jyx.mc.bundlebelts.BBItems;
import dev.jyx.mc.bundlebelts.BBMod;
import dev.jyx.mc.bundlebelts.util.BB;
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
            .nullCoalesce(storage, factory.create(rule))
            .contents();
        // codec
        Codec<T> codec = Objects.requireNonNull(
            ItemStack.OPTIONAL_CODEC.listOf()
                .xmap(decode, encode)
        );
        // stream
        StreamCodec<RegistryFriendlyByteBuf, T> stream = ItemStack.OPTIONAL_LIST_STREAM_CODEC
            .map(decode, encode);
        // attachment type
        return AttachmentRegistry.<T>create(
            BBMod.id(idPath),
            it -> it.initializer(() -> factory.create(rule))
                .persistent(codec)
                .syncWith(stream, AttachmentSyncPredicate.targetOnly())
                .copyOnDeath()
        );
    }

    // mono slot for map book
    private static @Nullable AttachmentType<@NonNull SizedStorage> MAP_BOOK;

    public static SizedStorage mapBook(Player player) {
        var it = MAP_BOOK;
        if (it == null)
            it = MAP_BOOK = customStorageAttachment(
                "backpack_map_book",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item()
                        .of(BuiltInRegistries.ITEM, ItemRegistry.MAP_BOOK)
                        .build(),
                    0,
                    1,
                    owner -> !owner.isCreative() && owner.getItemBySlot(EquipmentSlot.LEGS)
                        .is(BBItems.BUNDLE_BELT)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // mono slot for clock
    private static @Nullable AttachmentType<@NonNull SizedStorage> CLOCK;

    public static SizedStorage clock(Player player) {
        var it = CLOCK;
        if (it == null)
            it = CLOCK = customStorageAttachment(
                "backpack_clock",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item()
                        .of(BuiltInRegistries.ITEM, Items.CLOCK)
                        .build(),
                    0,
                    1,
                    owner -> !owner.isCreative() && owner.getItemBySlot(EquipmentSlot.LEGS)
                        .is(BBItems.BUNDLE_BELT)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // mono slot for compass
    private static @Nullable AttachmentType<@NonNull SizedStorage> COMPASS;

    public static SizedStorage compass(Player player) {
        var it = COMPASS;
        if (it == null)
            it = COMPASS = customStorageAttachment(
                "backpack_compass",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item()
                        .of(BuiltInRegistries.ITEM, Items.COMPASS, Items.RECOVERY_COMPASS)
                        .build(),
                    0,
                    1,
                    owner -> !owner.isCreative() && owner.getItemBySlot(EquipmentSlot.LEGS)
                        .is(BBItems.BUNDLE_BELT)
                )
            );
        return player.getAttachedOrCreate(it);
    }

    // extra slots for bundles
    private static @Nullable AttachmentType<@NonNull SizedStorage> BUNDLES;

    public static SizedStorage bundles(Player player) {
        var it = BUNDLES;
        if (it == null)
            it = BUNDLES = customStorageAttachment(
                "bundle_belt",
                rule -> SizedStorage.fromRule(rule),
                (storage, index, stack) -> storage.setStack(index, stack),
                new StorageRule(
                    ItemPredicate.Builder.item()
                        .of(BuiltInRegistries.ITEM, ItemTags.BUNDLES)
                        .build(),
                    0,
                    6,
                    owner -> !owner.isCreative() && owner.getItemBySlot(EquipmentSlot.LEGS)
                        .is(BBItems.BUNDLE_BELT)
                )
            );
        return player.getAttachedOrCreate(it);
    }
}
