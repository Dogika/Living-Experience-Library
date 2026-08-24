package com.dogika.lel.owner;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

public record PersonalOwner(UUID id, String name) {
    public static final Codec<PersonalOwner> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("Id").forGetter(PersonalOwner::id),
            Codec.STRING.fieldOf("Name").forGetter(PersonalOwner::name)
    ).apply(i, PersonalOwner::new));
}
