package dev.jyx.mc.bundlebelts.client.mixin;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.jyx.mc.bundlebelts.inventory.BundleBeltSlot;
import dev.jyx.mc.bundlebelts.inventory.SizedStorageContainer;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.DyedItemColor;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends @NonNull AbstractContainerMenu>
    extends Screen {
    @SuppressWarnings("null")
    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    @Final
    protected T menu;
    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;
    @Shadow
    protected int imageWidth;
    @Shadow
    protected int imageHeight;

    @Inject(cancellable = true, method = "hasClickedOutside(DDII)Z", at = { @At("HEAD") })
    protected void bundleBelts$hasClickedOutside(
        final double mx,
        final double my,
        final int xo,
        final int yo,
        CallbackInfoReturnable<Boolean> cir
    ) {
        final double lx = mx - xo;
        final double ly = my - yo;
        for (Slot slot : this.menu.slots)
            if (slot instanceof BundleBeltSlot bbs && bbs.isActive() && ly >= bbs.y
                && ly < bbs.y + 18 && lx >= bbs.x && lx < bbs.x + 18) {
                cir.setReturnValue(false);
                break;
            }
    }

    private void bundleBelts$applyGui(
        GuiGraphicsExtractor graphics,
        int left,
        int top,
        int width,
        int height
    ) {
        Player player = Objects.requireNonNull(Minecraft.getInstance().player);
        if (player.isCreative())
            return;
        if (!new SizedStorageContainer(StorageLogic::bundles, player).isActive())
            return;
        int tint = DyedItemColor
            .getOrDefault(player.getItemBySlot(EquipmentSlot.LEGS), DyedItemColor.LEATHER_COLOR);
        final int r = ARGB.red(tint);
        final int g = ARGB.green(tint);
        final int b = ARGB.blue(tint);
        final int gray = (Math.max(r, Math.max(g, b)) + Math.min(r, Math.min(g, b))) / 2;
        tint = ARGB.srgbLerp(0.5F, ARGB.color(255, gray, gray, gray), tint);
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            Identifier.withDefaultNamespace("textures/gui/container/horse.png"),
            left,
            top,
            0.0F,
            0.0F,
            width,
            height,
            256,
            256,
            tint
        );
    }

    // @Inject(method = "extractContents(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = {
    //     @At("HEAD") })
    @Override
    public void extractBackground(
        final @NonNull GuiGraphicsExtractor graphics,
        final int mouseX,
        final int mouseY,
        final float a
        // CallbackInfo ci
    ) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        for (Slot slot : this.menu.slots)
            if (slot instanceof BundleBeltSlot bbs && bbs.isActive()) {
                final int left = leftPos + bbs.x - 8;
                final int top = topPos + bbs.y - 142;
                final int width = 176;
                final int height = 166;
                bundleBelts$applyGui(graphics, left, top, width, height);
                break;
            }
    }
}
