package dev.jyx.mc.bundlebelts.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.bundlebelts.inventory.BundleBeltSlot;
import dev.jyx.mc.bundlebelts.inventory.SizedStorageContainer;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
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
    public void bundleBelts$constructor(
        final Inventory inventory,
        final boolean active,
        final Player owner,
        CallbackInfo ci
    ) {
        if (owner != null) {
            final SizedStorageContainer bundles = new SizedStorageContainer(
                StorageLogic::bundles,
                owner
            );
            final SizedStorageContainer compass = new SizedStorageContainer(
                StorageLogic::compass,
                owner
            );
            final SizedStorageContainer mapBook = new SizedStorageContainer(
                StorageLogic::mapBook,
                owner
            );
            final SizedStorageContainer clock = new SizedStorageContainer(
                StorageLogic::clock,
                owner
            );
            final int gap = 18;
            final int offset = gap + 10;
            final int hotbarAlignedTop = 84 + 58;
            final int top = hotbarAlignedTop + offset;
            final int left = 8;
            addSlot(new BundleBeltSlot(/**/bundles, 0, left + 0 * 18, top));
            addSlot(new BundleBeltSlot(/**/bundles, 1, left + 1 * 18, top));
            addSlot(new BundleBeltSlot(/**/bundles, 2, left + 2 * 18, top));
            addSlot(new BundleBeltSlot(/**/compass, 0, left + 3 * 18, top));
            addSlot(new BundleBeltSlot(/**/mapBook, 0, left + 4 * 18, top));
            addSlot(new BundleBeltSlot(/*  */clock, 0, left + 5 * 18, top));
            addSlot(new BundleBeltSlot(/**/bundles, 3, left + 6 * 18, top));
            addSlot(new BundleBeltSlot(/**/bundles, 4, left + 7 * 18, top));
            addSlot(new BundleBeltSlot(/**/bundles, 5, left + 8 * 18, top));
        }
    }
}
