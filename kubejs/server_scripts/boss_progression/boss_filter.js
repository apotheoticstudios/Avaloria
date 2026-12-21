// Bad Omen ambushes. Being moved to the core mod (docs/features/boss-progression.md).
const BossMob = Java.loadClass('net.minecraft.world.entity.Mob');
const BossSpawnType = Java.loadClass('net.minecraft.world.entity.MobSpawnType');
const BossHeightmap = Java.loadClass('net.minecraft.world.level.levelgen.Heightmap$Types');
const BossEffects = Java.loadClass('net.minecraft.world.effect.MobEffects');

// The spawn filter, banned and ritual-only bosses and Luminous unlocks live in the core mod
// (docs/features/boss-progression.md).

// Configurable ambush system settings
const AMBUSH_CHECK_COOLDOWN = 2400; // 2 minutes in ticks (20 ticks = 1 second)
const WARNING_COUNTDOWN_TIME = 5; // 5 seconds warning structure countdown
const BOSSBAR_DESPAWN_DISTANCE = 64; // Distance at which boss bar disappears if player runs away
const AMBUSH_OMEN_DURATION = 7200; // 6 minutes
const LATEST_UNLOCKED_BOSS_CHANCE = 0.90; // Strongly prefer the newest undefeated progression stage

// Bosses that should replace natural spawns with a 5-second countdown warning structure
// NOTE: 'prereq' can now be a single string OR an array of strings!
const GRID_BOSSES_CONFIG = [
    { boss: 'opposing_force:guzzler', biome: '#kubejs:wildlife_spawns/wetlands', prereq: 'theinkarena:ink_titan', color: 'green', stage: 1 },
    { boss: 'opposing_force:skyvern', biome: '#kubejs:wildlife_spawns/jungles_tropics', prereq: 'opposing_force:guzzler', color: 'blue', stage: 2 },
    { boss: 'saintsdragons:volitans', biome: '#kubejs:wildlife_spawns/volitans', prereq: "opposing_force:skyvern", color: 'blue', stage: 3 },
    { boss: 'saintsdragons:raevyx', biome: '#kubejs:wildlife_spawns/flower_meadows', prereq: 'saintsdragons:volitans', color: 'red', stage: 4 },
    { boss: 'saintsdragons:varasuchus', biome: '#kubejs:wildlife_spawns/flower_meadows', prereq: 'saintsdragons:volitans', color: 'purple', stage: 4 },
    { boss: 'monsterexpansion:ignathos', biome: '#kubejs:wildlife_spawns/arid_wildlands', prereq: ["luminous_beasts:the_scarecrow", "luminous_nether:basalt_executioner"], color: 'red', stage: 5 },
    { boss: 'monsterexpansion:rakoth', biome: '#kubejs:wildlife_spawns/arid_wildlands', prereq: 'foolish:astralis', color: 'yellow', stage: 6 },
    { boss: 'monsterexpansion:skrythe', biome: '#kubejs:wildlife_spawns/mountain_peaks', prereq: 'foolish:astralis', color: 'white', stage: 6 },
    { boss: 'monsterexpansion:leivekilth', biome: '#kubejs:wildlife_spawns/cold_waters', prereq: 'foolish:end_knight', color: 'blue', stage: 7 }
];

/**
 * Custom function to spawn a restricted boss safely.
 */
global.spawnCustomBoss = (level, entityId, x, y, z) => {
    console.log(`[BossSystem] Spawning custom managed boss: ${entityId} at [${Math.floor(x)}, ${Math.floor(y)}, ${Math.floor(z)}]`);
    let entity = level.createEntity(entityId);
    if (entity) {
        entity.setPosition(x, y, z);
        entity.persistentData.putBoolean('allow_boss_spawn', true);

        // Modded mobs such as Skyvern build their body segments and combat data here.
        // createEntity().spawn() skips this initialization entirely.
        if (entity instanceof BossMob) {
            try {
                entity.finalizeSpawn(
                    level,
                    level.getCurrentDifficultyAt(entity.blockPosition()),
                    BossSpawnType.EVENT,
                    null,
                    null
                );
            } catch (error) {
                console.error(`[BossSystem] Failed to initialize ${entityId}: ${error}`);
                return null;
            }
        }

        if (level.addFreshEntity(entity)) {
            return entity;
        }

        console.error(`[BossSystem] Failed to add initialized entity to the level: ${entityId}`);
        return null;
    }
    console.error(`[BossSystem] Failed to create entity object for: ${entityId}`);
    return null;
};

function getAmbushSpawnPosition(player, bossId) {
    const pos = player.blockPosition();
    let y = pos.getY();

    if (bossId === 'opposing_force:skyvern') {
        const level = player.level;
        const canopy = level.getHeight(BossHeightmap.MOTION_BLOCKING, pos.getX(), pos.getZ());
        const ceiling = level.getMaxBuildHeight() - 8;
        // Use the top of the canopy even when the player is deep below it.
        y = Math.min(ceiling, Math.max(canopy + 12, y + 24));
        if (y < canopy + 4) return null;
    }

    return { x: pos.getX() + 0.5, y: y, z: pos.getZ() + 0.5 };
}

// 3. Track Prerequisite Kills for the Ambush System
EntityEvents.death(event => {
    const entity = event.entity;
    const source = event.source;

    if (!entity || !source || !source.actual) return;
    const deadEntityId = entity.type;
    
    const player = source.actual;
    if (!player.isPlayer()) return;

    const server = event.level.server;
    let pUUID = player.uuid.toString();
    
    let trackingKey = `grid_prereq_killed_${pUUID}_${deadEntityId}`;
    server.persistentData.putBoolean(trackingKey, true);
    
    console.log(`[BossSystem] Data Update: Player ${player.username} has logged a prerequisite kill for: ${deadEntityId} (Key: ${trackingKey})`);
});

// 4. Ambush Warning Countdown Initialization
ServerEvents.tick(event => {
    const server = event.server;

    // Core 2-minute ambush trigger check
    if (server.tickCount % AMBUSH_CHECK_COOLDOWN !== 0) return;

    server.players.forEach(player => {
        // Do no biome or progression work unless this player can trigger an ambush.
        if (!player.isAlive() || player.isSpectator() || !player.hasEffect('minecraft:bad_omen')) return;

        let level = player.level;
        let pUUID = player.uuid.toString();

        // MATCHING YOUR SCRIPT: Grab the true registry biome key via the correct block position object
        let blockPos = player.blockPosition();
        let biomeKey = level.getBiome(blockPos).unwrapKey().orElse(null);
        let biomeId = biomeKey ? biomeKey.location().toString() : "unknown";

        let unlockedPrereqs = [];
        GRID_BOSSES_CONFIG.forEach(cfg => {
            let requirements = Array.isArray(cfg.prereq) ? cfg.prereq : [cfg.prereq];
            requirements.forEach(req => {
                let trackingKey = `grid_prereq_killed_${pUUID}_${req}`;
                if (server.persistentData.getBoolean(trackingKey) === true) {
                    if (!unlockedPrereqs.includes(req)) {
                        unlockedPrereqs.push(req);
                    }
                }
            });
        });
        
        console.log(`[BossSystem] Diagnostic -> Player: ${player.username} | Current Biome: ${biomeId} | Defeated Prereqs: [${unlockedPrereqs.join(', ') || 'None'}]`);

        if (unlockedPrereqs.length === 0) {
            console.log(`[BossSystem] Loop Progress: Player ${player.username} has Bad Omen, but has no unlocked prerequisites.`);
            return;
        }

        // Step 2: Check matching configurations supporting BOTH exact IDs, #tags, and multi-prereqs
        let availableBosses = GRID_BOSSES_CONFIG.filter(cfg => {
            let requirements = Array.isArray(cfg.prereq) ? cfg.prereq : [cfg.prereq];

            // Verify ALL listed prerequisites are satisfied
            let satisfiesAllPrereqs = requirements.every(req => {
                let trackingKey = `grid_prereq_killed_${pUUID}_${req}`;
                return server.persistentData.getBoolean(trackingKey) === true;
            });

            if (!satisfiesAllPrereqs) return false;

            let targetBiomeRule = cfg.biome;
            let isTagCheck = targetBiomeRule.startsWith('#');
            let ruleClean = isTagCheck ? targetBiomeRule.substring(1) : targetBiomeRule;

            // Plain string ID check
            if (!isTagCheck && biomeId === ruleClean) return true;

            // Proven, reflection-safe tag validation loop
            if (isTagCheck) {
                let currentBiomeHolder = level.getBiome(blockPos);
                try {
                    let hasTagMatch = false;
                    let iterator = currentBiomeHolder.tags().iterator();
                    while (iterator.hasNext()) {
                        let tag = iterator.next();
                        let finalTag = tag.location ? tag.location().toString() : tag.toString();
                        if (finalTag === ruleClean) {
                            hasTagMatch = true;
                            break;
                        }
                    }
                    if (hasTagMatch) return true;
                } catch(e) {
                    if (typeof currentBiomeHolder.hasTag === 'function') {
                        if (currentBiomeHolder.hasTag(ruleClean) || currentBiomeHolder.hasTag('#' + ruleClean)) return true;
                    }
                }
            }
            
            return false;
        });

        if (availableBosses.length === 0) {
            console.log(`[BossSystem] Loop Progress: Player ${player.username} has Bad Omen, but no registered boss configurations match their current biome conditions.`);
            return;
        }

        // Prefer bosses the player has not defeated, then strongly favor the
        // highest currently unlocked progression stage. Older bosses retain a
        // small chance so repeat encounters remain possible.
        let undefeatedBosses = availableBosses.filter(cfg => {
            let killedKey = `grid_prereq_killed_${pUUID}_${cfg.boss}`;
            return server.persistentData.getBoolean(killedKey) !== true;
        });
        let candidateBosses = undefeatedBosses.length > 0 ? undefeatedBosses : availableBosses;
        let highestStage = candidateBosses.reduce((highest, cfg) => Math.max(highest, cfg.stage || 0), 0);
        let latestBosses = candidateBosses.filter(cfg => (cfg.stage || 0) === highestStage);
        let olderBosses = candidateBosses.filter(cfg => (cfg.stage || 0) < highestStage);

        let selectedPool = latestBosses;
        if (olderBosses.length > 0 && Math.random() > LATEST_UNLOCKED_BOSS_CHANCE) {
            selectedPool = olderBosses;
        }
        let selected = selectedPool[Math.floor(Math.random() * selectedPool.length)];
        const target = getAmbushSpawnPosition(player, selected.boss);
        if (!target) {
            player.tell(Text.yellow('Skyvern needs room above the canopy. Move to a lower clearing and try again.'));
            return;
        }
        const targetX = target.x;
        const targetY = target.y;
        const targetZ = target.z;
        const dimension = level.dimension.toString();

        console.log(`[BossSystem] AMBUSH TRIGGERED: Player ${player.username} matches conditions for ${selected.boss} via matching rule "${selected.biome}". Starting 5s countdown sequence...`);

        let cleanBarName = selected.boss.split(':')[1].replace(/_/g, ' ').toUpperCase();
        let barId = `ambush_warn_${player.username.toLowerCase()}_${server.tickCount}`;
        
        server.runCommandSilent(`bossbar add ${barId} "INCOMING: ${cleanBarName}"`);
        server.runCommandSilent(`bossbar set ${barId} max ${WARNING_COUNTDOWN_TIME}`);
        server.runCommandSilent(`bossbar set ${barId} value ${WARNING_COUNTDOWN_TIME}`);
        server.runCommandSilent(`bossbar set ${barId} color ${selected.color.toLowerCase()}`);
        server.runCommandSilent(`bossbar set ${barId} players ${player.username}`);

        player.tell(Text.red(`Something ancient stirs in the area... Spawning in ${WARNING_COUNTDOWN_TIME} seconds!`));

        const playerUUID = player.uuid;
        let remaining = WARNING_COUNTDOWN_TIME;
        server.scheduleRepeatingInTicks(20, callback => {
            const currentPlayer = server.getPlayer(playerUUID);
            if (!currentPlayer || !currentPlayer.isAlive() || currentPlayer.isSpectator() ||
                !currentPlayer.hasEffect('minecraft:bad_omen') ||
                currentPlayer.level.dimension.toString() !== dimension ||
                Math.hypot(currentPlayer.x - targetX, currentPlayer.z - targetZ) > BOSSBAR_DESPAWN_DISTANCE) {
                server.runCommandSilent(`bossbar remove ${barId}`);
                callback.clear();
                return;
            }

            remaining--;
            if (remaining > 0) {
                server.runCommandSilent(`bossbar set ${barId} value ${remaining}`);
                currentPlayer.tell(Text.yellow(`Spawning in ${remaining}...`));
            } else {
                callback.clear();
                server.runCommandSilent(`bossbar remove ${barId}`);

                const currentLevel = currentPlayer.level;
                let spawned = global.spawnCustomBoss(currentLevel, selected.boss, targetX, targetY, targetZ);
                if (spawned) {
                    currentPlayer.removeEffect(BossEffects.BAD_OMEN);
                    currentLevel.spawnLightning(targetX, targetY, targetZ, true);
                    server.runCommandSilent(`execute in ${dimension} positioned ${targetX} ${targetY} ${targetZ} run playsound minecraft:entity.wither.spawn hostile @a[distance=..64] ~ ~ ~ 1.0 1.0`);
                    let bossBarId = `grid_bar_${spawned.uuid.toString().replace(/-/g, '_')}`;
                    let maxHp = Math.ceil(spawned.maxHealth);

                    spawned.persistentData.putBoolean('IsGridAmbushBoss', true);
                    spawned.persistentData.putString('GridBossBarId', bossBarId);
                    spawned.persistentData.putString('GridBossBarColor', selected.color.toLowerCase());
                    spawned.persistentData.putString('GridBossBarName', cleanBarName);

                    server.runCommandSilent(`bossbar add ${bossBarId} "${cleanBarName}"`);
                    server.runCommandSilent(`bossbar set ${bossBarId} max ${maxHp}`);
                    server.runCommandSilent(`bossbar set ${bossBarId} value ${maxHp}`);
                    server.runCommandSilent(`bossbar set ${bossBarId} color ${selected.color.toLowerCase()}`);
                    server.runCommandSilent(`bossbar set ${bossBarId} style progress`);
                    server.runCommandSilent(`execute in ${level.dimension.toString()} run bossbar set ${bossBarId} players @a[x=${targetX},y=${targetY},z=${targetZ},distance=..${BOSSBAR_DESPAWN_DISTANCE}]`);

                    console.log(`[BossSystem] Spawner Success: ${selected.boss} spawned. Bossbar tracking active: ${bossBarId}`);
                } else {
                    currentPlayer.tell(Text.yellow('The ambush failed to start. Bad Omen is still active.'));
                    console.error(`[BossSystem] Spawner Error: Failed to summon ${selected.boss}.`);
                }
            }
        });
    });
});

// 5. ACTIVE BOSS TRACKING MONITOR (Updates BossBar Data & Clean Removal)
LevelEvents.tick(event => {
    const { level, server } = event;
    if (level.time % 10 !== 0) return;

    let activeGridBosses = level.getEntities().filter(e => {
        if (!e || !e.persistentData) return false;
        return e.persistentData.getBoolean('IsGridAmbushBoss') === true;
    });

    activeGridBosses.forEach(boss => {
        let bossbarId = boss.persistentData.getString('GridBossBarId');
        let currentHp = Math.max(0, Math.ceil(boss.health));
        
        server.runCommandSilent(`bossbar set ${bossbarId} value ${currentHp}`);
        server.runCommandSilent(`execute in ${level.dimension.toString()} run bossbar set ${bossbarId} players @a[x=${boss.x},y=${boss.y},z=${boss.z},distance=..${BOSSBAR_DESPAWN_DISTANCE}]`);
        
        if (boss.isRemoved() || !boss.isAlive() || currentHp <= 0) {
            console.log(`[BossSystem] Active Tracking Ended: Removing bossbar ${bossbarId} (Boss defeated/despawned).`);
            server.runCommandSilent(`bossbar remove ${bossbarId}`);
        }
    });
});


// 6. CONSUME MEMBRANE FOR BAD OMEN EFFECT
ItemEvents.rightClicked(event => {
    const player = event.player;
    const item = event.item;
    
    // Only intercept if the player right-clicks with the specific membrane item
    if (item.id !== 'theinkarena:ink_membrane') return;
    
    if (player.hasEffect('minecraft:bad_omen')) {
        player.tell(Text.yellow('Bad Omen is already active. Save this membrane for the next ambush.'));
        event.success();
        return;
    }

    player.potionEffects.add(BossEffects.BAD_OMEN, AMBUSH_OMEN_DURATION, 0, false, true);
    if (!player.isCreative()) item.shrink(1);
    player.playSound('minecraft:entity.evoker.prepare_wololo', 1.0, 0.6);
    player.tell(Text.darkRed("The membrane dissolves... A terrible curse settles over you."));
    event.success();
});
