package dev.jyx.mc.balancedbackpacks.items;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import dev.jyx.mc.balancedbackpacks.BBComponents;
import dev.jyx.mc.balancedbackpacks.inventory.SizedStorage;
import dev.jyx.mc.balancedbackpacks.inventory.StorageLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

@org.jspecify.annotations.NullMarked
public class Backpack extends Item {
    public Backpack(@Nullable Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltip,
        TooltipFlag flag
    ) {
        // debug - delete me
        DyeColor lining = stack.get(BBComponents.LINING_COLOR);
        Item nugget = stack.get(BBComponents.NUGGET_METAL);
        if (lining != null) {
            tooltip.accept(Component.literal("Lining: " + lining.getName()));
        }
        if (nugget != null) {
            tooltip.accept(
                Component.literal("Buckle: " + nugget.getName(new ItemStack(nugget)).getString())
            );
        }
    }

    public boolean canUnequip(Player player) {
        final SizedStorage general = StorageLogic.backpackGeneral(player);
        final SizedStorage mapBook = StorageLogic.backpackMapBook(player);
        final SizedStorage clock = StorageLogic.backpackClock(player);
        final SizedStorage compass = StorageLogic.backpackCompass(player);
        return general.isEmpty() && mapBook.isEmpty() && clock.isEmpty() && compass.isEmpty();
    }
}
