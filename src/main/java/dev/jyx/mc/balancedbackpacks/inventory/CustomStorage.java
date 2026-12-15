package dev.jyx.mc.balancedbackpacks.inventory;

import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@org.jspecify.annotations.NullMarked
public abstract class CustomStorage {
    @FunctionalInterface
    public interface StorageLookup<S extends CustomStorage> {
        S get(Player owner);
    }

    protected ItemStack makeStackSafe(ItemStack stack) {
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        return stack.copy();
    }

    public abstract int size();

    public abstract ItemStack getItem(int slot);

    public abstract ItemStack add(ItemStack stack);

    public abstract ItemStack removeStack(int slot, int amount);

    public abstract ItemStack removeStack(int slot);

    public abstract int totalCount();

    public abstract boolean isEmpty();

    public abstract boolean isFull();

    public abstract boolean canInsert(ItemStack stack);

    public abstract List<ItemStack> contents();

    public abstract boolean isActive(Player owner);
}
