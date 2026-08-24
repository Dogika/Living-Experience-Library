package com.dogika.lel.recipe;

import com.dogika.lel.LivingExperienceLib;
import com.dogika.lel.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.GrindstoneEvent;

@EventBusSubscriber(modid = LivingExperienceLib.MODID)
public class GrindstoneEvents {

    public static final int XP_PER_LIVING_XP = 10;

    @SubscribeEvent
    public static void onGrindstonePlace(GrindstoneEvent.OnPlaceItem event) {
        ItemStack top = event.getTopItem();
        ItemStack bottom = event.getBottomItem();

        ItemStack boundStack = top.isEmpty() ? bottom : top;
        if (boundStack.isEmpty() || (!top.isEmpty() && !bottom.isEmpty())) {
            return;
        }

        Item baseItem = ModItems.getBaseItemFor(boundStack.getItem());

        if (baseItem != null) {
            event.setOutput(new ItemStack(baseItem, boundStack.getCount()));
            event.setXp(XP_PER_LIVING_XP * boundStack.getCount());
        }
    }
}