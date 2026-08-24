package com.dogika.lel;

import com.dogika.lel.block.PersonalPearlDispenseBehavior;
import com.dogika.lel.item.ModItems;
import com.dogika.lel.item.tab.ModTab;
import com.dogika.lel.recipe.ModRecipes;
import com.dogika.lel.registry.ModComponents;
import com.dogika.lel.registry.ModTriggers;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(LivingExperienceLib.MODID)
public class LivingExperienceLib {

    public static final String MODID = "lel";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LivingExperienceLib(IEventBus modEventBus, ModContainer modContainer) {
        ModComponents.register(modEventBus);
        ModItems.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModTriggers.register(modEventBus);
        ModTab.register(modEventBus);

        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) ->
                e.enqueueWork(PersonalPearlDispenseBehavior::register));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
