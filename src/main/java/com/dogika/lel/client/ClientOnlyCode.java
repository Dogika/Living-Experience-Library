package com.dogika.lel.client;

import com.dogika.lel.owner.PersonalOwner;
import com.dogika.lel.registry.ModComponents;
import com.dogika.lel.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

public class ClientOnlyCode {

    public static void applyClientPlayerOwner(DeferredHolder<Item, ? extends Item> item, ItemStack creativeTabItem) {
        Minecraft mc = Minecraft.getInstance();

        if (item.is(ModTags.OWNED_ITEMS) && mc.player != null) {
            PersonalOwner owner = new PersonalOwner(mc.player.getUUID(), mc.player.getGameProfile().getName());
            creativeTabItem.set(ModComponents.OWNER.get(), owner);
            creativeTabItem.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(owner.name()).withStyle(ChatFormatting.GRAY))));
        }
    }
}