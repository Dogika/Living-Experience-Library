package com.dogika.lel.mixin;

import com.dogika.lel.item.tab.CustomCreativeTab;
import com.dogika.lel.item.tab.SectionManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.*;

@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin {

    @Shadow private Collection<ItemStack> displayItems;
    @Shadow private Set<ItemStack> displayItemsSearchTab;

    @WrapMethod(method = "buildContents")
    private void lel$buildContents(final CreativeModeTab.ItemDisplayParameters parameters, final Operation<Void> original) {

        original.call(parameters);

        final CreativeModeTab self = (CreativeModeTab) (Object) this;
        if (self == SectionManager.MY_CUSTOM_TAB.get()) {

            final List<ItemStack> itemsToProcess = new ArrayList<>(this.displayItems);
            final List<ItemStack> newDisplayItems = new LinkedList<>();
            final Set<ItemStack> newSearchItems = new LinkedHashSet<>();

            var lookup = parameters.holders().lookup(SectionManager.TAB_SECTION_KEY);

            if (lookup.isPresent()) {
                var registryLookup = lookup.get();

                SectionManager.SECTIONS.clear();
                registryLookup.listElements().forEach(ref ->
                        SectionManager.SECTIONS.put(ref.key().location(), ref.value())
                );

                CustomCreativeTab.processItems(
                        itemsToProcess,
                        id -> registryLookup.get(ResourceKey.create(SectionManager.TAB_SECTION_KEY, id))
                                .map(net.minecraft.core.Holder.Reference::value)
                                .orElse(null),
                        newDisplayItems::add,
                        newSearchItems::add
                );

                this.displayItems = newDisplayItems;
                this.displayItemsSearchTab = newSearchItems;
            }
        }
    }
}