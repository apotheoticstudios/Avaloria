#!/usr/bin/env python3
"""Apply the item-stats targets to The Config of Alexandria's item files.

Reads python/item-stats/targets.json (the single source of the numbers) and patches the
`"attributes": [ ... ]` blocks in config/the_config_of_alexandria/items/*.json as text, so the
generated one-object-per-line style and every other entry stay byte-for-byte unchanged.

- Armor: every item in the `avaloria:scrappable/<tier>` tags gets its tier's armor (by the slot of
  its existing lines), toughness and knockback resistance = max(tier value, min(current, cap)).
  Items without a `generic.armor` line (Monster Expansion's Defense armor) only get knockback
  resistance. Toughness and knockback lines are added when the target is above 0.
- Weapons: `tier_items` follow the tier rows (mace and spear derive from the sword);
  `placed` items get their hand-placed damage and speed.
- Only the amounts of armor, armor_toughness, knockback_resistance, attack_damage and attack_speed
  change; every other line (speed, reach, stealth, Defense, ...) is kept as it is.
- `notes` and the armor `defense_only_note` are written as a `"_note"` field (Alexandria ignores it).

See docs/features/item-stats.md. Run from the instance root, with the game closed:
    python3 python/item-stats/apply_targets.py [--only armor|weapons] [--check]
--check prints the changes without writing and exits 1 if any are left.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

TARGETS = Path("python/item-stats/targets.json")
ITEMS_DIR = Path("config/the_config_of_alexandria/items")

ARMOR = "minecraft:generic.armor"
TOUGH = "minecraft:generic.armor_toughness"
KB = "minecraft:generic.knockback_resistance"
DMG = "minecraft:generic.attack_damage"
SPD = "minecraft:generic.attack_speed"
SLOTS = ("head", "chest", "legs", "feet")


def num(x: float) -> float:
    return round(float(x), 6)


def fmt_line(obj: dict) -> str:
    return "{ " + ", ".join(f"{json.dumps(k)}: {json.dumps(v)}" for k, v in obj.items()) + " }"


def armor_targets(cfg: dict) -> dict[str, dict]:
    """item id -> {tier row + 'tier'} for every item in the scrappable tier tags."""
    out = {}
    for tier, row in cfg["armor"]["tiers"].items():
        path = Path(cfg["armor"]["tier_tags"].format(tier=tier))
        for item in json.loads(path.read_text())["values"]:
            out[item] = dict(row, tier=tier)
    return out


def weapon_targets(cfg: dict) -> dict[str, tuple[float, float]]:
    """item id -> (tooltip damage, tooltip speed)."""
    w = cfg["weapons"]
    out = {}
    for item, (tier, cls) in w["tier_items"].items():
        if cls in w["tiers"][tier]:
            out[item] = tuple(w["tiers"][tier][cls])
        else:
            c = w["classes"][cls]
            dmg, _ = w["tiers"][tier][c["base"]]
            out[item] = (dmg + c["damage_offset"], c["speed"])
    for item, (dmg, spd) in w["placed"].items():
        if item in out:
            sys.exit(f"{item} is both a tier item and a placed weapon")
        out[item] = (dmg, spd)
    return out


def patch_armor(lines: list[dict], row: dict, cap: float) -> list[dict]:
    has_armor = any(l["attribute"] == ARMOR for l in lines)
    slots = {l["slot"] for l in lines if l["slot"] in SLOTS}
    if len(slots) != 1:
        raise ValueError(f"armor slot unclear: {slots}")
    slot = slots.pop()
    cur_kb = sum(l["amount"] for l in lines if l["attribute"] == KB and l["operation"] == "addition")
    kb = num(max(row["knockback_resistance"], min(cur_kb, cap)))
    want = {KB: kb}
    if has_armor:
        want[ARMOR] = num(row[slot])
        want[TOUGH] = num(row["toughness"])
    out = [dict(l) for l in lines]
    for attr, amount in want.items():
        hits = [l for l in out if l["attribute"] == attr and l["operation"] == "addition"]
        if len(hits) > 1:
            raise ValueError(f"{len(hits)} {attr} lines")
        if hits:
            hits[0]["amount"] = amount
        elif amount:
            # Insert after the last armor/toughness/kb line so the order matches generated entries.
            idx = max([i for i, l in enumerate(out) if l["attribute"] in (ARMOR, TOUGH, KB)], default=-1) + 1
            out.insert(idx, {"attribute": attr, "amount": amount, "operation": "addition", "slot": slot})
    return out


def patch_weapon(lines: list[dict], dmg: float, spd: float) -> list[dict]:
    out = [dict(l) for l in lines]
    for attr, tooltip, base in ((DMG, dmg, 1.0), (SPD, spd, 4.0)):
        hits = [l for l in out if l["attribute"] == attr and l["operation"] == "addition" and l["slot"] == "mainhand"]
        if len(hits) != 1:
            raise ValueError(f"{len(hits)} mainhand {attr} lines")
        if abs(hits[0]["amount"] + base - tooltip) > 1e-6:
            hits[0]["amount"] = num(tooltip - base)
    return out


ENTRY_RE = re.compile(r'^  ("[^"]+"): \{\n', re.M)


def process_file(path: Path, edits: dict, notes: dict, check: bool) -> list[str]:
    text = path.read_text()
    report = []
    pieces = []
    pos = 0
    for m in ENTRY_RE.finditer(text):
        item = json.loads(m.group(1))
        if item not in edits:
            continue
        end = text.index("\n  }", m.end())
        body = text[m.end():end]
        am = re.search(r'^(    "attributes": \[\n)(.*?)(\n    \])', body, re.S | re.M)
        if not am:
            report.append(f"SKIP {item}: no attributes list")
            continue
        raw = am.group(2).split("\n")
        lines = [json.loads(r.strip().rstrip(",")) for r in raw]
        for r, l in zip(raw, lines):
            if "      " + fmt_line(l) + ("," if r.rstrip().endswith(",") else "") != r:
                raise SystemExit(f"{item}: unexpected line style {r!r}")
        try:
            new = edits[item](lines)
        except ValueError as e:
            raise SystemExit(f"{item}: {e}")
        new_body = body
        if new != lines:
            old_attrs = {o["attribute"] for o in lines}
            changed_lines = [n for n in new if n["attribute"] in old_attrs]
            for o, n in zip(lines, changed_lines):
                if o != n:
                    report.append(f"{item}: {n['attribute']} {o['amount']:g} -> {n['amount']:g}")
            for n in new:
                if n["attribute"] not in old_attrs:
                    report.append(f"{item}: + {n['attribute']} {n['amount']:g}")
            block = ",\n".join("      " + fmt_line(l) for l in new)
            new_body = body[:am.start(2)] + block + body[am.end(2):]
        note = notes.get(item)
        if note:
            line = f'    "_note": {json.dumps(note)},\n'
            nm = re.match(r'    "_note": .*,\n', new_body)
            if nm:
                if nm.group(0) != line:
                    new_body = line + new_body[nm.end():]
            else:
                new_body = line + new_body
                report.append(f"{item}: + _note")
        if new_body != body:
            pieces.append(text[pos:m.end()])
            pieces.append(new_body)
            pos = end
    pieces.append(text[pos:])
    new_text = "".join(pieces)
    if new_text != text:
        json.loads(new_text)  # still valid JSON
        if not check:
            path.write_text(new_text)
    return report


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    ap.add_argument("--only", choices=("armor", "weapons"))
    ap.add_argument("--check", action="store_true", help="print the changes without writing")
    args = ap.parse_args()
    cfg = json.loads(TARGETS.read_text())
    edits, notes = {}, {}
    if args.only in (None, "armor"):
        cap = cfg["armor"]["knockback_resistance_cap"]
        for item, row in armor_targets(cfg).items():
            edits[item] = lambda lines, row=row: patch_armor(lines, row, cap)
            if item.startswith("monsterexpansion:"):
                notes[item] = cfg["armor"]["defense_only_note"]
    if args.only in (None, "weapons"):
        for item, (dmg, spd) in weapon_targets(cfg).items():
            edits[item] = lambda lines, d=dmg, s=spd: patch_weapon(lines, d, s)
            if item in cfg["notes"]:
                notes[item] = cfg["notes"][item]
    seen = set()
    report = []
    for path in sorted(ITEMS_DIR.glob("*.json")):
        ids = set(json.loads(path.read_text()))
        seen |= ids & edits.keys()
        report += process_file(path, edits, notes, args.check)
    missing = sorted(edits.keys() - seen)
    for item in missing:
        report.append(f"MISSING {item}: no entry in {ITEMS_DIR}")
    print("\n".join(report) if report else "No changes.")
    changed = len({r.split(":")[0] + ":" + r.split(":")[1] for r in report if not r.startswith(("MISSING", "SKIP"))})
    print(f"{len(edits)} targets, {changed} entries {'to change' if args.check else 'changed'}, {len(missing)} missing")
    return 1 if (args.check and report) or missing else 0


if __name__ == "__main__":
    sys.exit(main())
