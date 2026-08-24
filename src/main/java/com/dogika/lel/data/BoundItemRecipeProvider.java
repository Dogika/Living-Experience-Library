package com.dogika.lel.data;

import com.dogika.lel.item.ModItems;
import com.dogika.lel.recipe.EssenceCombineRecipe;
import com.dogika.lel.recipe.UnbindingRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

public class BoundItemRecipeProvider extends RecipeProvider {

    public BoundItemRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ModItems.BOUND_ITEMS.forEach((boundItemDef, baseItemSupplier) -> {
            Item boundItem = boundItemDef.get();
            String pathName = boundItemDef.getId().getPath();
            Item baseItem = baseItemSupplier.get();

            ResourceLocation bindId = ResourceLocation.fromNamespaceAndPath("lel", pathName + "_binding");
            EssenceCombineRecipe bindRecipe = new EssenceCombineRecipe(
                    Ingredient.of(baseItem),
                    new ItemStack(boundItem)
            );
            output.accept(bindId, bindRecipe, null);

            ResourceLocation unbindId = ResourceLocation.fromNamespaceAndPath("lel", pathName + "_unbinding");
            UnbindingRecipe unbindRecipe = new UnbindingRecipe(
                    Ingredient.of(boundItem),
                    new ItemStack(baseItem)
            );
            output.accept(unbindId, unbindRecipe, null);
        });
    }
}