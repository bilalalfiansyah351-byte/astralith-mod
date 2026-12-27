#!/usr/bin/env python3
"""Draws the item icons and worn armor layers (standard library only)."""
import pathlib, struct, zlib

ROOT = pathlib.Path("src/main/resources/assets/godarmor/textures")
EDGE, GOLD, LIGHT, GEM = (110, 70, 10, 255), (240, 180, 40, 255), (255, 236, 150, 255), (90, 240, 255, 255)
CLEAR = (0, 0, 0, 0)


def save(path, px):
    path.parent.mkdir(parents=True, exist_ok=True)
    raw = b"".join(b"\x00" + bytes(v for p in row for v in p) for row in px)

    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data))

    header = struct.pack(">IIBBBBB", len(px[0]), len(px), 8, 6, 0, 0, 0)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw))
                     + chunk(b"IEND", b""))


ICONS = {
    "helmet": ["..........", "..######..", ".#llllll#.", "#llooooll#", "#oooggooo#", "#oo####oo#", "#o#....#o#", "###....###"],
    "chestplate": ["###....###", "#ll####ll#", "#oolllloo#", "###oggo###", "..#oggo#..", "..#oooo#..", "..#oooo#..", "..######.."],
    "leggings": ["..######..", "..#llll#..", "..#oggo#..", "..#o##o#..", "..#o##o#..", "..#o##o#..", "..#o##o#..", "..###.###."],
    "boots": ["..........", ".###..###.", ".#l#..#l#.", ".#o#..#o#.", ".#g#..#g#.", "##o#..#o##", "#oo#..#oo#", "####..####"],
}
COLORS = {"#": EDGE, "o": GOLD, "l": LIGHT, "g": GEM, ".": CLEAR}

for name, art in ICONS.items():
    px = [[CLEAR] * 16 for _ in range(16)]
    for y, row in enumerate(art):
        for x, c in enumerate(row):
            px[y + 4][x + 3] = COLORS[c]
    save(ROOT / "item" / f"immortal_{name}.png", px)


def fill(px, x0, y0, x1, y1):
    for y in range(y0, y1):
        for x in range(x0, x1):
            edge = x in (x0, x1 - 1) or y in (y0, y1 - 1)
            px[y][x] = EDGE if edge else LIGHT if (x + y) % 5 == 0 else GOLD


def layer():
    return [[CLEAR] * 64 for _ in range(32)]


body = layer()
# head: top, then right / front / left / back
fill(body, 8, 0, 16, 8)
for x in (0, 8, 16, 24):
    fill(body, x, 8, x + 8, 16)
for y in range(11, 16):
    for x in range(9, 15):
        body[y][x] = CLEAR
body[9][11] = body[9][12] = GEM
# torso and arms
fill(body, 20, 16, 36, 20)
for x0, x1 in ((16, 20), (20, 28), (28, 32), (32, 40)):
    fill(body, x0, 20, x1, 32)
for y in (23, 24):
    body[y][23] = body[y][24] = GEM
fill(body, 44, 16, 52, 20)
for x in (40, 44, 48, 52):
    fill(body, x, 20, x + 4, 28)
# boots: bottom of the leg plus the sole
fill(body, 8, 16, 12, 20)
for x in (0, 4, 8, 12):
    fill(body, x, 26, x + 4, 32)
save(ROOT / "entity/equipment/humanoid/immortal.png", body)

legs = layer()
for x0, x1 in ((16, 20), (20, 28), (28, 32), (32, 40)):
    fill(legs, x0, 27, x1, 32)
fill(legs, 4, 16, 8, 20)
for x in (0, 4, 8, 12):
    fill(legs, x, 20, x + 4, 30)
save(ROOT / "entity/equipment/humanoid_leggings/immortal.png", legs)
