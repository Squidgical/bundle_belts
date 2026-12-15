package dev.jyx.mc.balancedbackpacks.mixin;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.jyx.mc.balancedbackpacks.items.Backpack;
import dev.jyx.mc.balancedbackpacks.items.BundleBelt;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

@Mixin(ArmorSlot.class)
public abstract class ArmorSlotMixin extends Slot {
    public ArmorSlotMixin(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Inject(cancellable = true, method = "mayPickup(Lnet/minecraft/world/entity/player/Player;)Z", at = {
        @At("HEAD") })
    public void mayPickup(final @NonNull Player player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack itemStack = this.getItem();
        if (itemStack.getItem() instanceof Backpack bp && !bp.canUnequip(player)) {
            cir.setReturnValue(false);
            return;
        }
        if (itemStack.getItem() instanceof BundleBelt bb && !bb.canUnequip(player)) {
            cir.setReturnValue(false);
            return;
        }
    }
}
