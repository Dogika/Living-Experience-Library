package com.dogika.lel.block;

import com.dogika.lel.item.ModItems;
import com.dogika.lel.item.PlayerPearlItem;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

public final class PersonalPearlDispenseBehavior extends DefaultDispenseItemBehavior {

    public static void register() {
        DispenserBlock.registerBehavior(ModItems.PLAYER_PEARL.get(), new PersonalPearlDispenseBehavior());
    }

    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        ServerLevel level = source.level();
        Direction facing = source.state().getValue(DispenserBlock.FACING);

        Vec3 center = source.center();
        ThrownEnderpearl pearl = new ThrownEnderpearl(EntityType.ENDER_PEARL, level);
        pearl.setPos(center.x + facing.getStepX() * 0.7, center.y + 0.2 + facing.getStepY() * 0.7, center.z + facing.getStepZ() * 0.7);
        pearl.setItem(stack);
        pearl.setDeltaMovement(facing.getStepX() * 1.1, facing.getStepY() * 1.1 + 0.2, facing.getStepZ() * 1.1);

        ServerPlayer owner = PlayerPearlItem.resolveOwner(level, stack);
        pearl.setOwner(owner);

        if (owner != null) {
            pearl.addTag("lel_external_teleport");
        }

        level.addFreshEntity(pearl);

        stack.shrink(1);
        return stack;
    }
}
