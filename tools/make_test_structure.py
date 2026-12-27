#!/usr/bin/env python3
import gzip, pathlib, struct


def name(n):
    return struct.pack(">H", len(n)) + n.encode()


def int_list(n, values):
    return b"\x09" + name(n) + b"\x03" + struct.pack(">i", len(values)) + b"".join(struct.pack(">i", v) for v in values)


def empty_list(n):
    return b"\x09" + name(n) + b"\x0a" + struct.pack(">i", 0)


data = (b"\x0a" + name("") + b"\x03" + name("DataVersion") + struct.pack(">i", 3465) + int_list("size", [5, 5, 5])
        + empty_list("palette") + empty_list("blocks") + empty_list("entities") + b"\x00")
path = pathlib.Path("src/gametest/resources/data/godarmor/structures/empty.nbt")
path.parent.mkdir(parents=True, exist_ok=True)
path.write_bytes(gzip.compress(data))
