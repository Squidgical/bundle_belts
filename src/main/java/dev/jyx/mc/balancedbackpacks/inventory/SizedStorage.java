package dev.jyx.mc.balancedbackpacks.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import dev.jyx.mc.balancedbackpacks.util.BB;
import dev.jyx.mc.balancedbackpacks.util.FixedList;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@org.jspecify.annotations.NullMarked
public class SizedStorage extends CustomStorage implements Clearable {
    private final ItemPredicate allowed;
    private final FixedList<@NonNull ItemStack> contents;
    private final Function<Player, Boolean> active;

    public SizedStorage(
        @Nullable ItemPredicate allowed,
        int fixedSlots,
        Function<Player, Boolean> active
    ) {
        this.allowed = BB.nullCoalesce(allowed, ItemPredicate.Builder.item().build());
        this.contents = new FixedList<@NonNull ItemStack>(fixedSlots, ItemStack.EMPTY);
        this.active = active;
    }

    public static SizedStorage fromRule(StorageRule rule) {
        return new SizedStorage(rule.allowed(), rule.fixedSlots(), rule.active());
    }

    public ItemStack setStack(int slot, ItemStack stack) {
        if (!canInsert(stack))
            return stack;
        return contents.set(slot, makeStackSafe(stack));
    }

    @Override
    public int size() {
        return contents.size();
    }

    @Override
    public ItemStack getItem(int slot) {
        return contents.get(slot);
    }

    @Override
    public ItemStack add(ItemStack stack) {
        if (!canInsert(stack))
            return stack;
        int remaining = stack.count();
        // 1. try to distribute items to partial stacks
        for (int slot = 0; slot < size(); slot++) {
            if (remaining <= 0) {
                break;
            }
            final ItemStack slotContent = contents.get(slot);
            final int held = slotContent.count();
            final int slotCapacity = slotContent.getMaxStackSize();
            final int slotAvailability = slotCapacity - held;
            if (slotAvailability > 0 && ItemStack.isSameItemSameComponents(slotContent, stack)) {
                final int toAdd = Math.min(slotAvailability, remaining);
                remaining -= toAdd;
                contents.set(slot, slotContent.copyWithCount(held + toAdd));
            }
        }
        // 2. try to add max to an empty slot
        while (remaining > 0) {
            final int toAdd = Math.min(remaining, stack.getMaxStackSize());
            boolean added = contents.add(stack.copyWithCount(toAdd));
            if (added)
                remaining -= toAdd;
            else
                break;
        }
        // 3. return the leftovers, or empty
        if (remaining > 0) {
            return stack.copyWithCount(remaining);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack stack = contents.get(slot);
        if (stack.count() <= amount)
            return contents.remove(slot);
        return stack.split(Math.min(amount, stack.getMaxStackSize()));
    }

    @Override
    public ItemStack removeStack(int slot) {
        return removeStack(slot, contents.get(slot).getMaxStackSize());
    }

    @Override
    public int totalCount() {
        int count = 0;
        for (ItemStack stack : contents)
            count += stack.count();
        return count;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : contents)
            if (!stack.isEmpty())
                return false;
        return true;
    }

    @Override
    public boolean isFull() {
        for (ItemStack stack : contents)
            if (stack.count() < stack.getMaxStackSize())
                return false;
        return true;
    }

    @Override
    public boolean canInsert(ItemStack stack) {
        return allowed.test(stack) || stack.isEmpty();
    }

    @Override
    public List<ItemStack> contents() {
        List<ItemStack> clone = new ArrayList<>();
        for (ItemStack stack : contents)
            clone.add(stack.copy());
        return clone;
    }

    @Override
    public void clearContent() {
        contents.clear();
    }

    @Override
    public boolean isActive(Player owner) {
        return active.apply(owner);
    }

}
