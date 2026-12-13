package dev.jyx.mc.balancedbackpacks.inventory;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;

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
    private static final AttachmentType<@NonNull SizedStorage> GENERAL = customStorageAttachment(
        "general",
        rule -> SizedStorage.fromRule(rule),
        (storage, index, stack) -> storage.setStack(index, stack),
        new StorageRule(null, 0, 9)
    );
    // capacity-based storage for potions
    private static final AttachmentType<@NonNull CapacityStorage> POTIONS = customStorageAttachment(
        "potions",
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
            0
        )
    );
    // capacity-based storage for enchanted books
    private static final AttachmentType<@NonNull CapacityStorage> ENCHANTED_BOOKS = customStorageAttachment(
        "enchanted_books",
        rule -> CapacityStorage.fromRule(rule),
        (storage, index, stack) -> storage.add(stack),
        new StorageRule(
            ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, Items.ENCHANTED_BOOK).build(),
            16,
            0
        )
    );
    // mono slot for map book
    private static final AttachmentType<@NonNull SizedStorage> MAP_BOOK = customStorageAttachment(
        "map_book",
        rule -> SizedStorage.fromRule(rule),
        (storage, index, stack) -> storage.setStack(index, stack),
        new StorageRule(
            ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, ItemRegistry.MAP_BOOK).build(),
            0,
            1
        )
    );
    // mono slot for clock
    private static final AttachmentType<@NonNull SizedStorage> CLOCK = customStorageAttachment(
        "clock",
        rule -> SizedStorage.fromRule(rule),
        (storage, index, stack) -> storage.setStack(index, stack),
        new StorageRule(
            ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, Items.CLOCK).build(),
            0,
            1
        )
    );
    // mono slot for compass
    private static final AttachmentType<@NonNull SizedStorage> COMPASS = customStorageAttachment(
        "compass",
        rule -> SizedStorage.fromRule(rule),
        (storage, index, stack) -> storage.setStack(index, stack),
        new StorageRule(
            ItemPredicate.Builder.item()
                .of(BuiltInRegistries.ITEM, Items.COMPASS, Items.RECOVERY_COMPASS).build(),
            0,
            1
        )
    );

    public static SizedStorage general(Player player) {
        return player.getAttachedOrCreate(GENERAL);
    }

    public static CapacityStorage potions(Player player) {
        return player.getAttachedOrCreate(POTIONS);
    }

    public static CapacityStorage enchantedBooks(Player player) {
        return player.getAttachedOrCreate(ENCHANTED_BOOKS);
    }

    public static SizedStorage mapBook(Player player) {
        return player.getAttachedOrCreate(MAP_BOOK);
    }

    public static SizedStorage clock(Player player) {
        return player.getAttachedOrCreate(CLOCK);
    }

    public static SizedStorage compass(Player player) {
        return player.getAttachedOrCreate(COMPASS);
    }
}
