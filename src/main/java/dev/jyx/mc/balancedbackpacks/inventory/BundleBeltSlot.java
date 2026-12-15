package dev.jyx.mc.balancedbackpacks.inventory;

import org.jspecify.annotations.Nullable;

import dev.jyx.mc.balancedbackpacks.inventory.CustomStorage.CustomStorageContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BundleBeltSlot extends Slot {
    public final CustomStorageContainer container;

    public BundleBeltSlot(CustomStorageContainer container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.container = container;
    }

    @Override
    public boolean mayPlace(final @Nullable ItemStack itemStack) {
        return itemStack != null && container.canPlaceItem(index, itemStack);
    }

    @Override
    public int getMaxStackSize(final @Nullable ItemStack itemStack) {
        if (itemStack == null)
            return 0;
        return container.getMaxStackSize(itemStack);
    }

    @Override
    public boolean isActive() {
        return container.isActive();
    }
}
