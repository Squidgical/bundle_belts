package dev.jyx.mc.balancedbackpacks;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

@org.jspecify.annotations.NullMarked
public class BBItemIds {
	public static ResourceKey<Item> create(String name) {
		return ResourceKey.create(Registries.ITEM, BBMod.id(name));
	}

	public static final ResourceKey<Item> BACKPACK = create("backpack");
	public static final ResourceKey<Item> BUNDLE_BELT = create("bundle_belt");
}