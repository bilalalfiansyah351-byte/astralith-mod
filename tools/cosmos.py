"""Data and textures for the 19 ores, five cosmic tiers and Omnium."""
import json
import textures

METALS = [  # name, tier, colour, worldgen dimension or None when only found in a structure
    ("lunarite", 1, (186, 196, 230), "overworld"), ("solarite", 1, (240, 190, 60), None),
    ("zephyrite", 1, (150, 232, 200), "overworld"), ("aquarite", 1, (50, 150, 230), None),
    ("pyronite", 2, (240, 100, 30), "nether"), ("bloodstone", 2, (170, 20, 40), None),
    ("voltite", 2, (245, 235, 80), "nether"), ("obsidrite", 2, (70, 50, 100), None),
    ("voidium", 3, (100, 40, 140), "end"), ("gravitite", 3, (120, 130, 160), "end"),
    ("chronite", 3, (200, 165, 90), None), ("phantomite", 3, (90, 190, 190), None),
    ("verdantium", 4, (60, 200, 80), "overworld"), ("cryonite", 4, (170, 230, 250), "overworld"),
    ("aetherium", 4, (235, 225, 255), None), ("fortunite", 4, (70, 220, 140), "overworld"),
    ("novaite", 5, (255, 150, 200), "end"), ("quasarite", 5, (110, 120, 255), "nether"),
    ("eclipsium", 5, (200, 110, 40), None),
]
TIERS = ["astralith", "nebula", "inferno", "void", "celestial", "singularity", "omnium"]
COLOURS = {"nebula": (90, 120, 220), "inferno": (210, 70, 40), "void": (110, 50, 160),
           "celestial": (235, 210, 130), "singularity": (50, 60, 90), "omnium": (60, 200, 220)}
GEAR = ["sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots"]
STRUCTURES = {  # metal: (biomes, mode, step)
    "solarite": (["minecraft:desert"], "surface", "surface_structures"),
    "aquarite": (["#minecraft:is_deep_ocean"], "ocean", "surface_structures"),
    "bloodstone": (["#minecraft:is_nether"], "nether", "underground_decoration"),
    "obsidrite": (["minecraft:basalt_deltas", "minecraft:nether_wastes"], "nether", "underground_decoration"),
    "chronite": (["minecraft:end_highlands", "minecraft:end_midlands"], "end", "surface_structures"),
    "phantomite": (["minecraft:deep_dark"], "deep", "underground_structures"),
    "aetherium": (["#minecraft:is_mountain", "minecraft:plains"], "sky", "surface_structures"),
    "eclipsium": (["minecraft:end_highlands"], "end", "surface_structures"),
}


def palette(c):
    def scale(f):
        return tuple(max(0, min(255, int(v * f))) for v in c)
    textures.OUT, textures.DARK, textures.MID = scale(0.25), scale(0.5), scale(0.75)
    textures.LIGHT, textures.HIGH = c, tuple((v + 255) // 2 for v in c)
    textures.SPARK = (255, 255, 255)
    textures.ACCENT = (c[1], c[2], c[0])


def generate(g):
    A, D, MC, M, ROOT, SHAPES = g["A"], g["D"], g["MC"], g["M"], g["ROOT"], g["SHAPES"]
    write, shaped, recipe = g["write"], g["shaped"], g["recipe"]
    saved = (textures.OUT, textures.DARK, textures.MID, textures.LIGHT, textures.HIGH, textures.SPARK, textures.ACCENT)
    lang = json.loads((A / "lang/en_us.json").read_text())

    def add_tag(path, values):
        old = json.loads(path.read_text())["values"] if path.exists() else []
        write(path, {"replace": False, "values": list(dict.fromkeys(old + values))})

    def item(name, shape, accent=False):
        textures.item(A / f"textures/item/{name}.png", SHAPES[shape], name, accent)
        parent = "minecraft:item/handheld" if shape in ("sword", "pickaxe", "axe", "shovel", "hoe", "bow") else "minecraft:item/generated"
        write(A / f"models/item/{name}.json", {"parent": parent, "textures": {"layer0": f"{M}item/{name}"}})
        write(A / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{M}item/{name}"}})
        lang.setdefault(f"item.astralith.{name}", name.replace("_", " ").title())

    def block(name, ore_base=None):
        path = A / f"textures/block/{name}.png"
        textures.ore(path, ore_base, name) if ore_base else textures.block(path, name)
        write(A / f"models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{M}block/{name}"}})
        write(A / f"blockstates/{name}.json", {"variants": {"": {"model": f"{M}block/{name}"}}})
        write(A / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{M}block/{name}"}})
        lang[f"block.astralith.{name}"] = name.replace("_", " ").title()
        add_tag(MC / "tags/block/mineable/pickaxe.json", [M + name])

    def self_drop(name):
        write(D / f"loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
              "entries": [{"type": "minecraft:item", "name": M + name}]}]})

    def pack(name, ingot):
        shaped(name + "_block", ["###", "###", "###"], {"#": M + ingot}, f"{M}{name}_block")
        recipe(f"{ingot}_from_block", {"type": "minecraft:crafting_shapeless", "category": "misc",
               "ingredients": [f"{M}{name}_block"], "result": {"id": M + ingot, "count": 9}})

    silk = g["silk"]
    bases = {"overworld": (125, 125, 125), "nether": (105, 36, 36), "end": (220, 222, 160), None: (60, 60, 68)}
    for name, tier, colour, dim in METALS:
        palette(colour)
        block(name + "_ore", bases[dim])
        block(name + "_block")
        self_drop(name + "_block")
        item("raw_" + name, "raw")
        item(name + "_ingot", "ingot")
        pack(name, name + "_ingot")
        write(D / f"loot_table/blocks/{name}_ore.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{
            "type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"{M}{name}_ore", "conditions": [silk]},
                {"type": "minecraft:item", "name": f"{M}raw_{name}", "functions": [
                    {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                    {"function": "minecraft:explosion_decay"}]}]}]}]})
        for source in ("raw_" + name, name + "_ore"):
            for kind, time in (("smelting", 200), ("blasting", 100)):
                recipe(f"{name}_ingot_from_{kind}_{source}", {"type": f"minecraft:{kind}", "category": "misc",
                       "ingredient": M + source, "result": {"id": f"{M}{name}_ingot"}, "experience": 3.0, "cookingtime": time})
        # Ore of tier N needs a tool of tier N-1 or higher.
        add_tag(D / f"tags/block/needs_tier_{tier}.json", [f"{M}{name}_ore"])
        if dim:
            target = {"overworld": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:base_stone_overworld"},
                      "nether": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:base_stone_nether"},
                      "end": {"predicate_type": "minecraft:block_match", "block": "minecraft:end_stone"}}[dim]
            write(D / f"worldgen/configured_feature/ore_{name}.json", {"type": "minecraft:ore", "config": {
                  "size": 3, "discard_chance_on_air_exposure": 0.0,
                  "targets": [{"target": target, "state": {"Name": f"{M}{name}_ore"}}]}})
            lo, hi = {"overworld": (-64, 0), "nether": (8, 118), "end": (10, 75)}[dim]
            g["placed"]("ore_" + name, "ore_" + name, max(1, 6 - tier), lo, hi)
        else:
            biomes, mode, step = STRUCTURES[name]
            write(D / f"tags/worldgen/biome/has_structure/{name}.json", {"replace": False, "values": biomes})
            write(D / f"worldgen/structure/{name}_site.json", {"type": "astralith:shrine",
                  "biomes": f"#{M}has_structure/{name}", "step": step, "spawn_overrides": {},
                  "terrain_adaptation": "none", "mode": mode, "ore": name + "_ore"})
            write(D / f"worldgen/structure_set/{name}_site.json", {"structures": [{"structure": f"{M}{name}_site", "weight": 1}],
                  "placement": {"type": "minecraft:random_spread", "spacing": 28, "separation": 10,
                                "salt": 81000000 + len(name) * 977 + ord(name[0])}})

    previous = "astralith"
    for number, tier in enumerate(TIERS[1:], start=1):
        palette(COLOURS[tier])
        item(tier + "_ingot", "ingot", accent=True)
        block(tier + "_block")
        self_drop(tier + "_block")
        pack(tier, tier + "_ingot")
        for gear in GEAR:
            item(f"{tier}_{gear}", gear)
        write(A / f"equipment/{tier}.json", {"layers": {k: [{"texture": M + tier}] for k in ("humanoid", "humanoid_leggings")}})
        for layer in ("humanoid", "humanoid_leggings"):
            textures.armor_layer(A / f"textures/entity/equipment/{layer}/{tier}.png", layer == "humanoid_leggings")
        add_tag(D / f"tags/item/{tier}_repair.json", [f"{M}{tier}_ingot"])
        template = M + ("omnium" if tier == "omnium" else "astralith") + "_upgrade_smithing_template"
        for gear in GEAR:
            recipe(f"{tier}_{gear}_smithing", {"type": "minecraft:smithing_transform", "template": template,
                   "base": f"{M}{previous}_{gear}", "addition": f"{M}{tier}_ingot", "result": {"id": f"{M}{tier}_{gear}"}})
        if tier != "omnium":
            metals = [M + m[0] + "_ingot" for m in METALS if m[1] == number]
            if number == 5:
                metals.append(M + "genesis_core")
            recipe(tier + "_ingot", {"type": "minecraft:crafting_shapeless", "category": "misc",
                   "ingredients": metals, "result": {"id": f"{M}{tier}_ingot"}})
        previous = tier
    for tag_name, gear in zip(("swords", "pickaxes", "axes", "shovels", "hoes", "head_armor", "chest_armor",
                               "leg_armor", "foot_armor"), GEAR):
        add_tag(MC / f"tags/item/{tag_name}.json", [f"{M}{t}_{gear}" for t in TIERS[1:]])
    add_tag(MC / "tags/item/enchantable/bow.json", [M + "omnium_bow"])

    # Mining gates
    for material in ("wooden", "stone", "copper", "iron", "gold", "diamond"):
        add_tag(MC / f"tags/block/incorrect_for_{material}_tool.json", [f"#{M}needs_tier_{i}" for i in range(1, 6)])
    add_tag(MC / "tags/block/incorrect_for_netherite_tool.json", [f"#{M}needs_tier_{i}" for i in range(2, 6)])
    add_tag(D / "tags/block/incorrect_for_astralith_tool.json", [f"#{M}needs_tier_{i}" for i in range(2, 6)])
    for number, tier in enumerate(TIERS[1:], start=1):
        write(D / f"tags/block/incorrect_for_{tier}_tool.json",
              {"replace": False, "values": [f"#{M}needs_tier_{i}" for i in range(number + 2, 6)]})

    # Special items
    SHAPES["bow"] = ["................", ".....########...", "....##.....s#...", "...##.....s.....", "..##.....s......",
                     "..#.....s.......", "..#....s........", "..#...s.........", "..#..s..........", "..#.s...........",
                     "..#s............", "..#.............", "................", "................", "................", "................"]
    palette(COLOURS["omnium"])
    item("omnium_bow", "bow")
    item("omnium_upgrade_smithing_template", "template", accent=True)
    palette((255, 120, 220))
    item("genesis_core", "raw", accent=True)
    palette((225, 205, 160))
    item("cosmoforge_guide", "template")
    for i in (1, 2, 3):
        item(f"torn_page_{i}", "template", accent=i > 1)
    item("restored_page", "template", accent=True)
    lang["itemGroup.astralith"] = "Astralith: Cosmoforge"
    shaped("cosmoforge_guide", ["AB"], {"A": "minecraft:book", "B": "minecraft:amethyst_shard"}, M + "cosmoforge_guide")
    recipe("restored_page", {"type": "minecraft:crafting_shapeless", "category": "misc",
           "ingredients": [f"{M}torn_page_{i}" for i in (1, 2, 3)], "result": {"id": M + "restored_page"}})
    recipe("omnium_ingot", {"type": "minecraft:crafting_shapeless", "category": "misc",
           "ingredients": [f"{M}{t}_block" for t in TIERS[:6]] + [M + "restored_page"],
           "result": {"id": M + "omnium_ingot", "count": 4}})
    shaped("omnium_upgrade_smithing_template", ["DSD", "SGS", "DSD"],
           {"D": "minecraft:diamond_block", "S": "minecraft:nether_star", "G": M + "genesis_core"},
           M + "omnium_upgrade_smithing_template")
    recipe("omnium_bow_smithing", {"type": "minecraft:smithing_transform", "template": M + "omnium_upgrade_smithing_template",
           "base": M + "singularity_sword", "addition": M + "omnium_ingot", "result": {"id": M + "omnium_bow"}})

    # Advancements
    def advancement(name, parent, icon, title, text, items, frame="task"):
        data = {"display": {"icon": {"id": M + icon}, "title": title, "description": text, "frame": frame},
                "criteria": {f"c{i}": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": M + x}]}}
                             for i, x in enumerate(items)}}
        if parent:
            data["parent"] = M + parent
        else:
            data["display"]["background"] = "minecraft:gui/advancements/backgrounds/end"
        write(D / f"advancement/{name}.json", data)

    advancement("root", None, "raw_astralith", "Cosmoforge", "Debu bintang pertama", ["raw_astralith"])
    last = "root"
    for tier in TIERS[1:6]:
        advancement(tier, last, tier + "_ingot", tier.title(), f"Buat {tier.title()} Ingot", [tier + "_ingot"])
        last = tier
    advancement("secret", last, "restored_page", "Rahasia Terakhir", "Satukan halaman yang sobek", ["restored_page"], "goal")
    advancement("omnium", "secret", "omnium_ingot", "Omnium", "Cahaya dari semua cahaya", ["omnium_ingot"], "challenge")

    (textures.OUT, textures.DARK, textures.MID, textures.LIGHT, textures.HIGH, textures.SPARK, textures.ACCENT) = saved
    write(A / "lang/en_us.json", lang)
