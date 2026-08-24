package com.dogika.lel.recipe;

import com.dogika.lel.item.ModItems;
import com.dogika.lel.owner.PersonalOwner;
import com.dogika.lel.registry.ModComponents;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

public class EssenceCombineRecipe implements CraftingRecipe {

    public static final PersonalOwner DEMO_OWNER = new PersonalOwner(
            UUID.fromString("00000000-0000-0000-0000-000000000000"),
            "Player"
    );

    public static final MapCodec<EssenceCombineRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("base_ingredient").forGetter(r -> r.baseIngredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.result)
    ).apply(inst, EssenceCombineRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EssenceCombineRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.baseIngredient,
            ItemStack.STREAM_CODEC, r -> r.result,
            EssenceCombineRecipe::new
    );

    private final Ingredient baseIngredient;
    private final ItemStack result;

    public EssenceCombineRecipe(Ingredient baseIngredient, ItemStack result) {
        this.baseIngredient = baseIngredient;
        this.result = result;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        boolean hasOther = false;
        boolean hasEssence = false;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;

            if (stack.is(ModItems.LIVING_EXPERIENCE.get()) && !hasEssence) {
                hasEssence = true;
            } else if (this.baseIngredient.test(stack) && !hasOther) {
                hasOther = true;
            } else {
                return false;
            }
        }
        return hasOther && hasEssence;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            PersonalOwner owner = input.getItem(i).get(ModComponents.OWNER.get());
            if (owner != null) {
                return ownedStack(this.result.getItem(), owner);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ItemStack ownedEssence = ownedStack(ModItems.LIVING_EXPERIENCE.get(), DEMO_OWNER);
        ingredients.add(Ingredient.of(ownedEssence));
        ingredients.add(this.baseIngredient);
        return ingredients;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ownedStack(this.result.getItem(), DEMO_OWNER);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ESSENCE_COMBINE_SERIALIZER.get();
    }

    public static ItemStack ownedStack(Item item, PersonalOwner owner) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModComponents.OWNER.get(), owner);
        stack.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(owner.name()).withStyle(ChatFormatting.GRAY))));
        return stack;
    }
}