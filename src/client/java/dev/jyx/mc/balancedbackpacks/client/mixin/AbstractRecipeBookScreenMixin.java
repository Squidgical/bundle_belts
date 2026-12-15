package dev.jyx.mc.balancedbackpacks.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.jyx.mc.balancedbackpacks.BBMod;
import dev.jyx.mc.balancedbackpacks.inventory.BackpackSlot;
import dev.jyx.mc.balancedbackpacks.inventory.BundleBeltSlot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin<T extends AbstractContainerMenu>
    extends AbstractContainerScreen<T> {
    public AbstractRecipeBookScreenMixin(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(cancellable = true, method = "hasClickedOutside(DDII)Z", at = { @At("HEAD") })
    protected void hasClickedOutside(
        final double mx,
        final double my,
        final int xo,
        final int yo,
        CallbackInfoReturnable<Boolean> cir
    ) {
        BBMod.LOGGER.info("hasClickedOutside -> " + cir.getReturnValue());
        final double lx = mx - xo;
        final double ly = my - yo;
        for (Slot slot : this.menu.slots)
            if (slot instanceof BundleBeltSlot bbs && bbs.isActive() && ly >= bbs.y
                && ly < bbs.y + 18 && lx >= bbs.x && lx < bbs.x + 18) {
                cir.setReturnValue(false);
                break;
            } else if (slot instanceof BackpackSlot bps && bps.isActive() && ly >= bps.y
                && ly < bps.y + 18 && lx >= bps.x && lx < bps.x + 18) {
                cir.setReturnValue(false);
                break;
            }
    }
}
