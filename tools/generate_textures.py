#!/usr/bin/env python3
"""Draws the inventory icons; the worn armor layers are fully transparent."""
import pathlib, struct, zlib

ROOT = pathlib.Path("src/main/resources/assets/abadi/textures")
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
COLORS = {"#": (70, 90, 120, 255), "o": (190, 220, 255, 255), "l": (255, 255, 255, 255), "g": (120, 170, 255, 255),
          ".": CLEAR}

for name, art in ICONS.items():
    px = [[CLEAR] * 16 for _ in range(16)]
    for y, row in enumerate(art):
        for x, c in enumerate(row):
            px[y + 4][x + 3] = COLORS[c]
    save(ROOT / "item" / f"abadi_{name}.png", px)

for layer in (1, 2):
    save(ROOT / "models/armor" / f"invisible_layer_{layer}.png", [[CLEAR] * 64 for _ in range(32)])
