package dev.jyx.mc.balancedbackpacks.inventory;

import dev.jyx.mc.balancedbackpacks.inventory.CustomStorage.StorageLookup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@org.jspecify.annotations.NullMarked
public class SizedStorageContainer implements CustomStorageContainer {
    private final StorageLookup<SizedStorage> storage;
    private final Player owner;

    public SizedStorageContainer(
        StorageLookup<SizedStorage> storage,
        Player owner
    ) {
        this.storage = storage;
        this.owner = owner;
        storage.get(owner);
    }

    @Override
    public void clearContent() {
        storage.get(owner).clearContent();
    }

    @Override
    public int getContainerSize() {
        return storage.get(owner).size();
    }

    @Override
    public ItemStack getItem(int slot) {
        return storage.get(owner).getItem(slot);
    }

    @Override
    public boolean isEmpty() {
        return storage.get(owner).isEmpty();
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return storage.get(owner).removeStack(slot, count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return storage.get(owner).removeStack(slot);
    }

    @Override
    public void setChanged() {
        // noop
    }

    @Override
    public void setItem(int slot, ItemStack itemStack) {
        storage.get(owner).setStack(slot, itemStack);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return storage.get(owner).canInsert(stack);
    }

    @Override
    public boolean isActive() {
        return storage.get(owner).isActive(owner);
    }
}
