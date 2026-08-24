package com.dogika.lel.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record UnbindingRecipe(Ingredient input, ItemStack result) implements Recipe<SingleRecipeInput> {

    public static final MapCodec<UnbindingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(UnbindingRecipe::input),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(UnbindingRecipe::result)
    ).apply(inst, UnbindingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, UnbindingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, UnbindingRecipe::input,
            ItemStack.STREAM_CODEC, UnbindingRecipe::result,
            UnbindingRecipe::new
    );

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.input.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider provider) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return true; }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) { return this.result.copy(); }

    @Override
    public RecipeSerializer<?> getSerializer() { return ModRecipes.UNBINDING_SERIALIZER.get(); }

    @Override
    public RecipeType<?> getType() { return ModRecipes.UNBINDING_TYPE.get(); }
}