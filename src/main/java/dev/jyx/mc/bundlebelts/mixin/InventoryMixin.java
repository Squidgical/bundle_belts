package dev.jyx.mc.bundlebelts.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.jyx.mc.bundlebelts.inventory.SizedStorageContainer;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;

@Mixin({ Inventory.class })
public abstract class InventoryMixin {
    @Shadow
    private int selected;
    @Shadow
    @Final
    private NonNullList<ItemStack> items;
    @Shadow
    @Final
    public Player player;

    public InventoryMixin() {
    }

    @Shadow
    public abstract ItemStack getItem(int var1);

    @Inject(method = { "addResource(Lnet/minecraft/world/item/ItemStack;)I" }, at = {
        @At("HEAD") }, cancellable = true)
    private void bundleBelts$addResource(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (player == null)
            return;
        final SizedStorageContainer bundles = new SizedStorageContainer(
            StorageLogic::bundles,
            player
        );
        for (ItemStack bundle : bundles)
            if (bundleBelts$tryBundle(bundle, stack)) {
                cir.setReturnValue(0);
                return;
            }
    }

    @SuppressWarnings("null")
    private boolean bundleBelts$tryBundle(ItemStack bundle, ItemStack stack) {
        if (!bundle.isEmpty() && bundle.getComponents()
            .has(DataComponents.BUNDLE_CONTENTS)) {
            BundleContents bundleComponent = (BundleContents) bundle
                .get(DataComponents.BUNDLE_CONTENTS);
            assert bundleComponent != null;
            for (int i = 0; i < bundleComponent.size(); ++i) {
                ItemStack bundleStack = ((ItemStackTemplate) bundleComponent.items()
                    .get(i)).create();
                BundleContents.Mutable builder = bundleComponent.asMutable();
                if (ItemStack.isSameItemSameComponents(bundleStack, stack)) {
                    builder.tryInsert(stack);
                    bundle.set(DataComponents.BUNDLE_CONTENTS, builder.toImmutable());
                    if (stack.isEmpty()) {
                        return true;
                    }
                    break;
                }
            }
        }
        return false;
    }
}