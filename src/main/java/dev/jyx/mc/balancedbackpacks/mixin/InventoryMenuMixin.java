package dev.jyx.mc.balancedbackpacks.mixin;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.balancedbackpacks.inventory.BackpackSlot;
import dev.jyx.mc.balancedbackpacks.inventory.BundleBeltSlot;
import dev.jyx.mc.balancedbackpacks.inventory.SizedStorageContainer;
import dev.jyx.mc.balancedbackpacks.inventory.StorageLogic;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractCraftingMenu {
    public InventoryMenuMixin(MenuType<?> menuType, int containerId, int width, int height) {
        super(menuType, containerId, width, height);
    }

    @Inject(method = "<init>", at = { @At("TAIL") })
    public void constructor(
        final Inventory inventory,
        final boolean active,
        final Player owner,
        CallbackInfo ci
    ) {
        if (owner != null) {
            backpackSlots(owner);
            bundleBeltSlots(owner);
        }
    }

    private void backpackSlots(@NonNull Player owner) {
        final SizedStorageContainer general = new SizedStorageContainer(
            StorageLogic::backpackGeneral,
            owner
        );
        final int gap = 18;
        final int offset = gap + 10;
        final int left = 152 + offset;
        final int top = 84;
        int slot = 0;
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 3; x++)
                addSlot(new BackpackSlot(general, slot++, left + x * gap, top + y * gap));
        final int hotbarAlignedTop = top + 58;
        final SizedStorageContainer mapBook = new SizedStorageContainer(
            StorageLogic::backpackMapBook,
            owner
        );
        addSlot(new BackpackSlot(mapBook, 0, left /* + 0 * gap */, hotbarAlignedTop));
        final SizedStorageContainer clock = new SizedStorageContainer(
            StorageLogic::backpackClock,
            owner
        );
        addSlot(new BackpackSlot(clock, 0, left + /* 1 * */ gap, hotbarAlignedTop));
        final SizedStorageContainer compass = new SizedStorageContainer(
            StorageLogic::backpackCompass,
            owner
        );
        addSlot(new BackpackSlot(compass, 0, left + 2 * gap, hotbarAlignedTop));
    }

    private void bundleBeltSlots(@NonNull Player owner) {
        final SizedStorageContainer bundleBelt = new SizedStorageContainer(
            StorageLogic::bundleBelt,
            owner
        );
        final int gap = 18;
        final int offset = gap + 10;
        final int hotbarAlignedTop = 84 + 58;
        final int top = hotbarAlignedTop + offset;
        final int left = 8;
        for (int x = 0; x < 9; ++x)
            addSlot(new BundleBeltSlot(bundleBelt, x, left + x * 18, top));
    }
}
