package dev.jyx.mc.balancedbackpacks.datagen;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import dev.jyx.mc.balancedbackpacks.BBComponents;
import dev.jyx.mc.balancedbackpacks.BBItems;
import dev.jyx.mc.balancedbackpacks.BBMod;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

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
                backpack(il);
                bundleBelt(il);
            }

            private void backpack(HolderLookup.RegistryLookup<Item> il) {
                for (Item nugget : List
                    .of(Items.IRON_NUGGET, Items.GOLD_NUGGET, Items.COPPER_NUGGET)) {
                    for (DyeColor color : DyeColor.values()) {
                        Item wool = Objects.requireNonNull(Items.WOOL.pick(color));
                        ShapedRecipePattern pattern = ShapedRecipePattern.of(
                            Objects.requireNonNull(
                                Map.<Character, Ingredient>ofEntries(
                                    Map.entry('~', Ingredient.of(Items.TWISTING_VINES)),
                                    Map.entry('#', Ingredient.of(Items.LEATHER)),
                                    Map.entry('.', Ingredient.of(nugget)),
                                    Map.entry('W', Ingredient.of(wool))
                                )
                            ),
                            new String[] { "~ ~", "#.#", "#W#" }
                        );
                        ItemStackTemplate result = new ItemStackTemplate(
                            BBItems.BACKPACK,
                            DataComponentPatch.builder().set(BBComponents.LINING_COLOR, color)
                                .set(BBComponents.NUGGET_METAL, nugget).build()
                        );
                        ShapedRecipe recipe = new ShapedRecipe(
                            RecipeBuilder.createCraftingCommonInfo(true),
                            RecipeBuilder.createCraftingBookInfo(RecipeCategory.TOOLS, "backpack"),
                            pattern,
                            result
                        );
                        ResourceKey<Recipe<?>> key = ResourceKey.create(
                            Registries.RECIPE,
                            BBMod.id(
                                "backpack_" + color.getName() + "_"
                                    + BuiltInRegistries.ITEM.getKey(nugget).getPath()
                            )
                        );
                        var criteria = new RecipeUnlockAdvancementBuilder();
                        criteria.unlockedBy(
                            "twisting_vines_unlock_backpack",
                            this.has(Items.TWISTING_VINES)
                        );
                        criteria.unlockedBy(
                            "bundle_belt_unlock_backpack",
                            this.has(BBItems.BUNDLE_BELT)
                        );
                        AdvancementHolder advancement = criteria
                            .build(output, key, RecipeCategory.TOOLS);
                        output.accept(key, recipe, advancement);
                    }
                }
                dyedItem(BBItems.BACKPACK, "backpack_dye");
            }

            private void bundleBelt(HolderLookup.RegistryLookup<Item> il) {
                for (Item nugget : List
                    .of(Items.IRON_NUGGET, Items.GOLD_NUGGET, Items.COPPER_NUGGET)) {
                    ShapedRecipePattern pattern = ShapedRecipePattern.of(
                        Objects.requireNonNull(
                            Map.<Character, Ingredient>ofEntries(
                                Map.entry('S', Ingredient.of(Items.STRING)),
                                Map.entry('#', Ingredient.of(Items.LEATHER)),
                                Map.entry('.', Ingredient.of(nugget))
                            )
                        ),
                        new String[] { "###", "# #", "S.S" }
                    );
                    ItemStackTemplate result = new ItemStackTemplate(
                        BBItems.BUNDLE_BELT,
                        DataComponentPatch.builder().set(BBComponents.NUGGET_METAL, nugget).build()
                    );
                    ShapedRecipe recipe = new ShapedRecipe(
                        RecipeBuilder.createCraftingCommonInfo(true),
                        RecipeBuilder.createCraftingBookInfo(RecipeCategory.TOOLS, "bundle_belt"),
                        pattern,
                        result
                    );
                    ResourceKey<Recipe<?>> key = ResourceKey.create(
                        Registries.RECIPE,
                        BBMod.id("bundle_belt_" + BuiltInRegistries.ITEM.getKey(nugget).getPath())
                    );
                    var criteria = new RecipeUnlockAdvancementBuilder();
                    criteria.unlockedBy("bundle_unlock_bundle_belt", this.has(Items.BUNDLE));
                    AdvancementHolder advancement = criteria
                        .build(output, key, RecipeCategory.TOOLS);
                    output.accept(key, recipe, advancement);
                }
                dyedItem(BBItems.BUNDLE_BELT, "bundle_belt_dye");
            }
        };
    }

    @Override
    public String getName() {
        return "ModRecipeProvider";
    }
}
