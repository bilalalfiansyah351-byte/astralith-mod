"""Original netherite-style textures in dark purple metal, with animated shine."""
import json, random, struct, zlib

OUT, DARK, MID, LIGHT, HIGH, SPARK = ((26, 18, 34), (48, 36, 62), (73, 56, 93), (106, 83, 134),
                                     (155, 118, 200), (235, 214, 255))
WOOD, WOOD_DARK = (84, 62, 66), (48, 34, 40)
ACCENT = (196, 86, 222)
CLEAR = (0, 0, 0, 0)
FRAMES = 16


def png(path, w, h, pixel):
    raw = b"".join(b"\0" + b"".join(bytes(pixel(x, y)) for x in range(w)) for y in range(h))
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                     + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def rgba(c):
    return tuple(c) + (255,)


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def animated(path, grid, shiny, seed):
    """grid: 16x16 of RGBA; shiny: set of (x, y) metal pixels that glint."""
    rng = random.Random(seed)
    stars = rng.sample(sorted(shiny), min(4, len(shiny))) if shiny else []

    def pixel(x, y):
        f, yy = divmod(y, 16)
        c = grid[yy][x]
        if (x, yy) not in shiny:
            return c
        band = f * 3 - (x + yy)
        col = c[:3]
        if band == 0:
            col = mix(col, SPARK, 0.65)
        elif abs(band) == 1:
            col = mix(col, HIGH, 0.5)
        for i, star in enumerate(stars):
            if star == (x, yy) and (f + i * 4) % FRAMES < 2:
                col = SPARK
        return rgba(col)

    png(path, 16, 16 * FRAMES, pixel)
    path.with_name(path.name + ".mcmeta").write_text(json.dumps({"animation": {"frametime": 2}}) + "\n")


def item(path, rows, seed, accent=False):
    def solid(x, y):
        return 0 <= x < 16 and 0 <= y < 16 and rows[y][x] != "."

    grid, shiny = [[CLEAR] * 16 for _ in range(16)], set()
    for y in range(16):
        for x in range(16):
            c = rows[y][x]
            if c == ".":
                continue
            edge = not all(solid(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if c == "s":
                grid[y][x] = rgba(WOOD_DARK if (x + y) % 3 == 0 else WOOD)
                continue
            if not solid(x - 1, y) or not solid(x, y - 1):
                col = HIGH
            elif edge:
                col = OUT
            elif not solid(x - 2, y - 2):
                col = LIGHT
            elif not solid(x + 2, y + 2):
                col = DARK
            else:
                col = MID
            if accent and (x + 2 * y) % 7 == 0 and not edge:
                col = ACCENT
            grid[y][x] = rgba(col)
            shiny.add((x, y))
    animated(path, grid, shiny, seed)


def noise(rng, base, amount):
    d = rng.randint(-amount, amount)
    return tuple(max(0, min(255, c + d)) for c in base)


def ore(path, base, seed):
    rng = random.Random(seed)
    grid = [[rgba(noise(rng, base, 14)) for _ in range(16)] for _ in range(16)]
    shiny = set()
    cluster = ((0, -1, LIGHT), (1, -1, HIGH), (-1, 0, MID), (0, 0, HIGH), (1, 0, LIGHT), (2, 0, DARK),
               (0, 1, MID), (1, 1, DARK), (-1, 1, OUT), (2, 1, OUT))
    for cx, cy in ((3, 3), (11, 4), (6, 8), (12, 11), (3, 12)):
        for dx, dy, col in cluster:
            x, y = (cx + dx) % 16, (cy + dy) % 16
            grid[y][x] = rgba(col)
            if col != OUT:
                shiny.add((x, y))
    animated(path, grid, shiny, seed)


def block(path, seed):
    rng = random.Random(seed)
    grid, shiny = [[CLEAR] * 16 for _ in range(16)], set()
    for y in range(16):
        for x in range(16):
            px, py = x % 8, y % 8
            col = HIGH if px == 0 or py == 0 else OUT if px == 7 or py == 7 else noise(rng, MID, 9)
            grid[y][x] = rgba(col)
            if col != OUT:
                shiny.add((x, y))
    animated(path, grid, shiny, seed)


def armor_layer(path, leggings):
    """Vanilla humanoid UV layout (64x32)."""
    canvas = [[CLEAR] * 64 for _ in range(32)]
    rng = random.Random(str(path))

    def face(x0, y0, w, h, trim=False):
        for y in range(h):
            for x in range(w):
                col = (HIGH if y == 0 or x == 0 else OUT if y == h - 1 or x == w - 1
                       else noise(rng, MID if (x + y) % 5 else LIGHT, 7))
                if trim and y == 2 and 0 < x < w - 1:
                    col = ACCENT
                canvas[y0 + y][x0 + x] = rgba(col)

    def limb(x0, top, height):
        for i in range(4):
            face(x0 + i * 4, 20 + top, 4, height)

    if leggings:
        for x0, w in ((16, 4), (20, 8), (28, 4), (32, 8)):
            face(x0, 27, w, 5, trim=True)
        limb(0, 0, 9)
        face(4, 16, 4, 4)
    else:
        face(8, 0, 8, 8)                      # helmet top
        for x0 in (0, 16, 24):                # sides and back
            face(x0, 8, 8, 8)
        face(8, 8, 8, 8, trim=True)           # front with a face opening
        for y in range(11, 16):
            for x in range(10, 14):
                canvas[y][x] = CLEAR
        face(20, 16, 8, 4)                    # chest
        for x0, w in ((16, 4), (20, 8), (28, 4), (32, 8)):
            face(x0, 20, w, 12, trim=True)
        face(44, 16, 4, 4)                    # arms
        limb(40, 0, 8)
        limb(0, 7, 5)                         # boots
        face(8, 16, 4, 4)
    png(path, 64, 32, lambda x, y: canvas[y][x])
