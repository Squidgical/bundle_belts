package dev.jyx.mc.balancedbackpacks.inventory;

import java.util.List;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@org.jspecify.annotations.NullMarked
public abstract class CustomStorage {
    protected ItemStack makeStackSafe(ItemStack stack) {
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        return stack.copy();
    }

    public abstract int size();

    public abstract ItemStack peekStack(int slot);

    public abstract ItemStack add(ItemStack stack);

    public abstract ItemStack removeStack(int slot, int amount);

    public abstract ItemStack removeStack(int slot);

    public abstract int totalCount();

    public abstract boolean isEmpty();

    public abstract boolean isFull();

    public abstract boolean canInsert(ItemStack stack);

    public abstract List<ItemStack> contents();

    public abstract CustomStorageContainer getContainer(Player owner);

    public interface CustomStorageContainer extends Container {
        public boolean isActive();
    }
}
