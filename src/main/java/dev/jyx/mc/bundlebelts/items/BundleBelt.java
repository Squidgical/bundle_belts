package dev.jyx.mc.bundlebelts.items;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import dev.jyx.mc.bundlebelts.BBComponents;
import dev.jyx.mc.bundlebelts.inventory.SizedStorage;
import dev.jyx.mc.bundlebelts.inventory.StorageLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

@org.jspecify.annotations.NullMarked
public class BundleBelt extends Item {
    public BundleBelt(@Nullable Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltip,
        TooltipFlag flag
    ) {
        // debug - delete me
        Item nugget = stack.get(BBComponents.NUGGET_METAL);
        if (nugget != null) {
            tooltip.accept(
                Component.literal(
                    "Buckle: " + nugget.getName(new ItemStack(nugget))
                        .getString()
                )
            );
        }
    }

    public boolean canUnequip(Player player) {
        final SizedStorage bundleBelt = StorageLogic.bundles(player);
        return bundleBelt.isEmpty();
    }
}
