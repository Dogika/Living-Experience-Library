package com.dogika.lel.recipe;

import com.dogika.lel.LivingExperienceLib;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModRecipes {

    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, LivingExperienceLib.MODID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, LivingExperienceLib.MODID);

    public static final Supplier<RecipeSerializer<EssenceCombineRecipe>> ESSENCE_COMBINE_SERIALIZER =
            SERIALIZERS.register("essence_combine", () -> new RecipeSerializer<>() {
                @Override
                public MapCodec<EssenceCombineRecipe> codec() { return EssenceCombineRecipe.CODEC; }
                @Override
                public StreamCodec<RegistryFriendlyByteBuf, EssenceCombineRecipe> streamCodec() { return EssenceCombineRecipe.STREAM_CODEC; }
            });

    public static final Supplier<RecipeType<UnbindingRecipe>> UNBINDING_TYPE = TYPES.register("grindstone_unbinding", () -> new RecipeType<>() {
        @Override
        public String toString() {
            return "grindstone_unbinding";
        }
    });

    public static final Supplier<RecipeSerializer<UnbindingRecipe>> UNBINDING_SERIALIZER = SERIALIZERS.register("grindstone_unbinding", () -> new RecipeSerializer<>() {
        @Override
        public MapCodec<UnbindingRecipe> codec() { return UnbindingRecipe.CODEC; }
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, UnbindingRecipe> streamCodec() { return UnbindingRecipe.STREAM_CODEC; }
    });


    private ModRecipes() {
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        SERIALIZERS.register(modBus);
    }
}
