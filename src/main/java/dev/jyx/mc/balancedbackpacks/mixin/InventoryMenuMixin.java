package dev.jyx.mc.balancedbackpacks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.balancedbackpacks.inventory.BackpackSlot;
import dev.jyx.mc.balancedbackpacks.inventory.SizedStorage;
import dev.jyx.mc.balancedbackpacks.inventory.StorageLogic;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.MenuType;

@Mixin(targets = "net.minecraft.world.inventory.InventoryMenu")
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
            final SizedStorage general = StorageLogic.general(owner);
            final int gap = 18;
            final int offset = gap + 10; // guess for now, can tweak
            final int left = 152 + offset;
            final int top = 84;
            int slot = 0;
            for (int y = 0; y < 3; y++) {
                for (int x = 0; x < 3; x++) {
                    addSlot(
                        new BackpackSlot(
                            owner,
                            general.getContainer(),
                            slot++,
                            left + x * gap,
                            top + y * gap
                        )
                    );
                }
            }
            final int hotbarAlignedTop = top + 58;
            final SizedStorage mapBook = StorageLogic.mapBook(owner);
            addSlot(
                new BackpackSlot(
                    owner,
                    mapBook.getContainer(),
                    0,
                    left /*+ 0 * gap*/,
                    hotbarAlignedTop
                )
            );
            final SizedStorage clock = StorageLogic.clock(owner);
            addSlot(
                new BackpackSlot(
                    owner,
                    clock.getContainer(),
                    0,
                    left + /*1 * */ gap,
                    hotbarAlignedTop
                )
            );
            final SizedStorage compass = StorageLogic.compass(owner);
            addSlot(
                new BackpackSlot(owner, compass.getContainer(), 0, left + 2 * gap, hotbarAlignedTop)
            );
        }
    }
}
