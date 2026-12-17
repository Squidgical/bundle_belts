package dev.jyx.mc.bundlebelts.mixin;

import java.util.List;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.bundlebelts.inventory.BundleBeltSlot;
import dev.jyx.mc.bundlebelts.inventory.SizedStorageContainer;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Shadow
    protected abstract Slot addSlot(final Slot slot);

    @Shadow
    @Final
    public NonNullList<Slot> slots;
    @Unique
    private boolean bundleBelts$slotsAdded;

    private void bundleBelts$applySlots(
        final @NonNull Player player,
        final int left,
        final int top
    ) {
        final SizedStorageContainer bundles = new SizedStorageContainer(
            StorageLogic::bundles,
            player
        );
        final SizedStorageContainer compass = new SizedStorageContainer(
            StorageLogic::compass,
            player
        );
        final SizedStorageContainer mapBook = new SizedStorageContainer(
            StorageLogic::mapBook,
            player
        );
        final SizedStorageContainer clock = new SizedStorageContainer(StorageLogic::clock, player);
        final int gap = 18;
        final int offset = gap + 10;
        final int useTop = top + offset;
        addSlot(new BundleBeltSlot(/**/bundles, 0, left + 0 * 18, useTop));
        addSlot(new BundleBeltSlot(/**/bundles, 1, left + 1 * 18, useTop));
        addSlot(new BundleBeltSlot(/**/bundles, 2, left + 2 * 18, useTop));
        addSlot(new BundleBeltSlot(/**/compass, 0, left + 3 * 18, useTop));
        addSlot(new BundleBeltSlot(/**/mapBook, 0, left + 4 * 18, useTop));
        addSlot(new BundleBeltSlot(/*  */clock, 0, left + 5 * 18, useTop));
        addSlot(new BundleBeltSlot(/**/bundles, 3, left + 6 * 18, useTop));
        addSlot(new BundleBeltSlot(/**/bundles, 4, left + 7 * 18, useTop));
        addSlot(new BundleBeltSlot(/**/bundles, 5, left + 8 * 18, useTop));
    }

    private void bundleBelts$addBundleBeltSlots() {
        if (bundleBelts$slotsAdded)
            return;
        for (Slot slot : slots)
            // first inventory slot
            if (slot.getContainerSlot() != 0)
                continue;
            else if (slot.container instanceof Inventory inventory) {
                bundleBelts$applySlots(inventory.player, slot.x, slot.y);
                bundleBelts$slotsAdded = true;
                return;
            }
    }

    @Inject(method = "setSynchronizer(Lnet/minecraft/world/inventory/ContainerSynchronizer;)V", at = {
        @At("HEAD") })
    public void bundleBelts$setSynchronizer(
        final ContainerSynchronizer synchronizer,
        CallbackInfo ci
    ) {
        bundleBelts$addBundleBeltSlots();
    }

    @Inject(method = "initializeContents(ILjava/util/List;Lnet/minecraft/world/item/ItemStack;)V", at = {
        @At("HEAD") })
    public void bundleBelts$initializeContents(
        final int stateId,
        final List<ItemStack> items,
        final ItemStack carried,
        CallbackInfo ci
    ) {
        bundleBelts$addBundleBeltSlots();
    }
}
