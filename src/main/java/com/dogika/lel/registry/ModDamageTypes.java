package com.dogika.lel.registry;

import com.dogika.lel.LivingExperienceLib;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

public final class ModDamageTypes {

    public static final ResourceKey<DamageType> LIFE_EXTRACTION =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(LivingExperienceLib.MODID, "life_extraction"));

    private ModDamageTypes() {
    }

    public static DamageSource extraction(Entity source) {
        return new DamageSource(source.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(LIFE_EXTRACTION), source);
    }
}

