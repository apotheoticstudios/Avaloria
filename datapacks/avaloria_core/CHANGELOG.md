# Changelog

## 1.0.0 (unreleased)

### Added
- Boss progression data: ambushes, beast summons, boss restrictions, ambush settings and kill record advancements, moved from the KubeJS scripts.
- Boss progression: ambushes take an optional `requires_any` (`{"count", "of"}`); Volitans needs 1 of the 9 Act I Luminous beasts, Ignathos 1 of Raevyx/Varasuchus; Leivekilth requires Astralis (stage 6).
- Quests: `avaloria:starforge/<boss>` item tags and hidden advancements for the Act III Starforge proofs.
- Scrapping: `#minecraft:acquirable_job_site` no longer lists `minecraft:armorer`.
- Boss balance: `boss_tuning/` files for every boss: health, armor and attack damage on one curve, and per-attack damage rules.
- Structure limits: `structure_limits.json` keeps the eight Foolish boss structures in `foolish:stellar_hollow` only.
- Scrapping: `recipes/scrapping.json` (rate 0.75, 32 hammer uses, tier hammers, tag fallbacks) and the `avaloria:scrappable/<tier>` item tags.
