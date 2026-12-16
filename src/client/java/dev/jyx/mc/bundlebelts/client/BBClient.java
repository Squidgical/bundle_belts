package dev.jyx.mc.bundlebelts.client;

import java.util.Objects;

import dev.jyx.mc.bundlebelts.BBMod;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@org.jspecify.annotations.NullMarked
public class BBClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HudElementRegistry.attachElementAfter(
			VanillaHudElements.HOTBAR,
			BBMod.id(""),
			(graphics, deltaTracker) -> {
				Player player = Objects.requireNonNull(Minecraft.getInstance().player);
				final int center = graphics.guiWidth() / 2;
				final int hotbarRight = center + 91;
				final int hotbarAlignedTop = graphics.guiHeight() - 19;
				int offset = 4;
				ItemStack compass = StorageLogic.compass(player)
					.getItem(0);
				graphics.item(player, compass, hotbarRight + offset, hotbarAlignedTop, 0);
				offset += 20;
				ItemStack clock = StorageLogic.clock(player)
					.getItem(0);
				graphics.item(player, clock, hotbarRight + offset, hotbarAlignedTop, 0);
			}
		);
	}
}