package dev.jyx.mc.balancedbackpacks.mixin;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.jyx.mc.balancedbackpacks.items.Backpack;
import dev.jyx.mc.balancedbackpacks.items.BundleBelt;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

@Mixin(Equippable.class)
public abstract class EquippableMixin {
    @Shadow
    protected @NonNull EquipmentSlot slot;

    @Shadow
    public abstract boolean canBeEquippedBy(final Holder<EntityType<?>> type);

    @Inject(cancellable = true, method = "swapWithEquipmentSlot(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/InteractionResult;", at = {
        @At("HEAD") })
    public void swapWithEquipmentSlot(
        final ItemStack inHand,
        final Player player,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (!player.canUseSlot(this.slot) || !this.canBeEquippedBy(player.typeHolder())) {
            return;
        }
        ItemStack inEquipmentSlot = player.getItemBySlot(this.slot);
        if (inEquipmentSlot.getItem() instanceof Backpack bp && !bp.canUnequip(player)) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
        if (inEquipmentSlot.getItem() instanceof BundleBelt bb && !bb.canUnequip(player)) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
    }
}