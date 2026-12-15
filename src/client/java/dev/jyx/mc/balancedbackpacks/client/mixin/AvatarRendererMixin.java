package dev.jyx.mc.balancedbackpacks.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.balancedbackpacks.BBItems;
import dev.jyx.mc.balancedbackpacks.client.render.BackpackRenderLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = {
        @At("TAIL") })
    private void bb$extractBackpack(
        Avatar avatar,
        AvatarRenderState state,
        float tick,
        CallbackInfo ci
    ) {
        // todo: see ../render/BackpackRenderLayer.java for missing data
        state.setData(BackpackRenderLayer.BACKPACK_RENDER_STATE, null);
        if (!(avatar instanceof Player player)) {
            return;
        }
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!stack.is(BBItems.BACKPACK)) {
            return;
        }
        // backpack
        ItemStackRenderState backpackRenderState = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver()
            .updateForLiving(backpackRenderState, stack, ItemDisplayContext.NONE, player);
        state.setData(BackpackRenderLayer.BACKPACK_RENDER_STATE, backpackRenderState);
        // clock
        ItemStackRenderState clockRenderState = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForLiving(
            clockRenderState,
            new ItemStack(Items.CLOCK),
            ItemDisplayContext.NONE,
            player
        );
        // todo : only if backpack clock slot occupied
        state.setData(BackpackRenderLayer.CLOCK_RENDER_STATE, clockRenderState);
        // book
        // todo : if backpack map book slot occupied, set show book to true, else to false
    }
}
