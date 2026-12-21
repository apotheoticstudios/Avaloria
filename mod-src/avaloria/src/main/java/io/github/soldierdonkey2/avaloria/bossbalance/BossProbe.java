package io.github.soldierdonkey2.avaloria.bossbalance;

import com.mojang.brigadier.CommandDispatcher;
import io.github.soldierdonkey2.avaloria.Avaloria;
import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuning;
import io.github.soldierdonkey2.avaloria.bossbalance.data.BossTuningData;
import java.util.Comparator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Dev command {@code /bossbalance probe [on|off]} (permission 2): prints the nearest boss's applied stats and,
 * while on, logs every hurt event a boss deals or takes, with damage type, entities, the boss's state and the
 * final amount. See docs/features/boss-balance.md.
 */
public final class BossProbe {
    private BossProbe() {}

    private static volatile boolean logging;

    public static boolean logging() {
        return logging;
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("bossbalance").requires(s -> s.hasPermission(2))
                .then(Commands.literal("probe")
                        .executes(ctx -> probe(ctx.getSource()))
                        .then(Commands.literal("on").executes(ctx -> setLogging(ctx.getSource(), true)))
                        .then(Commands.literal("off").executes(ctx -> setLogging(ctx.getSource(), false)))));
    }

    private static int setLogging(CommandSourceStack source, boolean on) {
        logging = on;
        source.sendSuccess(() -> Component.literal("[BossBalance] hit logging " + (on ? "on" : "off") + " (logs/latest.log)"), true);
        return 1;
    }

    private static int probe(CommandSourceStack source) {
        Vec3 at = source.getPosition();
        LivingEntity boss = source.getLevel().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(64),
                        e -> BossTuningData.get(e.getType()) != null && e.isAlive())
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(at))).orElse(null);
        if (boss == null) {
            source.sendFailure(Component.literal("[BossBalance] no boss with a boss_tuning file within 64 blocks"));
            return 0;
        }
        String text = describe(boss);
        Avaloria.LOGGER.info("[BossBalance] probe: {}", text);
        source.sendSuccess(() -> Component.literal("[BossBalance] " + text), false);
        return 1;
    }

    static String describe(LivingEntity boss) {
        BossTuning tuning = BossTuningData.get(boss.getType());
        return String.format("%s file=%s tuned=%s health=%.1f/%.1f armor=%s toughness=%s attack=%s state=%s",
                ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()), tuning == null ? "none" : tuning.file(),
                BossDefences.isTuned(boss), boss.getHealth(), boss.getMaxHealth(), base(boss, Attributes.ARMOR),
                base(boss, Attributes.ARMOR_TOUGHNESS), base(boss, Attributes.ATTACK_DAMAGE), BossStates.state(boss));
    }

    private static String base(LivingEntity e, Attribute attribute) {
        AttributeInstance a = e.getAttribute(attribute);
        return a == null ? "-" : a.getBaseValue() == a.getValue() ? fmt(a.getValue()) : fmt(a.getBaseValue()) + "(" + fmt(a.getValue()) + ")";
    }

    private static String fmt(double v) {
        return String.format("%.2f", v);
    }

    /** Logs hurt events involving a boss while logging is on (lowest priority: the final amount). */
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!logging || event.getEntity().level().isClientSide()) return;
        DamageSource source = event.getSource();
        LivingEntity victim = event.getEntity();
        Entity attacker = source.getEntity();
        Entity direct = source.getDirectEntity();
        boolean involves = BossTuningData.get(victim.getType()) != null
                || attacker != null && BossTuningData.get(attacker.getType()) != null
                || direct != null && BossTuningData.get(direct.getType()) != null;
        if (!involves) return;
        Avaloria.LOGGER.info("[BossBalance] hit: victim={} type={} attacker={} direct={} state={} amount={}",
                id(victim), source.typeHolder().unwrapKey().map(k -> k.location().toString()).orElse("?"),
                id(attacker), id(direct), attacker instanceof LivingEntity l ? BossStates.state(l) : "-", event.getAmount());
    }

    private static String id(Entity e) {
        return e == null ? "-" : String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()));
    }
}
