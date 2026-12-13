package dev.jyx.mc.balancedbackpacks.inventory;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BackpackSlot extends Slot {
    private final Player owner;

    public BackpackSlot(Player owner, Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.owner = owner;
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
        return true;
        // return owner.getItemBySlot(EquipmentSlot.CHEST).is(BBItems.BACKPACK);
    }
}
