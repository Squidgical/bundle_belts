package dev.jyx.mc.bundlebelts.datagen;

import java.util.concurrent.CompletableFuture;

import dev.jyx.mc.bundlebelts.BBItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

@org.jspecify.annotations.NullMarked
public class BBRecipeProvider extends FabricRecipeProvider {
    public BBRecipeProvider(
        FabricPackOutput output,
        CompletableFuture<HolderLookup.Provider> registriesFuture
    ) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(
        HolderLookup.Provider registries,
        BootstrapContext<Recipe<?>> recipeContext,
        BootstrapContext<Advancement> advancementContext
    ) {
        return new RecipeProvider(recipeContext, advancementContext) {
            @Override
            public void buildRecipes() {
                HolderLookup.RegistryLookup<Item> il = registries.lookupOrThrow(Registries.ITEM);
                bundleBelt(il);
            }

            private void bundleBelt(HolderLookup.RegistryLookup<Item> il) {
                ShapedRecipeBuilder.shaped(il, RecipeCategory.TOOLS, BBItems.BUNDLE_BELT)
                    .define('S', Items.STRING)
                    .define('#', Items.LEATHER)
                    .define('.', Items.GOLD_NUGGET)
                    .pattern("###")
                    .pattern("S.S")
                    .showNotification(true)
                    .unlockedBy("bundle_unlock_bundle_belt", this.has(Items.BUNDLE))
                    .save(output);
                dyedItem(BBItems.BUNDLE_BELT, "bundle_belt_dye");
            }
        };
    }

    @Override
    public String getName() {
        return "ModRecipeProvider";
    }
}
