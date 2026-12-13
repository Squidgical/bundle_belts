package dev.jyx.mc.balancedbackpacks.client;

import dev.jyx.mc.balancedbackpacks.client.render.BackpackRenderLayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.EntityTypes;

@org.jspecify.annotations.NullMarked
public class BBClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		LivingEntityRenderLayerRegistrationCallback.EVENT
			.register((entityType, renderer, helper, context) -> {
				if (entityType == EntityTypes.PLAYER
					&& (renderer instanceof AvatarRenderer<?> ar)) {
					helper.register(new BackpackRenderLayer(ar));
				}
			});
	}
}