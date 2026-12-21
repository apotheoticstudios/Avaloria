package io.github.soldierdonkey2.avaloria.bossprogression.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** `data/avaloria/ambush_settings.json`. */
public record AmbushSettings(int checkIntervalTicks, int warningSeconds, int badOmenTicks, double bossBarRange,
                             double newestStageChance) {
    public static final AmbushSettings DEFAULT = new AmbushSettings(2400, 5, 7200, 64, 0.9);

    public static final Codec<AmbushSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("check_interval_ticks", DEFAULT.checkIntervalTicks).forGetter(AmbushSettings::checkIntervalTicks),
            Codec.INT.optionalFieldOf("warning_seconds", DEFAULT.warningSeconds).forGetter(AmbushSettings::warningSeconds),
            Codec.INT.optionalFieldOf("bad_omen_ticks", DEFAULT.badOmenTicks).forGetter(AmbushSettings::badOmenTicks),
            Codec.DOUBLE.optionalFieldOf("boss_bar_range", DEFAULT.bossBarRange).forGetter(AmbushSettings::bossBarRange),
            Codec.DOUBLE.optionalFieldOf("newest_stage_chance", DEFAULT.newestStageChance).forGetter(AmbushSettings::newestStageChance)
    ).apply(i, AmbushSettings::new));
}
