package com.dogika.lel.compat.jei;

import com.dogika.lel.LivingExperienceLib;
import com.dogika.lel.recipe.EssenceCombineRecipe;
import com.dogika.lel.recipe.ModRecipes;
import com.dogika.lel.recipe.UnbindingRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.vanilla.IJeiGrindstoneRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class ModJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(LivingExperienceLib.MODID, "jei_plugin");
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(EssenceCombineRecipe.class, new EssenceCombineCraftingExtension());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) return;
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();
        List<RecipeHolder<UnbindingRecipe>> recipes = recipeManager.getAllRecipesFor(ModRecipes.UNBINDING_TYPE.get());

        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();
        List<IJeiGrindstoneRecipe> grindstoneRecipes = new ArrayList<>();

        for (RecipeHolder<UnbindingRecipe> holder : recipes) {
            UnbindingRecipe recipe = holder.value();

            List<ItemStack> topInputs = new ArrayList<>();
            for (ItemStack rawStack : recipe.input().getItems()) {
                topInputs.add(EssenceCombineRecipe.ownedStack(rawStack.getItem(), EssenceCombineRecipe.DEMO_OWNER));
            }

            IJeiGrindstoneRecipe jeiRecipe = factory.createGrindstoneRecipe(
                    topInputs,
                    List.of(),
                    List.of(recipe.result()),
                    7,
                    9,
                    holder.id()
            );

            grindstoneRecipes.add(jeiRecipe);
        }

        registration.addRecipes(RecipeTypes.GRINDSTONE, grindstoneRecipes);
    }
}