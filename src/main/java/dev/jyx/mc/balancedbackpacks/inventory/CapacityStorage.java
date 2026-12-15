package dev.jyx.mc.balancedbackpacks.inventory;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import dev.jyx.mc.balancedbackpacks.BBItems;
import dev.jyx.mc.balancedbackpacks.util.BB;
import dev.jyx.mc.balancedbackpacks.util.NullSafeList;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@org.jspecify.annotations.NullMarked
public class CapacityStorage extends CustomStorage implements Clearable {
    private final ItemPredicate allowed;
    private final int maxCapacity;
    private final NullSafeList<@NonNull ItemStack> contents;

    public CapacityStorage(@Nullable ItemPredicate allowed, int maxCapacity) {
        this.allowed = BB.nullCoalesce(allowed, ItemPredicate.Builder.item().build());
        this.maxCapacity = maxCapacity;
        this.contents = new NullSafeList<>();
    }

    public static CapacityStorage fromRule(StorageRule rule) {
        return new CapacityStorage(rule.allowed(), rule.maxCapacity());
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
        if (totalCount() >= maxCapacity)
            return stack;
        final int taken = Math.min(stack.count(), maxCapacity - totalCount());
        final int notTaken = stack.count() - taken;
        boolean foundExisting = false;
        // 1. try to add to existing stack
        for (ItemStack existing : contents)
            if (ItemStack.isSameItemSameComponents(existing, stack)) {
                existing.grow(taken);
                foundExisting = true;
                break;
            }
        // 2. add a new stack
        if (!foundExisting)
            contents.add(stack.copyWithCount(taken));
        if (notTaken > 0)
            return stack.copyWithCount(notTaken);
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
        return totalCount() >= maxCapacity;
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

    private @Nullable CapacityStorageContainer container;

    @Override
    public CapacityStorageContainer getContainer(Player owner) {
        if (container == null) {
            container = new CapacityStorageContainer(this, owner);
            return container;
        }
        return container;
    }

    public class CapacityStorageContainer implements CustomStorageContainer {
        private final CapacityStorage storage;
        private final Player owner;

        private CapacityStorageContainer(CapacityStorage storage, Player owner) {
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
        /**
         * @throws UnsupportedOperationException
         */
        public void setItem(int slot, ItemStack itemStack) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public int getMaxStackSize() {
            return maxCapacity - totalCount();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return storage.canInsert(stack);
        }

        @Override
        public boolean isActive() {
            return owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK);
        }
    }
}
