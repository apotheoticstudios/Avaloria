package io.github.soldierdonkey2.avaloria.bossguidance;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.soldierdonkey2.avaloria.bossprogression.data.Requirements;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * One boss guidance popup, from {@code data/<ns>/boss_guidance/<name>.json}; its ID is the file ID.
 * The shared {@link Requirements} fields ({@code requires}, {@code requires_any}) are inlined.
 * See docs/features/boss-guidance.md.
 */
public record Guidance(String title, String subtitle, Optional<String> chat, ResourceLocation sound,
                       int delayTicks, boolean once, Requirements requirements) {
    public static final ResourceLocation DEFAULT_SOUND = new ResourceLocation("minecraft", "ui.toast.challenge_complete");
    public static final int DEFAULT_DELAY = 80;

    public static final Codec<Guidance> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("title").forGetter(Guidance::title),
            Codec.STRING.fieldOf("subtitle").forGetter(Guidance::subtitle),
            Codec.STRING.optionalFieldOf("chat").forGetter(Guidance::chat),
            ResourceLocation.CODEC.optionalFieldOf("sound", DEFAULT_SOUND).forGetter(Guidance::sound),
            Codec.intRange(0, 1200).optionalFieldOf("delay_ticks", DEFAULT_DELAY).forGetter(Guidance::delayTicks),
            Codec.BOOL.optionalFieldOf("once", true).forGetter(Guidance::once),
            Requirements.MAP_CODEC.forGetter(Guidance::requirements)
    ).apply(i, Guidance::new));

    /** The chat copy: {@code chat}, or the subtitle if there is none. */
    public String chatText() {
        return chat.orElse(subtitle);
    }
}
