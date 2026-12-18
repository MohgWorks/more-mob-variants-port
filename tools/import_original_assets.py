"""Import textures from the original More Mob Variants (CC0, nyuppo/MobVariants @ 1.21)
and write the 26.4 data-driven variant files.

Usage: python3 tools/import_original_assets.py <path to MobVariants checkout> <path to 26.4 vanilla textures/entity dir>
"""
import json, os, shutil, sys
from PIL import Image

SRC = sys.argv[1] + "/src/main/resources/assets/moremobvariants/textures/entity/"
VAN = sys.argv[2].rstrip("/") + "/"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = ROOT + "/common/src/main/resources/assets/moremobvariants/textures/entity/"
DATA = ROOT + "/common/src/main/resources/data/moremobvariants/"
NS = "moremobvariants"


def save(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def pad64(img):
    """26.x pig/cow textures are 64x64; the old 64x32 layout sits in the top half unchanged."""
    out = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    out.paste(img, (0, 0))
    return out


def cow_muzzle(img):
    """26.x cows have a separate muzzle cube (6x3x1 at uv 1,33). Build it from the
    bottom rows of the old head front face (head front = x 6..13, y 6..13)."""
    out = pad64(img)
    px = img.load()
    o = out.load()
    front = [[px[7 + x, 11 + y] for x in range(6)] for y in range(3)]
    # net for w=6 h=3 d=1 at (1,33): top (2,33) bottom (8,33) right (1,34) front (2,34) left (8,34) back (9,34)
    for y in range(3):
        for x in range(6):
            o[2 + x, 34 + y] = front[y][x]
            o[9 + x, 34 + y] = front[y][x]
        o[1, 34 + y] = front[y][0]
        o[8, 34 + y] = front[y][5]
    for x in range(6):
        o[2 + x, 33] = front[0][x]
        o[8 + x, 33] = front[2][x]
    return out


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def conds(weight, biome=None, priority=0):
    c = {"priority": priority}
    if biome:
        c["condition"] = {"type": "minecraft:biome", "biomes": biome}
    return [dict(c) for _ in range(weight)]


# ---- pig / cow / chicken / cat: vanilla data-driven registries ----
PIGS = {"mottled": 1, "piebald": 1, "pink_footed": 1, "sooty": 1, "spotted": 1}
COWS = {"albino": 1, "ashen": 2, "cookie": 2, "cream": 1, "dairy": 2, "pinto": 2, "sunset": 2, "umbra": 1, "wooly": 2}
CHICKENS = {"amber": 2, "bronzed": 2, "gold_crested": 2, "skewbald": 2, "stormy": 2, "midnight": 1, "duck": 1}
CATS = {"doug": 1, "gray_tabby": 1, "handsome": 1, "tortoiseshell": 1}

for name, w in PIGS.items():
    save(pad64(Image.open(SRC + f"pig/{name}.png").convert("RGBA")), TEX + f"pig/{name}.png")
    write_json(DATA + f"pig_variant/{name}.json", {
        "asset_id": f"{NS}:entity/pig/{name}", "baby_asset_id": "minecraft:entity/pig/pig_temperate_baby",
        "spawn_conditions": conds(w)})
shutil.copy(SRC + "pig/mud/mud_overlay.png", os.makedirs(TEX + "pig/mud", exist_ok=True) or TEX + "pig/mud/mud_overlay.png")

for name, w in COWS.items():
    save(cow_muzzle(Image.open(SRC + f"cow/{name}.png").convert("RGBA")), TEX + f"cow/{name}.png")
    sc = conds(w)
    if name == "albino":
        sc = conds(1, "#minecraft:is_taiga")
    write_json(DATA + f"cow_variant/{name}.json", {
        "asset_id": f"{NS}:entity/cow/{name}", "baby_asset_id": "minecraft:entity/cow/cow_temperate_baby",
        "spawn_conditions": sc})

for name, w in list(CHICKENS.items()) + [("bone", 0)]:
    save(Image.open(SRC + f"chicken/{name}.png").convert("RGBA"), TEX + f"chicken/{name}.png")
    sc = conds(w) if w else conds(1, "#minecraft:is_nether", 2)
    write_json(DATA + f"chicken_variant/{name}.json", {
        "asset_id": f"{NS}:entity/chicken/{name}", "baby_asset_id": "minecraft:entity/chicken/chicken_temperate_baby",
        "spawn_conditions": sc})

for name, w in list(CATS.items()) + [("anita_hart", 1)]:
    save(Image.open(SRC + f"cat/{name}.png").convert("RGBA"), TEX + f"cat/{name}.png")
    write_json(DATA + f"cat_variant/{name}.json", {
        "asset_id": f"{NS}:entity/cat/{name}", "baby_asset_id": "minecraft:entity/cat/cat_tabby_baby",
        "spawn_conditions": conds(w)})

# ---- wolves: only the breeds vanilla does not have ----
WOLVES = {"husky": conds(1), "jupiter": conds(1), "skeleton": conds(1, "#minecraft:is_nether", 2),
          # breeding-only (and name-tag) breeds: never chosen by natural spawning
          "basenji": [], "french_bulldog": [], "german_shepherd": [], "golden_retriever": [], "white_terrier": []}
for name, sc in WOLVES.items():
    for mood in ("wild", "tame", "angry"):
        save(Image.open(SRC + f"wolf/{name}_{mood}.png").convert("RGBA"), TEX + f"wolf/{name}_{mood}.png")
    write_json(DATA + f"wolf_variant/{name}.json", {
        "assets": {m: f"{NS}:entity/wolf/{name}_{m}" for m in ("wild", "tame", "angry")},
        "baby_assets": {"wild": "minecraft:entity/wolf/wolf_baby", "tame": "minecraft:entity/wolf/wolf_tame_baby",
                        "angry": "minecraft:entity/wolf/wolf_angry_baby"},
        "spawn_conditions": sc})

# ---- zombie / skeleton / spider / sheep: our own variant system, textures only ----
for mob in ("zombie", "skeleton", "spider", "sheep"):
    for root, _, files in os.walk(SRC + mob):
        for f in files:
            rel = os.path.relpath(os.path.join(root, f), SRC)
            save(Image.open(os.path.join(root, f)).convert("RGBA"), TEX + rel)

# extra weight for the vanilla look: a second entry that reuses the vanilla temperate textures
for mob, w in (("pig", 1), ("cow", 2), ("chicken", 2)):
    write_json(DATA + f"{mob}_variant/classic.json", {
        "asset_id": f"minecraft:entity/{mob}/{mob}_temperate", "baby_asset_id": f"minecraft:entity/{mob}/{mob}_temperate_baby",
        "spawn_conditions": conds(w)})

# vanilla-texture sanity check: every imported adult texture must match its 26.4 vanilla size
CHECK = {"pig": "pig/pig_temperate.png", "cow": "cow/cow_temperate.png", "chicken": "chicken/chicken_temperate.png",
         "cat": "cat/cat_tabby.png", "wolf": "wolf/wolf.png", "zombie": "zombie/zombie.png",
         "skeleton": "skeleton/skeleton.png", "spider": "spider/spider.png", "sheep": "sheep/sheep.png"}
for mob, ref in CHECK.items():
    size = Image.open(VAN + ref).size
    for f in os.listdir(TEX + mob):
        if f.endswith(".png"):
            s = Image.open(TEX + mob + "/" + f).size
            assert s == size, (mob, f, s, size)
print("ok")
