package dev.jyx.mc.balancedbackpacks.inventory;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import dev.jyx.mc.balancedbackpacks.BBItems;
import dev.jyx.mc.balancedbackpacks.util.BB;
import dev.jyx.mc.balancedbackpacks.util.FixedList;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@org.jspecify.annotations.NullMarked
public class SizedStorage extends CustomStorage implements Clearable {
    private final ItemPredicate allowed;
    private final FixedList<@NonNull ItemStack> contents;

    public SizedStorage(@Nullable ItemPredicate allowed, int fixedSlots) {
        this.allowed = BB.nullCoalesce(allowed, ItemPredicate.Builder.item().build());
        this.contents = new FixedList<@NonNull ItemStack>(fixedSlots, ItemStack.EMPTY);
    }

    public static SizedStorage fromRule(StorageRule rule) {
        return new SizedStorage(rule.allowed(), rule.fixedSlots());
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
    public ItemStack peekStack(int slot) {
        return contents.get(slot).copy();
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

    private @Nullable SizedStorageContainer container;

    @Override
    public SizedStorageContainer getContainer(Player owner) {
        if (container == null) {
            container = new SizedStorageContainer(this, owner);
            return container;
        }
        return container;
    }

    public class SizedStorageContainer implements CustomStorageContainer {
        private final SizedStorage storage;
        private final Player owner;

        private SizedStorageContainer(SizedStorage storage, Player owner) {
            this.storage = storage;
            this.owner = owner;
        }

        @Override
        public void clearContent() {
            storage.clearContent();
        }

        @Override
        public int getContainerSize() {
            return storage.size();
        }

        @Override
        public ItemStack getItem(int slot) {
            return contents.get(slot);
        }

        @Override
        public boolean isEmpty() {
            return storage.isEmpty();
        }

        @Override
        public ItemStack removeItem(int slot, int count) {
            return storage.removeStack(slot, count);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return storage.removeStack(slot);
        }

        @Override
        public void setChanged() {
            // noop
        }

        @Override
        public void setItem(int slot, ItemStack itemStack) {
            storage.setStack(slot, itemStack);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return storage.canInsert(stack);
        }

        @Override
        public boolean isActive() {
            return owner.getItemBySlot(EquipmentSlot.LEGS).is(BBItems.BUNDLE_BELT);
        }
    }
}
