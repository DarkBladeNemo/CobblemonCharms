package com.darkbladenemo.cobblemoncharms.common.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record OvalCharmData(float multiplier) {
    public static final Codec<OvalCharmData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("multiplier").forGetter(OvalCharmData::multiplier)
            ).apply(instance, OvalCharmData::new)
    );
}