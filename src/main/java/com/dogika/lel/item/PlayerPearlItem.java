package com.dogika.lel.item;

import com.dogika.lel.owner.PersonalOwner;
import com.dogika.lel.registry.ModComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PlayerPearlItem extends Item {

    public PlayerPearlItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canGrindstoneRepair(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_PEARL_THROW,
                SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.getCooldowns().addCooldown(this, 20);

        if (level instanceof ServerLevel serverLevel) {
            ThrownEnderpearl pearl = new ThrownEnderpearl(level, player);
            pearl.setItem(stack);
            pearl.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);

            ServerPlayer target = resolveOwner(serverLevel, stack);
            pearl.setOwner(target);

            if (target != null && target != player) {
                pearl.addTag("lel_external_teleport");
            }

            serverLevel.addFreshEntity(pearl);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static ServerPlayer resolveOwner(ServerLevel level, ItemStack stack) {
        PersonalOwner owner = stack.get(ModComponents.OWNER.get());
        return owner == null ? null : level.getServer().getPlayerList().getPlayer(owner.id());
    }
}
