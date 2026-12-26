#!/usr/bin/env python3
"""Boots a dev server, runs a few commands and fails on mod-related load errors."""
import pathlib, re, subprocess, sys, threading, time

run = pathlib.Path("run")
run.mkdir(exist_ok=True)
(run / "eula.txt").write_text("eula=true\n")
(run / "server.properties").write_text("online-mode=false\nlevel-seed=12345\nmax-tick-time=-1\n")

proc = subprocess.Popen(["./gradlew", "runServer", "--console=plain"], stdin=subprocess.PIPE,
                        stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, bufsize=1)
lines, ready = [], threading.Event()


def pump():
    for line in proc.stdout:
        lines.append(line)
        print(line, end="", flush=True)
        if "Done (" in line:
            ready.set()


reader = threading.Thread(target=pump)
reader.start()
booted = ready.wait(900)
if booted:
    for cmd in ["forceload add 0 0 31 31",
                "locate structure astralith:shrine_mountain",
                "locate structure astralith:shrine_deep_dark",
                "execute in minecraft:the_nether run locate structure astralith:shrine_nether",
                "place structure astralith:shrine_mountain 8 120 8",
                "loot spawn 0 120 0 loot astralith:chests/astralith_shrine",
                "loot spawn 0 120 0 loot minecraft:chests/ancient_city",
                "locate structure astralith:solarite_site",
                "place structure astralith:aquarite_site 8 120 8",
                "execute in minecraft:the_end run locate structure astralith:eclipsium_site",
                "loot spawn 0 120 0 loot minecraft:entities/wither",
                "setblock 1 130 1 astralith:astralith_block",
                "summon minecraft:item 2 130 2 {Item:{id:\"astralith:astralith_sword\",count:1}}"]:
        proc.stdin.write(cmd + "\n")
        proc.stdin.flush()
        time.sleep(20)
    proc.stdin.write("stop\n")
    proc.stdin.flush()
try:
    proc.wait(180)
except subprocess.TimeoutExpired:
    proc.kill()
reader.join(30)

bad = [l for l in lines if re.search(r"ERROR|Exception|Couldn't|Failed to (load|parse)|Unknown or incomplete command", l)]
print("\n===== SMOKE TEST SUMMARY =====")
print("server booted:", booted)
print("suspicious lines:", len(bad))
print("".join(bad[:60]))
sys.exit(0 if booted and not any("astralith" in l.lower() for l in bad) else 1)
