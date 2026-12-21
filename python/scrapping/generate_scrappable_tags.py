#!/usr/bin/env python3
"""Write the scrappable armor item tags from the KubeJS armor sets.

Reads `armor_sets` in kubejs/server_scripts/armor.js (each set's mod, prefix, suffix style, deleted
pieces and `setTier`) and writes one item tag per tier:
datapacks/avaloria_core/data/avaloria/tags/items/scrappable/<tier>.json. The core mod's
`avaloria:scrapping` recipe (datapacks/avaloria_core/data/avaloria/recipes/scrapping.json) maps
each tag to its hammer. See docs/features/scrapping.md.

Run from the instance root after adding or changing an armor set:
    python3 python/scrapping/generate_scrappable_tags.py
"""

from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ARMOR_JS = Path("kubejs/server_scripts/armor.js")
OUT_DIR = Path("datapacks/avaloria_core/data/avaloria/tags/items/scrappable")

# ArmorSet's suffixes by type (kubejs/server_scripts/armor_helper.js).
SUFFIXES = {
    "chestplate": ["helmet", "chestplate", "leggings", "boots"],
    "chest": ["head", "chest", "legs", "feet"],
    "tunic": ["hat", "tunic", "pants", "boots"],
    "coat": ["hood", "coat", "trousers", "boots"],
    "robes": ["mask", "robes", "trousers", "boots"],
    "attires": ["hat", "attires", "trousers", "boots"],
    "suit": ["mask", "suit", "trousers", "boots"],
    "rags": ["hood", "rags", "trousers", "boots"],
    "cover": ["mask", "chestplate", "cover", "boots"],
    "mask": ["mask", "chestplate", "leggings", "boots"],
}

SET_RE = re.compile(
    r'new ArmorSet\("([^"]+)",\s*"([^"]+)",\s*"([^"]+)"(?:,\s*\[([\d,\s]*)\])?\)\.setTier\("([A-Z]+)"\)'
)


def main() -> int:
    tiers: dict[str, list[str]] = {}
    for mod, prefix, kind, deleted, tier in SET_RE.findall(ARMOR_JS.read_text()):
        skip = {int(n) for n in deleted.replace(" ", "").split(",") if n}
        for i, suffix in enumerate(SUFFIXES.get(kind, SUFFIXES["chestplate"]), start=1):
            if i not in skip:
                tiers.setdefault(tier.lower(), []).append(f"{mod}:{prefix}_{suffix}")

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    for old in OUT_DIR.glob("*.json"):
        old.unlink()
    total = 0
    for tier, items in sorted(tiers.items()):
        (OUT_DIR / f"{tier}.json").write_text(
            json.dumps({"replace": False, "values": items}, indent=2) + "\n"
        )
        total += len(items)
        print(f"{tier}: {len(items)} items")
    print(f"{total} items in {len(tiers)} tags under {OUT_DIR}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
