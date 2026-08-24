package com.dogika.lel.compat.jei;

import com.dogika.lel.recipe.EssenceCombineRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.List;

public class EssenceCombineCraftingExtension implements ICraftingCategoryExtension<EssenceCombineRecipe> {

    @Override
    public void setRecipe(RecipeHolder<EssenceCombineRecipe> recipeHolder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        EssenceCombineRecipe recipe = recipeHolder.value();

        craftingGridHelper.createAndSetOutputs(builder, List.of(recipe.getResultItem(RegistryAccess.EMPTY)));

        List<List<ItemStack>> inputLists = new ArrayList<>();
        for (var ingredient : recipe.getIngredients()) {
            inputLists.add(List.of(ingredient.getItems()));
        }

        craftingGridHelper.createAndSetInputs(builder, inputLists, 0, 0);
    }
}