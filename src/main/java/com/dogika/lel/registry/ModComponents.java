package com.dogika.lel.registry;

import com.dogika.lel.LivingExperienceLib;
import com.dogika.lel.owner.PersonalOwner;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, LivingExperienceLib.MODID);

    private static final StreamCodec<RegistryFriendlyByteBuf, PersonalOwner> OWNER_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodec(UUIDUtil.CODEC), PersonalOwner::id,
            ByteBufCodecs.STRING_UTF8, PersonalOwner::name,
            PersonalOwner::new);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PersonalOwner>> OWNER =
            COMPONENTS.registerComponentType("owner", builder -> builder
                    .persistent(PersonalOwner.CODEC)
                    .networkSynchronized(OWNER_STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> TAB_SECTION_ID =
            COMPONENTS.registerComponentType("tab_section_id", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC)
            );


    private ModComponents() {
    }

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
    }
}
