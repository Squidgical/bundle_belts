package dev.jyx.mc.balancedbackpacks.client.render;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

@org.jspecify.annotations.NullMarked
public class BackpackRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public static final RenderStateDataKey<ItemStackRenderState> BACKPACK_RENDER_STATE = RenderStateDataKey
        .create();
    public static final RenderStateDataKey<ItemStackRenderState> CLOCK_RENDER_STATE = RenderStateDataKey
        .create();
    public static final RenderStateDataKey<ItemStackRenderState> COMPASS_RENDER_STATE = RenderStateDataKey
        .create();

    public BackpackRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        @Nullable AvatarRenderState state,
        float yRot,
        float xRot
    ) {
        if (state == null) {
            return;
        }
        ItemStackRenderState backpack = state.getData(BACKPACK_RENDER_STATE);
        if (backpack == null || backpack.isEmpty()) {
            return;
        }
        // todo: add potion and enchanted book items - need to send over the state
        ItemStackRenderState clock = state.getData(CLOCK_RENDER_STATE);
        ItemStackRenderState compass = state.getData(COMPASS_RENDER_STATE);
        poseStack.pushPose();
        getParentModel().body.translateAndRotate(poseStack);
        // todo: map book model component should only show when map book slot occupied
        {
            poseStack.translate(0.0F, 0.25F, 0.3F);
            poseStack.scale(1F, -1F, -1F);
            poseStack.rotateDegrees(Axis.YP, 180.0F);
            backpack.submit(
                poseStack,
                submitNodeCollector,
                lightCoords,
                OverlayTexture.NO_OVERLAY,
                state.outlineColor
            );
        }
        // todo: place compass here, move clock to other side
        if (clock != null && !clock.isEmpty()) {
            poseStack.translate(-0.31875F, 0.05F, -0.05F);
            poseStack.scale(0.25F, 0.25F, 0.25F);
            poseStack.rotateDegrees(Axis.YP, 90.0F);
            clock.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
        poseStack.popPose();
    }
}
