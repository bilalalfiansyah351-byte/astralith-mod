#!/usr/bin/env python3
"""Generates every JSON resource and placeholder texture (standard library only)."""
import json, random, struct, zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent / "src/main/resources"
A = ROOT / "assets/astralith"
D = ROOT / "data/astralith"
MC = ROOT / "data/minecraft"
M = "astralith:"


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def png(path, w, h, pixel):
    raw = b"".join(b"\0" + b"".join(bytes(pixel(x, y)) for x in range(w)) for y in range(h))
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                     + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


DARK, MID, GLOW, STAR, CLEAR = (22, 12, 56, 255), (74, 42, 170, 255), (150, 84, 240, 255), (130, 220, 255, 255), (0, 0, 0, 0)
STICK = (90, 70, 60, 255)

SHAPES = {
    "sword": ["..............##", ".............###", "............###.", "...........###..", "..........###...",
              ".........###....", "........###.....", "..##...###......", "..###.###.......", "...#####........",
              "....###.........", "...ss###........", "..sss.##........", ".sss............", "sss.............", "ss.............."],
    "pickaxe": ["................", "....######......", "...#########....", "....#...####....", "..........###...",
                ".........ss###..", "........sss.##..", ".......sss..##..", "......sss...##..", ".....sss.....#..",
                "....sss......#..", "...sss..........", "..sss...........", ".sss............", "sss.............", "ss.............."],
    "axe": ["................", "........##......", ".......####.....", "......######....", ".....#######....",
            ".....######s....", "......###sss....", ".........sss....", "........sss.....", ".......sss......",
            "......sss.......", ".....sss........", "....sss.........", "...sss..........", "..sss...........", "..ss............"],
    "shovel": ["................", "...........###..", "..........#####.", ".........######.", ".........#####..",
               "........s####...", ".......sss#.....", "......sss.......", ".....sss........", "....sss.........",
               "...sss..........", "..sss...........", ".sss............", "sss.............", "ss..............", "................"],
    "hoe": ["................", ".......#####....", "......#######...", "..........####..", "..........ss##..",
            ".........sss....", "........sss.....", ".......sss......", "......sss.......", ".....sss........",
            "....sss.........", "...sss..........", "..sss...........", ".sss............", "sss.............", "ss.............."],
    "ingot": ["................"] * 4 + [".......#######..", "......########..", ".....########...", "....########.##.",
              "...########.###.", "..########.###..", "..##########....", "..#########....."] + ["................"] * 4,
    "raw": ["................"] * 3 + ["......####......", "....########....", "...##########...", "..###########...",
            "..############..", "...###########..", "...##########...", "....########....", "......####......"] + ["................"] * 4,
    "template": ["................", "...##########...", "..############..", "..##........##..", "..##..####..##..",
                 "..##.######.##..", "..##.##..##.##..", "..##.##..##.##..", "..##.######.##..", "..##..####..##..",
                 "..##...##...##..", "..##..####..##..", "..##........##..", "..############..", "...##########...", "................"],
    "helmet": ["................"] * 3 + ["....########....", "...##########...", "..############..", "..############..",
               "..###......###..", "..###......###..", "..##........##.."] + ["................"] * 6,
    "chestplate": ["................", "..###......###..", ".#####....#####.", ".##############.", ".##############.",
                   "..############..", "...##########...", "...##########...", "...##########...", "...##########...",
                   "...##########...", "...##########..."] + ["................"] * 4,
    "leggings": ["................", "...##########...", "...##########...", "...##########...", "...####..####...",
                 "...###....###...", "...###....###...", "...###....###...", "...###....###...", "...###....###...",
                 "...###....###...", "...###....###..."] + ["................"] * 4,
    "boots": ["................"] * 6 + ["...###....###...", "...###....###...", "...###....###...", "..####....####..",
              ".#####....#####.", ".#####....#####."] + ["................"] * 4,
}


def item_texture(name, shape):
    rows = SHAPES[shape]
    rng = random.Random(name)
    def solid(x, y):
        return 0 <= x < 16 and 0 <= y < 16 and rows[y][x] == "#"
    def pixel(x, y):
        c = rows[y][x]
        if c == "s":
            return STICK
        if c != "#":
            return CLEAR
        if not (solid(x - 1, y) and solid(x + 1, y) and solid(x, y - 1) and solid(x, y + 1)):
            return GLOW
        return STAR if rng.random() < 0.08 else MID
    png(A / f"textures/item/{name}.png", 16, 16, pixel)


def block_texture(name, base, ore):
    rng = random.Random(name)
    grid = [[tuple(max(0, min(255, c + rng.randint(-10, 10))) for c in base) + (255,) for _ in range(16)] for _ in range(16)]
    if ore:
        for cx, cy in ((3, 3), (11, 4), (6, 9), (12, 12), (2, 13)):
            for dx, dy, col in ((0, 0, STAR), (1, 0, GLOW), (0, 1, GLOW), (1, 1, MID), (-1, 0, MID), (0, -1, MID)):
                grid[(cy + dy) % 16][(cx + dx) % 16] = col
    else:
        for y in range(16):
            for x in range(16):
                edge = x in (0, 15) or y in (0, 15)
                grid[y][x] = GLOW if edge else (STAR if rng.random() < 0.05 else (DARK if (x + y) % 5 == 0 else MID))
    png(A / f"textures/block/{name}.png", 16, 16, lambda x, y: grid[y][x])


TOOLS = ["sword", "pickaxe", "axe", "shovel", "hoe"]
ARMOR = ["helmet", "chestplate", "leggings", "boots"]
ITEMS = {"raw_astralith": "raw", "astralith_ingot": "ingot", "astralith_upgrade_smithing_template": "template",
         **{f"astralith_{n}": n for n in TOOLS + ARMOR}}
ORES = {"astralith_ore": (125, 125, 125), "deepslate_astralith_ore": (72, 72, 78), "nether_astralith_ore": (105, 36, 36)}
BLOCKS = list(ORES) + ["astralith_block"]

# Models, item definitions, blockstates, textures
for name, shape in ITEMS.items():
    item_texture(name, shape)
    parent = "minecraft:item/handheld" if shape in TOOLS else "minecraft:item/generated"
    write(A / f"models/item/{name}.json", {"parent": parent, "textures": {"layer0": f"{M}item/{name}"}})
    write(A / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{M}item/{name}"}})
for name in BLOCKS:
    block_texture(name, ORES.get(name, (0, 0, 0)), name in ORES)
    write(A / f"models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{M}block/{name}"}})
    write(A / f"blockstates/{name}.json", {"variants": {"": {"model": f"{M}block/{name}"}}})
    write(A / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{M}block/{name}"}})

# Worn armor
write(A / "equipment/astralith.json", {"layers": {k: [{"texture": M + "astralith"}] for k in ("humanoid", "humanoid_leggings")}})
for layer in ("humanoid", "humanoid_leggings"):
    rng = random.Random(layer)
    png(A / f"textures/entity/equipment/{layer}/astralith.png", 64, 32,
        lambda x, y: STAR if rng.random() < 0.03 else (GLOW if x % 8 == 0 or y % 8 == 0 else MID))
png(A / "icon.png", 64, 64, lambda x, y: GLOW if abs(x - 32) + abs(y - 32) < 24 else DARK)

# Language
lang = {"itemGroup.astralith": "Astralith",
        "item.astralith.smithing_template.applies_to": "Netherite Equipment",
        "item.astralith.smithing_template.ingredients": "Astralith Ingot",
        "item.astralith.smithing_template.base_slot": "Add Netherite armor or tool",
        "item.astralith.smithing_template.additions_slot": "Add Astralith Ingot"}
for name in ITEMS:
    lang[f"item.astralith.{name}"] = name.replace("_", " ").title()
for name in BLOCKS:
    lang[f"block.astralith.{name}"] = name.replace("_", " ").title()
write(A / "lang/en_us.json", lang)


# Recipes
def recipe(name, obj):
    write(D / f"recipe/{name}.json", obj)


def shaped(name, pattern, key, result, count=1):
    recipe(name, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
                  "result": {"id": result, "count": count}})


shaped("astralith_block", ["###", "###", "###"], {"#": M + "astralith_ingot"}, M + "astralith_block")
recipe("astralith_ingot_from_block", {"type": "minecraft:crafting_shapeless", "category": "misc",
       "ingredients": [M + "astralith_block"], "result": {"id": M + "astralith_ingot", "count": 9}})
shaped("astralith_upgrade_smithing_template", ["DAD", "DND", "DDD"],
       {"D": "minecraft:diamond", "A": M + "astralith_ingot", "N": "minecraft:netherite_upgrade_smithing_template"},
       M + "astralith_upgrade_smithing_template")
shaped("astralith_upgrade_smithing_template_copy", ["DTD", "DOD", "DDD"],
       {"D": "minecraft:diamond", "T": M + "astralith_upgrade_smithing_template", "O": "minecraft:crying_obsidian"},
       M + "astralith_upgrade_smithing_template", 2)
for source in ["raw_astralith"] + list(ORES):
    for kind, time in (("smelting", 200), ("blasting", 100)):
        recipe(f"astralith_ingot_from_{kind}_{source}", {"type": f"minecraft:{kind}", "category": "misc",
               "ingredient": M + source, "result": {"id": M + "astralith_ingot"}, "experience": 3.0, "cookingtime": time})
for gear in TOOLS + ARMOR:
    recipe(f"astralith_{gear}_smithing", {"type": "minecraft:smithing_transform",
           "template": M + "astralith_upgrade_smithing_template", "base": f"minecraft:netherite_{gear}",
           "addition": M + "astralith_ingot", "result": {"id": f"{M}astralith_{gear}"}})

# Block loot
silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
    {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
for ore in ORES:
    write(D / f"loot_table/blocks/{ore}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": M + ore, "conditions": [silk]},
            {"type": "minecraft:item", "name": M + "raw_astralith", "functions": [
                {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                {"function": "minecraft:explosion_decay"}]}]}]}]})
write(D / "loot_table/blocks/astralith_block.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
      "entries": [{"type": "minecraft:item", "name": M + "astralith_block"}],
      "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def entry(name, weight, lo, hi):
    return {"type": "minecraft:item", "name": name, "weight": weight,
            "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}


write(D / "loot_table/chests/astralith_shrine.json", {"type": "minecraft:chest", "pools": [
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": M + "astralith_upgrade_smithing_template"}]},
    {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "entries": [
        entry(M + "astralith_ingot", 3, 1, 3), entry(M + "raw_astralith", 5, 1, 4),
        entry("minecraft:diamond", 4, 1, 4), entry("minecraft:golden_apple", 2, 1, 2)]}]})


# Tags
def tag(path, values):
    write(path, {"replace": False, "values": values})


ids = lambda names: [M + n for n in names]
tag(MC / "tags/block/mineable/pickaxe.json", ids(BLOCKS))
for tier in ("wooden", "stone", "copper", "iron", "gold", "diamond"):
    tag(MC / f"tags/block/incorrect_for_{tier}_tool.json", ids(BLOCKS))
tag(MC / "tags/block/beacon_base_blocks.json", [M + "astralith_block"])
tag(D / "tags/block/incorrect_for_astralith_tool.json", [])
tag(D / "tags/item/astralith_repair.json", [M + "astralith_ingot"])
for tag_name, gear in (("swords", "sword"), ("pickaxes", "pickaxe"), ("axes", "axe"), ("shovels", "shovel"),
                       ("hoes", "hoe"), ("head_armor", "helmet"), ("chest_armor", "chestplate"),
                       ("leg_armor", "leggings"), ("foot_armor", "boots")):
    tag(MC / f"tags/item/{tag_name}.json", [f"{M}astralith_{gear}"])
tag(MC / "tags/item/trimmable_armor.json", ids(f"astralith_{n}" for n in ARMOR))


# Ore worldgen
def target(kind, name, block):
    key = "tag" if kind == "tag_match" else "block"
    return {"target": {"predicate_type": f"minecraft:{kind}", key: name}, "state": {"Name": M + block}}


def ore_config(name, size, discard, targets):
    write(D / f"worldgen/configured_feature/{name}.json", {"type": "minecraft:ore", "config": {
        "size": size, "discard_chance_on_air_exposure": discard, "targets": targets}})


def placed(name, feature, count, lo, hi):
    write(D / f"worldgen/placed_feature/{name}.json", {"feature": M + feature, "placement": [
        {"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
        {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
         "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}},
        {"type": "minecraft:biome"}]})


ore_config("ore_astralith_overworld", 3, 0.7, [
    target("tag_match", "minecraft:stone_ore_replaceables", "astralith_ore"),
    target("tag_match", "minecraft:deepslate_ore_replaceables", "deepslate_astralith_ore")])
ore_config("ore_astralith_nether", 3, 0.5, [
    target("tag_match", "minecraft:base_stone_nether", "nether_astralith_ore"),
    target("block_match", "minecraft:soul_soil", "nether_astralith_ore"),
    target("block_match", "minecraft:soul_sand", "nether_astralith_ore")])
placed("ore_astralith_overworld", "ore_astralith_overworld", 2, -64, -20)
placed("ore_astralith_nether_rich", "ore_astralith_nether", 4, 8, 110)
placed("ore_astralith_nether_sparse", "ore_astralith_nether", 1, 8, 110)

# Structures
for name, biomes, mode, step, adapt, spacing, sep, salt in (
        ("mountain", ["#minecraft:is_mountain", "#minecraft:is_badlands", "minecraft:windswept_hills",
                      "minecraft:windswept_forest", "minecraft:windswept_gravelly_hills",
                      "minecraft:windswept_savanna", "minecraft:savanna_plateau"],
         "surface", "surface_structures", "beard_thin", 32, 12, 71230411),
        ("deep_dark", ["minecraft:deep_dark"], "deep", "underground_structures", "none", 24, 8, 71230412),
        ("nether", ["#minecraft:is_nether"], "nether", "underground_decoration", "none", 36, 14, 71230413)):
    write(D / f"tags/worldgen/biome/has_structure/shrine_{name}.json", {"replace": False, "values": biomes})
    write(D / f"worldgen/structure/shrine_{name}.json", {"type": "astralith:shrine",
          "biomes": f"#{M}has_structure/shrine_{name}", "step": step, "spawn_overrides": {},
          "terrain_adaptation": adapt, "mode": mode})
    write(D / f"worldgen/structure_set/shrine_{name}.json", {
        "structures": [{"structure": f"{M}shrine_{name}", "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": sep, "salt": salt}})

write(ROOT / "fabric.mod.json", {
    "schemaVersion": 1, "id": "astralith", "version": "${version}", "name": "Astralith",
    "description": "An end-game tier far beyond Netherite.", "license": "All-Rights-Reserved",
    "icon": "assets/astralith/icon.png", "environment": "*",
    "entrypoints": {"main": ["com.astralith.AstralithMod"]},
    "depends": {"fabricloader": ">=0.18.0", "minecraft": "~1.21.11", "java": ">=21", "fabric-api": "*"}})
print("generated", sum(1 for p in ROOT.rglob("*") if p.is_file()), "files")
