package dev.jyx.mc.bundlebelts.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.jyx.mc.bundlebelts.inventory.SizedStorage;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.greenjab.fixedminecraft.registry.ModTags;
import net.greenjab.fixedminecraft.registry.registries.GameRuleRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;

@Mixin(Player.class)
public class PlayerMixin {
    @SuppressWarnings("null")
    @Inject(method = "dropEquipment(Lnet/minecraft/server/level/ServerLevel;)V", at = {
        @At("TAIL") })
    private void bundleBelts$dropEquipment(final ServerLevel level, CallbackInfo ci) {
        if (level.getGameRules()
            .get(GameRules.KEEP_INVENTORY))
            return;
        boolean pki = level.getGameRules()
            .get(GameRuleRegistry.PARTIAL_KEEP_INVENTORY);
        Player player = (Player) (Object) this;
        final SizedStorage bundles = StorageLogic.bundles(player);
        final SizedStorage compass = StorageLogic.compass(player);
        final SizedStorage mapBook = StorageLogic.mapBook(player);
        final SizedStorage clock = StorageLogic.clock(player);
        for (int i = 0; i < bundles.size(); i++)
            bundleBelts$handleStack(pki, bundles, i);
        for (int i = 0; i < compass.size(); i++)
            bundleBelts$handleStack(pki, compass, i);
        for (int i = 0; i < mapBook.size(); i++)
            bundleBelts$handleStack(pki, mapBook, i);
        for (int i = 0; i < clock.size(); i++)
            bundleBelts$handleStack(pki, clock, i);
    }

    @SuppressWarnings("null")
    private void bundleBelts$handleStack(
        boolean partialKeepInventory,
        SizedStorage storage,
        int slot
    ) {
        ItemStack stack = storage.getItem(slot);
        if (stack.isEmpty())
            return;
        if (EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP))
            storage.removeStack(slot);
        else if (!partialKeepInventory || !stack.is(ModTags.PARTIAL_KEEP_INVENTORY))
            bundleBelts$drop(storage.removeStack(slot));
    }

    @SuppressWarnings("null")
    public void bundleBelts$drop(ItemStack stack) {
        Player player = (Player) (Object) this;
        ItemEntity drop = player.createItemStackToDrop(stack, true, false);
        if (drop != null) {
            int ticks = (Integer) ((ServerLevel) player.level()).getGameRules()
                .get(GameRuleRegistry.ITEM_DEATH_DESPAWN_TIME) * 20 * 60;
            if (ticks == 0) {
                drop.setUnlimitedLifetime();
            } else {
                ((ItemEntityAccessor) drop).bundleBelts$setAge(6000 - ticks);
            }
            player.level()
                .addFreshEntity(drop);
        }
    }
}
