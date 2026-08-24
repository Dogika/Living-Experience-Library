package com.dogika.lel.item.tab;

import com.dogika.lel.LivingExperienceLib;
import com.dogika.lel.client.ClientOnlyCode;
import com.dogika.lel.item.ModItems;
import com.dogika.lel.registry.ModComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LivingExperienceLib.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LEL_TAB =
            CREATIVE_MODE_TABS.register("lel_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.lel.lel_tab"))
                    .icon(() -> new ItemStack(ModItems.LIVING_EXPERIENCE.get()))
                    .displayItems((parameters, output) -> {
                        ResourceLocation lelSectionId = ResourceLocation.fromNamespaceAndPath(LivingExperienceLib.MODID, "lel_section");

                        for (var item : ModItems.ITEMS.getEntries()) {
                            ItemStack creativeTabItem = new ItemStack(item.get());

                            if (FMLEnvironment.dist == Dist.CLIENT) {
                                ClientOnlyCode.applyClientPlayerOwner(item, creativeTabItem);
                            }

                            creativeTabItem.set(ModComponents.TAB_SECTION_ID.get(), lelSectionId);

                            output.accept(creativeTabItem);
                        }
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}