package dev.jyx.mc.balancedbackpacks;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.jyx.mc.balancedbackpacks.inventory.StorageLogic;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

@org.jspecify.annotations.NullMarked
public class BBMod implements ModInitializer {
	public static final String MOD_ID = "balanced_backpacks";
	public static final Logger LOGGER = Objects.requireNonNull(LoggerFactory.getLogger(MOD_ID));

	@Override
	public void onInitialize() {
		StorageLogic.initialize();
		BBComponents.initialize();
		BBItems.initialize();
		LOGGER.info("Balanced Backpacks initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
