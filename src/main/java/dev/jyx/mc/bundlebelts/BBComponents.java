package dev.jyx.mc.bundlebelts;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.Equippable;

@org.jspecify.annotations.NullMarked
public class BBComponents {
    protected static void initialize() {
        BBMod.LOGGER.info("Registering {} components", BBMod.MOD_ID);
    }

    public static final DataComponentType<Item> NUGGET_METAL = Registry
        .<DataComponentType<?>, @NonNull DataComponentType<Item>>register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            BBMod.id("nugget_metal"),
            DataComponentType.<Item>builder().persistent(BuiltInRegistries.ITEM.byNameCodec())
                .networkSynchronized(ByteBufCodecs.registry(Registries.ITEM)).build()
        );
    public static final DataComponentType<DyeColor> LINING_COLOR = Registry
        .<DataComponentType<?>, @NonNull DataComponentType<DyeColor>>register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            BBMod.id("lining_color"),
            DataComponentType.<DyeColor>builder().persistent(DyeColor.CODEC)
                .networkSynchronized(DyeColor.STREAM_CODEC).build()
        );
    @SuppressWarnings("null")
    public static final DataComponentType<@NonNull Equippable> MC_EQUIPPABLE = DataComponents.EQUIPPABLE;
}
