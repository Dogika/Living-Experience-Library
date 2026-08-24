package com.dogika.lel.item;

import com.dogika.lel.LivingExperienceLib;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LivingExperienceLib.MODID);

    public static final Map<DeferredItem<?>, Supplier<? extends Item>> BOUND_ITEMS = new HashMap<>();

    public static final DeferredItem<ExperienceSiphonItem> EXPERIENCE_SIPHON = ITEMS.registerItem(
            "experience_siphon", ExperienceSiphonItem::new, new Item.Properties()
                    .stacksTo(1)
    );

    public static final DeferredItem<Item> LIVING_EXPERIENCE = ITEMS.registerSimpleItem(
            "living_experience", new Item.Properties()
                    .stacksTo(64)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
    );

    public static final DeferredItem<PlayerPearlItem> PLAYER_PEARL = registerBoundItem(ITEMS,
            "player_pearl", PlayerPearlItem::new, () -> Items.ENDER_PEARL,
            new Item.Properties()
                    .stacksTo(16)
    );

    public static <T extends Item> DeferredItem<T> registerBoundItem(DeferredRegister.Items items, String name, Function<Item.Properties, T> factory, Supplier<? extends Item> baseItemSupplier, Item.Properties props) {
        DeferredItem<T> item = items.register(name, () -> factory.apply(props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
        BOUND_ITEMS.put(item, baseItemSupplier);
        return item;
    }

    public static <T extends Item> DeferredItem<T> registerBoundItem(DeferredRegister.Items items, String name, Function<Item.Properties, T> factory, Supplier<? extends Item> baseItemSupplier) {
        return registerBoundItem(items, name, factory, baseItemSupplier, new Item.Properties());
    }

    public static DeferredItem<Item> registerSimpleBoundItem(DeferredRegister.Items items, String name, Supplier<? extends Item> baseItemSupplier, Item.Properties props) {
        return registerBoundItem(items, name, Item::new, baseItemSupplier, props);
    }

    public static DeferredItem<Item> registerSimpleBoundItem(DeferredRegister.Items items, String name, Supplier<? extends Item> baseItemSupplier) {
        return registerBoundItem(items, name, Item::new, baseItemSupplier, new Item.Properties());
    }

    public static Item getBaseItemFor(Item inputItem) {
        for (var entry : BOUND_ITEMS.entrySet()) {
            if (entry.getKey().get() == inputItem) {
                return entry.getValue().get();
            }
        }
        return null;
    }

    private ModItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}