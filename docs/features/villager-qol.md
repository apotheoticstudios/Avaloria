# villager-qol

Villager quality of life. The Trade Cycling mod rerolls the offers of a villager nobody has traded with.

## Files

- `mods/trade-cycling-forge-1.20.1-1.0.7.jar`: Trade Cycling 1.20.1-1.0.7 (Max Henkel, CurseForge project 570431, "All rights reserved"; fetched from the CurseForge CDN via `mods.json`, see [fetch](fetch.md)).
- `config/trade_cycling-client.toml`: Trade Cycling's only config (client): `cycle_trades_button_location`, left at `TOP_LEFT`.

## How it works

### Trade rerolling (Trade Cycling)

Trade Cycling adds an arrow button to the trade screen (and the key `key.trade_cycling.cycle_trades`, default `C`, which works only while a trade screen is open). It sends `trade_cycling:cycle_trades`; the server clears the villager's offers (`setOffers(null)`, regenerated from its current profession on the next `getOffers()`) and resends them. The client enables the button only for a villager with a profession, `Xp` 0 (never traded) and no offer selected. Wandering traders can't be cycled (not a `Villager`). No server config, data or items. Armorers can't appear ([scrapping](scrapping.md#no-armorers)), and cycling can't create armorer trades.

## Config / tunables

None. Trade Cycling's client config is at its default.

## Changes

- 2026-12-20: Created (todo `villager-qol-trading-and-transport`, steps 1–2). Trade Cycling 1.20.1-1.0.7 added to `mods.json` (in the `fetch:` commit with The Config of Alexandria) and its client config tracked; nothing to configure, no recipes or items to hide. Tested headless (`./run-pack.sh --headless --world "New World"`, joined after 75 s): `Successfully loaded Mixin Connector [de.maxhenkel.tradecycling.MixinConnector]`, `trade_cycling 1.20.1-1.0.7` listed, no `trade_cycling` errors. ERROR lines rose from 764 to 1018: the extra ~253 are `Cannot read field "f_46443_"` from `functionalarmortrim`'s `TrimEffects.attributes`, called by The Config of Alexandria's `AttributeDefaults` at server start, not from Trade Cycling. The button and key are not tested (need a player in game).

## Gotchas

- A villager with a profession but `Xp` 0 can lose its profession if it finds no workstation after being placed (vanilla `ResetProfession`, same as breaking its workstation), and its offers then reroll. That's the never-traded case Trade Cycling already lets you reroll.
- Trade Cycling's key `C` shows a conflict in Controls with three other mods' keys (toolbar, Sophisticated Backpacks, Monster Expansion); they never fire together, because Trade Cycling's only works in the trade screen.
- Trade Cycling's server check is weaker than its client's: it refuses only when the villager has `Xp` > 0 **and** an offer is selected. A modified client could reroll a traded villager. Vanilla clients can't.
