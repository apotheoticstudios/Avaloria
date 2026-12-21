// --- CONFIGURATION ---
const POTION_CONFIG = {
    // === MOVEMENT & AGILITY ===
    "minecraft:speed":            { tier: "minecraft:iron_ingot", tuning: "minecraft:sugar", name: "Potion of Speed", baseDuration: 180 },
    "minecraft:slowness":         { tier: "minecraft:iron_ingot", tuning: "minecraft:fermented_spider_eye", name: "Potion of Slowness", baseDuration: 90 },
    "minecraft:jump_boost":       { tier: "minecraft:iron_ingot", tuning: "minecraft:rabbit_foot", name: "Potion of Leaping", baseDuration: 180 },
    "minecraft:slow_falling":     { tier: "minecraft:feather", tuning: "minecraft:phantom_membrane", name: "Potion of Slow Falling", baseDuration: 90 },
    "minecraft:dolphins_grace":   { tier: "minecraft:emerald", tuning: "minecraft:heart_of_the_sea", name: "Potion of Dolphin's Grace", baseDuration: 60 },
    "minecraft:levitation":       { tier: "minecraft:purpur_block", tuning: "minecraft:shulker_shell", name: "Potion of Levitation", baseDuration: 30 },

    // === COMBAT & POWER ===
    "minecraft:strength":         { tier: "minecraft:diamond", tuning: "minecraft:blaze_powder", name: "Potion of Strength", baseDuration: 90 },
    "minecraft:weakness":         { tier: "minecraft:iron_ingot", tuning: "minecraft:fermented_spider_eye", name: "Potion of Weakness", baseDuration: 90 },
    "minecraft:resistance":       { tier: "minecraft:diamond", tuning: "minecraft:shulker_shell", name: "Potion of Resistance", baseDuration: 90 },

    // === UTILITY & MINING ===
    "minecraft:haste":            { tier: "minecraft:gold_ingot", tuning: "#minecraft:pickaxes", name: "Potion of Haste", baseDuration: 240 },
    "minecraft:mining_fatigue":   { tier: "minecraft:gold_ingot", tuning: "minecraft:prismarine_crystals", name: "Potion of Dullness", baseDuration: 60 },

    // === RECOVERY & HEALTH ===
    "minecraft:regeneration":     { tier: "minecraft:emerald", tuning: "minecraft:ghast_tear", name: "Potion of Regeneration", baseDuration: 45 },
    "minecraft:instant_health":   { tier: "minecraft:gold_ingot", tuning: "minecraft:glistering_melon_slice", name: "Potion of Healing", isInstant: true },
    "minecraft:health_boost":     { tier: "minecraft:emerald", tuning: "minecraft:golden_apple", name: "Potion of Vitality", baseDuration: 240 },
    "minecraft:absorption":       { tier: "minecraft:diamond", tuning: "minecraft:golden_apple", name: "Potion of Insulation", baseDuration: 120 },
    "minecraft:saturation":       { tier: "minecraft:gold_ingot", tuning: "minecraft:cake", name: "Potion of Saturation", isInstant: true },

    // === ENVIRONMENTAL SURVIVAL ===
    "minecraft:fire_resistance":  { tier: "minecraft:magma_block", tuning: "minecraft:magma_cream", name: "Potion of Fire Resistance", baseDuration: 180 },
    "minecraft:water_breathing":  { tier: "minecraft:iron_ingot", tuning: "minecraft:pufferfish", name: "Potion of Water Breathing", baseDuration: 180 },

    // === STEALTH & VISION ===
    "minecraft:invisibility":     { tier: "minecraft:amethyst_shard", tuning: "minecraft:fermented_spider_eye", name: "Potion of Invisibility", baseDuration: 180 },
    "minecraft:night_vision":     { tier: "minecraft:gold_ingot", tuning: "minecraft:golden_carrot", name: "Potion of Night Vision", baseDuration: 180 },
    "minecraft:glowing":          { tier: "minecraft:glowstone", tuning: "minecraft:glowstone_dust", name: "Potion of Illumination", baseDuration: 120 },

    // === HARMFUL & AFFLICTIONS ===
    "theinkarena:inked":          { tier: "minecraft:iron_ingot", tuning: "theinkarena:ink_waste", name: "Potion of Splattering", baseDuration: 90 },
    "foolish:paralysis":          { tier: "minecraft:diamond", tuning: "foolish:sacilite_shard", name: "Potion of Paralysis", baseDuration: 15 },
    "minecraft:instant_damage":   { tier: "minecraft:diamond", tuning: "minecraft:fermented_spider_eye", name: "Potion of Harming", isInstant: true },
    "minecraft:poison":           { tier: "minecraft:emerald", tuning: "minecraft:spider_eye", name: "Potion of Poison", baseDuration: 45 },
    "minecraft:wither":           { tier: "minecraft:diamond", tuning: "minecraft:wither_skeleton_skull", name: "Potion of Decay", baseDuration: 30 },
    "minecraft:hunger":           { tier: "minecraft:iron_ingot", tuning: "minecraft:rotten_flesh", name: "Potion of Hunger", baseDuration: 60 },
    "minecraft:nausea":           { tier: "minecraft:iron_ingot", tuning: "minecraft:pufferfish", name: "Potion of Vertigo", baseDuration: 45 },
    "minecraft:blindness":        { tier: "minecraft:obsidian", tuning: "minecraft:ink_sac", name: "Potion of Blindness", baseDuration: 30 },
    "minecraft:darkness":         { tier: "minecraft:diamond", tuning: "minecraft:echo_shard", name: "Potion of Creeping Shadow", baseDuration: 30 },

    // === FORTUNE & FATE ===
    "minecraft:luck":             { tier: "minecraft:emerald", tuning: "minecraft:rabbit_foot", name: "Potion of Luck", baseDuration: 300 },
    "minecraft:unluck":           { tier: "minecraft:iron_ingot", tuning: "minecraft:spider_eye", name: "Potion of Misfortune", baseDuration: 180 }
};

// Offhand growth: a fermented potion held in the offhand stores a longer
// duration, reaching OFFHAND_MAX_MULTIPLIER x BaseDuration after
// OFFHAND_GROWTH_TICKS of holding. Progress is stored on the stack
// (OffhandTicks), so a potion swapped in starts from its own progress.
const OFFHAND_GROWTH_TICKS = 6000;   // 5 minutes
const OFFHAND_MAX_MULTIPLIER = 2.0;

// Ferment ingredients (datapacks/avaloria_core/data/avaloria/tags/items/potion_ferments.json).
const FERMENT_TAG = '#avaloria:potion_ferments';
// Custom ingredient action that makes a ferment recipe use up the whole potion stack.
const FERMENT_WHOLE_STACK = 'avaloria:ferment_whole_stack';

const POTION_ITEMS = ['minecraft:potion', 'minecraft:splash_potion', 'minecraft:lingering_potion'];

function isPotionItem(id) {
    return POTION_ITEMS.indexOf(String(id)) !== -1;
}

// Numeric value of an NBT entry read from item.nbt (a NumericTag or a JS number), 0 if absent.
function nbtNum(v) {
    if (v === undefined || v === null) return 0;
    if (typeof v === 'number') return v;
    if (v.getAsDouble) return v.getAsDouble();
    return Number(v);
}

// Helper to look up the modern numerical ID from a string ID via the vanilla registry
function getNumericalId(effectStrId) {
    const BuiltInRegistries = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries');
    const ResourceLocation = Java.loadClass('net.minecraft.resources.ResourceLocation');
    
    let registry = BuiltInRegistries.MOB_EFFECT;
    let effect = registry.get(new ResourceLocation(effectStrId));
    if (!effect) return 0;
    
    return registry.getId(effect);
}

// Helper to format ticks cleanly into MM:SS string
function formatDuration(ticks) {
    let totalSeconds = Math.floor(ticks / 20);
    let minutes = Math.floor(totalSeconds / 60);
    let seconds = totalSeconds % 60;
    return minutes + ":" + (seconds < 10 ? "0" : "") + seconds;
}

// Helper to update the item's display Lore NBT array directly
function updatePotionLore(nbt, durationTicks, isInstant) {
    nbt.display = nbt.display || {};
    if (isInstant) {
        nbt.display.Lore = [
            '{"text":"🔒 Fermentation Locked","color":"red","italic":true}',
            '{"text":"🧪 Status: Ready to Use","color":"green","bold":true,"italic":false}'
        ];
    } else {
        let formattedTime = formatDuration(durationTicks);
        nbt.display.Lore = [
            '{"text":"🔒 Fermentation Locked","color":"red","italic":true}',
            `{"text":"🧪 Duration: ${formattedTime}","color":"green","bold":true,"italic":false}`
        ];
    }
}

// Sets a fermented potion's stored duration from BaseDuration and the given
// offhand ticks (capped), and rewrites CustomPotionEffects and lore to match.
function applyOffhandGrowth(nbt, effectStrId, ticks) {
    let capped = Math.min(OFFHAND_GROWTH_TICKS, Math.max(0, ticks));
    let base = nbtNum(nbt.BaseDuration) || 3600;
    let tier = nbtNum(nbt.PotionTier) || 1;
    let multiplier = Math.min(OFFHAND_MAX_MULTIPLIER, 1.0 + capped / OFFHAND_GROWTH_TICKS);
    let duration = Math.floor(base * multiplier);

    nbt.OffhandTicks = capped;
    nbt.CurrentDuration = duration;
    // Vanilla drinking/throwing reads CustomPotionEffects, not CurrentDuration.
    nbt.CustomPotionEffects = [{
        Id: getNumericalId(effectStrId),
        Amplifier: Math.max(0, tier - 1),
        Duration: duration
    }];
    updatePotionLore(nbt, duration, false);
}

// True when a fermented, non-instant potion stores more than the cap
// (stacks grown before the cap was added: up to 13x).
function isOverCap(nbt) {
    if (!nbt.CurrentDuration || !nbt.BaseDuration) return false;
    return nbtNum(nbt.CurrentDuration) > Math.floor(nbtNum(nbt.BaseDuration) * OFFHAND_MAX_MULTIPLIER);
}

// --- RECIPE GENERATION ---
ServerEvents.recipes(event => {
    // Ferment recipes use the whole potion stack (see "4. FERMENTATION").
    // Registered here, not at the top level: KubeJS clears the action map
    // after running the scripts and before posting ServerEvents.recipes.
    // Vanilla and FastWorkbench take crafting results in this order:
    // getRemainingItems (this action runs) -> removeItem(slot, 1) per slot.
    // Shrinking the live potion stack to 1 here lets that removal empty the
    // slot. The result already holds the whole stack (modifyResult).
    Ingredient.registerCustomIngredientAction(FERMENT_WHOLE_STACK, (stack, index, inventory) => {
        inventory.getStackInSlot(index).setCount(1);
        return Item.empty;
    });

    event.remove({ output: 'minecraft:brewing_stand' }) 

    function makePotionNBT(numId, effectStrId, tier, color, namePrefix, pName) {
        let amp = tier - 1; 
        let nbt = {
            CustomPotionColor: color,
            CustomPotionEffects: [{ Id: numId, Amplifier: amp, Duration: 20 }],
            PotionTier: tier,
            CustomPotionEffectStrId: effectStrId,
            display: { 
                Name: `{"text":"${namePrefix} ${pName}","italic":false}`
            }
        };
        nbt.display.Lore = ['{"text":"⚠ Unfermented: Needs to be fermented to use.","color":"gold","italic":true}'];
        return nbt;
    }

    const tierColors = { 1: 3407871, 2: 16711680, 3: 16755200 };
    const tierPrefixes = { 1: "", 2: "Strong", 3: "Mighty" };
    const potionTypes = ['minecraft:potion', 'minecraft:splash_potion', 'minecraft:lingering_potion'];

    Object.keys(POTION_CONFIG).forEach(effectStrId => {
        let config = POTION_CONFIG[effectStrId];
        let pName = config.name;
        let isInstant = !!config.isInstant;
        
        let numId = getNumericalId(effectStrId);

        // 1. Base Potion Recipe (Normal, Tier 1)
        event.shaped(
            Item.of('minecraft:potion', 6, makePotionNBT(numId, effectStrId, 1, tierColors[1], tierPrefixes[1], pName)),
            ['WGW', 'W W', 'WTW'],
            {
                W: Item.of('minecraft:potion', '{Potion:"minecraft:water"}').strongNBT(),
                G: config.tier,
                T: config.tuning
            }
        );

        // 2. Blasting & Smoking conversions
        [1, 2, 3].forEach(tier => {
            let currentNBT = makePotionNBT(numId, effectStrId, tier, tierColors[tier], tierPrefixes[tier], pName);

            event.blasting(Item.of('minecraft:splash_potion', currentNBT), Item.of('minecraft:potion', currentNBT).strongNBT()).xp(0.1).cookingTime(100);
            event.smoking(Item.of('minecraft:lingering_potion', currentNBT), Item.of('minecraft:splash_potion', currentNBT).strongNBT()).xp(0.1).cookingTime(100);
        });

        // 3. Smithing Table Upgrades: Strong = 2 identical Tier I + gold ingot,
        //    Mighty = 2 identical Strong + diamond.
        potionTypes.forEach(type => {
            let nbtTier1 = makePotionNBT(numId, effectStrId, 1, tierColors[1], tierPrefixes[1], pName);
            let nbtTier2 = makePotionNBT(numId, effectStrId, 2, tierColors[2], tierPrefixes[2], pName);
            let nbtTier3 = makePotionNBT(numId, effectStrId, 3, tierColors[3], tierPrefixes[3], pName);

            event.smithing(Item.of(type, nbtTier2), Item.of(type, nbtTier1).strongNBT(), 'minecraft:gold_ingot', Item.of(type, nbtTier1).strongNBT());
            event.smithing(Item.of(type, nbtTier3), Item.of(type, nbtTier2).strongNBT(), 'minecraft:diamond', Item.of(type, nbtTier2).strongNBT());

            // 4. FERMENTATION: crafting table, a stack of raw potions (up to 16)
            //    + 1 item from #avaloria:potion_ferments -> the whole stack fermented.
            [1, 2, 3].forEach(tier => {
                let baseNBT = makePotionNBT(numId, effectStrId, tier, tierColors[tier], tierPrefixes[tier], pName);

                let fermentedNBT = Object.assign({}, baseNBT);
                // Boolean -> ByteTag 1b. A fixed type lets the quest task match
                // {IsFermenting:1b}. Older potions may hold another numeric type;
                // every check here only tests truthiness.
                fermentedNBT.IsFermenting = true;
                fermentedNBT.IsInstantPotion = isInstant ? 1 : 0;

                // Grab configured duration (converted to ticks), dynamically scale it by tier (x1.0, x1.33, x2.0)
                let configSeconds = config.baseDuration || 180; // Defaults to 3 mins if unconfigured
                let tierMultiplier = tier === 1 ? 1.0 : (tier === 2 ? 1.333 : 2.0);

                fermentedNBT.BaseDuration = Math.floor(configSeconds * 20 * tierMultiplier);
                fermentedNBT.CurrentDuration = fermentedNBT.BaseDuration;
                fermentedNBT.CustomPotionEffects = [{
                    Id: numId,
                    Amplifier: tier - 1,
                    Duration: isInstant ? 1 : fermentedNBT.BaseDuration
                }];
                fermentedNBT.display = { Name: `{"text":"Fermented ${tierPrefixes[tier]} ${pName}","italic":false,"color":"purple"}` };

                updatePotionLore(fermentedNBT, fermentedNBT.BaseDuration, isInstant);

                let rawPotion = Item.of(type, baseNBT).strongNBT();
                event.shapeless(Item.of(type, fermentedNBT), [rawPotion, FERMENT_TAG])
                    .modifyResult((grid, result) => {
                        // Result count = size of the raw stack in the grid (max 16, potion_stacking.js).
                        let potion = grid.find(rawPotion);
                        result.setCount(Math.max(1, potion.getCount()));
                        return result;
                    })
                    .customIngredientAction(type, FERMENT_WHOLE_STACK)
                    .id(`avaloria:potions/ferment/${type.split(':')[1]}/${effectStrId.replace(':', '/')}/${tier}`);
            });
        });
    });
});

// --- DENY USE UNLESS FERMENTED ---
ItemEvents.rightClicked(event => {
    let item = event.item;
    if (item.id === 'minecraft:potion' || item.id === 'minecraft:splash_potion' || item.id === 'minecraft:lingering_potion') {
        let nbt = item.nbt;
        if (nbt && nbt.CustomPotionEffectStrId && !nbt.IsFermenting) {
            event.cancel();
            if (!event.level.isClientSide()) {
                event.player.statusMessage = Text.of("This potion is raw! Ferment it first: craft the stack with one Nether Wart or Brown Mushroom.").gold();
            }
        }
    }
});

// --- OFFHAND TICK LOGIC ---
PlayerEvents.tick(event => {
    let player = event.player;
    if (player.age % 20 !== 0) return; 

    let offhandItem = player.getOffhandItem();
    
    if (offhandItem.id === 'minecraft:potion' || offhandItem.id === 'minecraft:splash_potion' || offhandItem.id === 'minecraft:lingering_potion') {
        let nbt = offhandItem.nbt;
        if (!nbt || !nbt.CustomPotionEffectStrId || !nbt.IsFermenting || nbt.IsInstantPotion === 1) return;

        let effectStrId = nbt.CustomPotionEffectStrId.toString(); 
        let tier = nbt.PotionTier ? nbt.PotionTier.valueOf() : 1; 

        if (POTION_CONFIG[effectStrId]) {
            let pData = player.persistentData;
            if (!pData.potionOffhandTicks) {
                pData.potionOffhandTicks = 0;
            }
            
            pData.potionOffhandTicks += 20; 
            let ticksHeld = pData.potionOffhandTicks;

            let multiplier = 1.0 + (ticksHeld / BASE_GROWTH_TICKS);
            let baseDuration = nbt.BaseDuration ? nbt.BaseDuration.valueOf() : 3600; 

            let finalDuration = Math.floor(baseDuration * multiplier);
            let amplifier = Math.max(0, tier - 1); 

            nbt.CurrentDuration = finalDuration;
            // CurrentDuration is pack metadata; vanilla drinking reads this list.
            // Rebuild it so both newly crafted and older fermented potions use the
            // duration shown in their lore when consumed.
            nbt.CustomPotionEffects = [{
                Id: getNumericalId(effectStrId),
                Amplifier: amplifier,
                Duration: finalDuration
            }];
            updatePotionLore(nbt, finalDuration, false);

            player.potionEffects.add(effectStrId, finalDuration, amplifier, false, false);
        }
    } else {
        if (player.persistentData.potionOffhandTicks) {
            player.persistentData.potionOffhandTicks = 0;
        }
    }
});

BlockEvents.rightClicked('minecraft:brewing_stand', event => {
  event.cancel()
})
