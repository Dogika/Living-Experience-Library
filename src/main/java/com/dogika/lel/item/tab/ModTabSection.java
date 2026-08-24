package com.dogika.lel.item.tab;

import com.dogika.lel.LivingExperienceLib;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record ModTabSection(int priority, Title title, ResourceLocation sprite, boolean animateOnHover) implements Comparable<ModTabSection> {
    private static final ResourceLocation DEFAULT_BANNER = ResourceLocation.fromNamespaceAndPath(LivingExperienceLib.MODID, "default_banner");

    public static final Codec<Integer> HEX_COLOR_CODEC = Codec.STRING.xmap(
            str -> {
                if (str.startsWith("0x")) str = str.substring(2);
                else if (str.startsWith("#")) str = str.substring(1);
                return (int) Long.parseLong(str, 16);
            },
            color -> "0x" + Integer.toHexString(color).toUpperCase()
    );

    public static final Codec<ModTabSection> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("priority").orElse(0).forGetter(ModTabSection::priority),
            Title.CODEC.fieldOf("title").forGetter(ModTabSection::title),
            ResourceLocation.CODEC.fieldOf("sprite").orElse(DEFAULT_BANNER).forGetter(ModTabSection::sprite),
            Codec.BOOL.fieldOf("only_animate_on_hover").orElse(false).forGetter(ModTabSection::animateOnHover)
    ).apply(instance, ModTabSection::new));

    @Override
    public int compareTo(@NotNull final ModTabSection other) {
        return Integer.compare(this.priority(), other.priority());
    }

    public record Title(Component text, int color, Optional<Integer> secondaryColor, int background) {
        public static final Codec<Title> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.fieldOf("text").forGetter(Title::text),
                HEX_COLOR_CODEC.fieldOf("color").orElse(0xffffffff).forGetter(Title::color),
                HEX_COLOR_CODEC.optionalFieldOf("secondary_color").forGetter(Title::secondaryColor),
                HEX_COLOR_CODEC.fieldOf("background").orElse(0xaa000000).forGetter(Title::background)
        ).apply(instance, Title::new));
    }
}