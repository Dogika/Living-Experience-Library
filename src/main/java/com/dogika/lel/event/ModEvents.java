package com.dogika.lel.event;

import com.dogika.lel.LivingExperienceLib;
import com.dogika.lel.item.ModItems;
import com.dogika.lel.registry.ModTriggers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.Iterator;

import static com.dogika.lel.recipe.GrindstoneEvents.XP_PER_LIVING_XP;

@EventBusSubscriber(modid = LivingExperienceLib.MODID)
public class ModEvents {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;
        if (!(player.level() instanceof ServerLevel serverLevel))
            return;

        int bonusXp = 0;
        Iterator<ItemEntity> iterator = event.getDrops().iterator();

        while (iterator.hasNext()) {
            ItemEntity itemEntity = iterator.next();
            ItemStack stack = itemEntity.getItem();

            if (stack.is(ModItems.LIVING_EXPERIENCE)) {
                bonusXp += XP_PER_LIVING_XP * stack.getCount();
                iterator.remove();
                continue;
            }

            if (ModItems.getBaseItemFor(stack.getItem()) instanceof Item baseItem) {
                bonusXp += XP_PER_LIVING_XP * stack.getCount();
                itemEntity.setItem(stack.transmuteCopy(baseItem));
            }

        }

        if (bonusXp > 0)
            ExperienceOrb.award(serverLevel, player.position(), bonusXp);
    }

    @SubscribeEvent
    public static void onPearlTeleport(EntityTeleportEvent.EnderPearl event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (event.getPearlEntity().getTags().contains("lel_external_teleport")) {
                ModTriggers.EXTERNAL_PEARL.get().trigger(player);
            }
        }
    }
}