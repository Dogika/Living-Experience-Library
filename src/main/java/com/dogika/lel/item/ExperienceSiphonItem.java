package com.dogika.lel.item;

import com.dogika.lel.owner.PersonalOwner;
import com.dogika.lel.registry.ModComponents;
import com.dogika.lel.registry.ModDamageTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

import java.util.List;

public class ExperienceSiphonItem extends Item {

    private static final int MAX_USE_TICKS = 24000;
    private static final int BASE_INTERVAL = 20;
    private static final int STEP = 2;
    private static final int MIN_INTERVAL = 4;

    public ExperienceSiphonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_TICKS;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) {
            return;
        }
        int ticksUsed = MAX_USE_TICKS - remainingUseDuration;
        int before = pulsesCompletedBy(ticksUsed - 1);
        int now = pulsesCompletedBy(ticksUsed);
        for (int i = before; i < now; i++) {
            firePulse(player);
        }
    }

    private static int pulsesCompletedBy(int ticksUsed) {
        if (ticksUsed < 0) {
            return 0;
        }
        int count = 0;
        int elapsed = 0;
        while (true) {
            int interval = Math.max(MIN_INTERVAL, BASE_INTERVAL - count * STEP);
            if (elapsed + interval > ticksUsed) {
                break;
            }
            elapsed += interval;
            count++;
        }
        return count;
    }

    private static void firePulse(ServerPlayer player) {
        ItemStack essence = new ItemStack(ModItems.LIVING_EXPERIENCE.get());
        String name = player.getGameProfile().getName();
        essence.set(ModComponents.OWNER.get(), new PersonalOwner(player.getUUID(), name));
        essence.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(name).withStyle(ChatFormatting.GRAY))));
        if (!player.getInventory().add(essence)) {
            player.drop(essence, false);
        }

        player.hurt(ModDamageTypes.extraction(player), 1.0F);
        player.invulnerableTime = 0;

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.6F);
    }
}
