package dev.jyx.mc.balancedbackpacks.inventory;

import net.minecraft.advancements.predicates.ItemPredicate;

/**
 * Rules for custom storage
 * 
 * Custom storage will typically ignore maxCapacity and fixedSlots if either or both are not
 * relevant to the storage type. By convention, set these to `0`.
 * @param allowed
 * @param maxCapacity
 * @param fixedSlots
 */
public record StorageRule(ItemPredicate allowed, int maxCapacity, int fixedSlots) {
}
