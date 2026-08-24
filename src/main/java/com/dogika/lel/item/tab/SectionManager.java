package com.dogika.lel.item.tab;

import com.dogika.lel.LivingExperienceLib;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = LivingExperienceLib.MODID)
public class SectionManager {
    public static final ResourceKey<Registry<ModTabSection>> TAB_SECTION_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.parse(LivingExperienceLib.MODID + ":tab_sections"));

    public static final Map<ResourceLocation, ModTabSection> SECTIONS = new HashMap<>();

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> MY_CUSTOM_TAB = ModTab.LEL_TAB;

    static ResourceLocation registerSection(ResourceLocation id, ModTabSection section) {
        SectionManager.SECTIONS.put(id, section);
        return id;
    }

    @SubscribeEvent
    public static void onNewDatapackRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(
                TAB_SECTION_KEY,
                ModTabSection.CODEC,
                ModTabSection.CODEC
        );
    }
}