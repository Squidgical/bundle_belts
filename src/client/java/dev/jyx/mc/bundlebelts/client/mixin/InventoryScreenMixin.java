package dev.jyx.mc.bundlebelts.client.mixin;

import java.util.Objects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.bundlebelts.inventory.SizedStorageContainer;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {
    public InventoryScreenMixin(
        InventoryMenu menu,
        RecipeBookComponent<?> recipeBookComponent,
        Inventory inventory,
        Component title
    ) {
        super(menu, recipeBookComponent, inventory, title);
    }

    @Inject(method = "extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = {
        @At("HEAD") })
    public void bundleBelts$extractBackground(
        final GuiGraphicsExtractor graphics,
        final int mouseX,
        final int mouseY,
        final float a,
        CallbackInfo ci
    ) {
        Player player = Objects.requireNonNull(Minecraft.getInstance().player);
        if (!new SizedStorageContainer(StorageLogic::bundles, player).isActive())
            return;
        final int offset = 28;
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            INVENTORY_LOCATION,
            leftPos,
            topPos + offset,
            0.0F,
            0.0F,
            this.imageWidth,
            this.imageHeight,
            256,
            256
        );
    }
}
