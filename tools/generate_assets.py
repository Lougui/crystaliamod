#!/usr/bin/env python3
"""
Génère TOUTES les ressources du mod Crystalium (textures pixel-art originales + JSON).
Usage : python3 tools/generate_assets.py   (depuis la racine du projet)

Les textures sont dessinées procéduralement : aucune ressource Mojang n'est copiée.
"""
import json
import os
import random

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets", "crystalium")
DATA = os.path.join(ROOT, "data")
MOD = "crystalium"


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


# Palette Crystalium (cyan glacé / reflets violets)
P = {
    ".": (0, 0, 0, 0),
    "K": hexc("0b2a33"),  # contour
    "D": hexc("13707d"),  # cristal sombre
    "M": hexc("27b9c4"),  # cristal moyen
    "L": hexc("7ff0ea"),  # cristal clair
    "W": hexc("e9fffd"),  # reflet
    "P": hexc("9a5cff"),  # violet
    "p": hexc("5a2aa8"),  # violet sombre
    "H": hexc("3d2614"),  # manche sombre
    "h": hexc("6e4a2a"),  # manche clair
    "G": hexc("4a4f57"),  # métal sombre
    "g": hexc("8b929c"),  # métal clair
    "R": hexc("c9304a"),  # rouge
    "r": hexc("7d1630"),  # rouge sombre
    "V": hexc("4caf50"),  # vert feuille
    "B": hexc("5b3a24"),  # cuir sombre
    "b": hexc("8a5a36"),  # cuir clair
    "Y": hexc("e8c547"),  # or
}


def write_png(img, *path):
    full = os.path.join(ASSETS, "textures", *path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


def from_ascii(rows, palette=P):
    assert len(rows) == 16, rows
    img = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        assert len(row) == 16, (row, len(row))
        for x, ch in enumerate(row):
            img.putpixel((x, y), palette[ch])
    return img


def write_json(base, rel, obj):
    full = os.path.join(base, rel)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (c[3],)


def noise_tex(base_colors, seed, size=16):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (size, size))
    for y in range(size):
        for x in range(size):
            img.putpixel((x, y), rnd.choice(base_colors))
    return img


# ---------------------------------------------------------------------------
# Textures de blocs
# ---------------------------------------------------------------------------
STONE = [hexc("7a7a7a"), hexc("6e6e6e"), hexc("858585"), hexc("747474"), hexc("8f8f8f")]
DEEPSLATE = [hexc("4d4d52"), hexc("434348"), hexc("57575c"), hexc("3b3b40")]

CRYSTAL_CLUSTERS = [
    # (x, y) haut-gauche de petits cristaux en losange
    (2, 2), (10, 3), (5, 9), (12, 11), (1, 13),
]


def draw_crystal(img, x, y, rnd):
    pts = [(1, 0, "L"), (0, 1, "M"), (1, 1, "W"), (2, 1, "M"), (1, 2, "D"), (0, 2, "D"), (2, 2, "M")]
    for dx, dy, ch in pts:
        px, py = x + dx, y + dy
        if 0 <= px < 16 and 0 <= py < 16:
            img.putpixel((px, py), P[ch] if rnd.random() > 0.1 else P["P"])


def ore(base, seed):
    rnd = random.Random(seed)
    img = noise_tex(base, seed)
    for (x, y) in CRYSTAL_CLUSTERS:
        draw_crystal(img, x, y, rnd)
    return img


def crystalium_block():
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            # facettes diagonales
            v = (x + y) % 8
            c = P["M"] if v < 3 else (P["L"] if v < 5 else P["D"])
            if (x - y) % 8 == 0:
                c = P["W"]
            img.putpixel((x, y), c)
    for i in range(16):
        for (x, y) in ((i, 0), (0, i)):
            img.putpixel((x, y), P["L"])
        for (x, y) in ((i, 15), (15, i)):
            img.putpixel((x, y), P["K"])
    img.putpixel((4, 4), P["P"])
    img.putpixel((11, 11), P["P"])
    return img


def raw_block():
    rnd = random.Random(7)
    img = noise_tex([P["D"], P["M"], shade(P["D"], 0.8), P["M"]], 7)
    for _ in range(14):
        x, y = rnd.randrange(16), rnd.randrange(16)
        img.putpixel((x, y), P["L"])
    for _ in range(6):
        x, y = rnd.randrange(16), rnd.randrange(16)
        img.putpixel((x, y), P["p"])
    return img


OBSIDIAN = [hexc("1a1024"), hexc("150c1d"), hexc("231633"), hexc("2c1b42"), hexc("120a19")]
CRACKS = [
    [],
    [(3, 2), (4, 3), (4, 4), (5, 5), (6, 5), (7, 6)],
    [(10, 9), (11, 10), (11, 11), (12, 12), (13, 12), (9, 8), (8, 7)],
    [(2, 12), (3, 11), (4, 11), (5, 10), (13, 3), (12, 4), (12, 5), (11, 6), (6, 14), (7, 13)],
]


def reinforced_obsidian(level):
    img = noise_tex(OBSIDIAN, 99)
    # grille de renfort en crystalium
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i), (i, 7), (7, i)):
            img.putpixel((x, y), P["D"])
    for (x, y) in ((0, 0), (7, 7), (15, 15), (0, 15), (15, 0), (7, 0), (0, 7), (15, 7), (7, 15)):
        img.putpixel((x, y), P["L"])
    for lv in range(1, level + 1):
        for (x, y) in CRACKS[lv]:
            img.putpixel((x, y), hexc("05030a"))
            if x + 1 < 16:
                img.putpixel((x + 1, y), hexc("e05a7a") if lv == 3 else hexc("6b4b8a"))
    return img


def tnt_side():
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            c = P["D"] if x % 4 == 0 else P["M"]
            if y < 4 or y > 11:
                c = shade(c, 0.85)
            img.putpixel((x, y), c)
    for x in range(16):
        for y in (5, 10):
            img.putpixel((x, y), P["K"])
        for y in range(6, 10):
            img.putpixel((x, y), hexc("f2f2f2"))
    # "CX" stylisé
    for (x, y) in [(3, 6), (2, 7), (2, 8), (3, 9), (4, 6), (4, 9),
                   (7, 6), (8, 7), (9, 8), (10, 9), (10, 6), (9, 7), (8, 8), (7, 9),
                   (12, 6), (13, 6), (12, 7), (12, 8), (12, 9), (13, 9)]:
        img.putpixel((x, y), P["p"])
    return img


def tnt_top(bottom=False):
    img = noise_tex([P["M"], P["D"], P["M"]], 5 if bottom else 6)
    for i in range(16):
        for (x, y) in ((i, 0), (i, 15), (0, i), (15, i)):
            img.putpixel((x, y), P["K"])
    if not bottom:
        for (x, y) in [(7, 7), (8, 7), (7, 8), (8, 8)]:
            img.putpixel((x, y), hexc("222222"))
        img.putpixel((8, 6), hexc("bbbbbb"))
        img.putpixel((9, 5), hexc("dddddd"))
    return img


METAL = [hexc("8b929c"), hexc("7d848e"), hexc("959ca6")]


def machine_base(seed):
    img = noise_tex(METAL, seed)
    for i in range(16):
        for (x, y) in ((i, 0), (0, i)):
            img.putpixel((x, y), hexc("b5bcc6"))
        for (x, y) in ((i, 15), (15, i)):
            img.putpixel((x, y), P["G"])
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        img.putpixel((x, y), P["G"])
    return img


def crusher_front(lit):
    img = machine_base(11)
    # mâchoires de broyage
    for x in range(3, 13):
        for y in range(4, 12):
            img.putpixel((x, y), hexc("1d1f22"))
    for x in range(3, 13):
        top = 4 + (x % 2)
        bot = 11 - (x % 2)
        img.putpixel((x, top), P["g"])
        img.putpixel((x, bot), P["g"])
    if lit:
        for (x, y) in [(5, 7), (6, 8), (7, 7), (8, 8), (9, 7), (10, 8), (6, 7), (9, 8)]:
            img.putpixel((x, y), P["L"])
        for (x, y) in [(7, 8), (8, 7)]:
            img.putpixel((x, y), P["W"])
    return img


def crusher_side():
    img = machine_base(12)
    for y in range(5, 11):
        img.putpixel((7, y), P["G"])
        img.putpixel((8, y), P["D"])
    return img


def crusher_top():
    img = machine_base(13)
    for x in range(4, 12):
        for y in range(4, 12):
            img.putpixel((x, y), hexc("2a2d31") if (x + y) % 2 else hexc("3a3e44"))
    return img


# ---------------------------------------------------------------------------
# Textures d'items (pixel art ASCII)
# ---------------------------------------------------------------------------
ITEMS = {
    "crystalium_ingot": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "........KKKKK...",
        "......KKWLLLMK..",
        "....KKWLLLMMDK..",
        "..KKLLLLMMMDDK..",
        "..KLMMMMMMDDK...",
        "..KMDDDDDDDK....",
        "..KKDDDDDKK.....",
        "...KKKKKK.......",
        "................",
        "................",
        "................",
    ],
    "raw_crystalium": [
        "................",
        "................",
        "................",
        "......KKK.......",
        ".....KLWMK......",
        "....KLMMMDKK....",
        "...KKMMDMMLMK...",
        "..KLMMPDDMMMDK..",
        "..KMMDDMMLMDDK..",
        "..KDMMMMMMDDK...",
        "...KDDMpDDDK....",
        "....KKDDDKK.....",
        "......KKK.......",
        "................",
        "................",
        "................",
    ],
    "crystalium_dust": [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".......L........",
        "......LWM.......",
        ".....MLMMD..L...",
        "....LMMDMMD.....",
        "...MMDMLMDMD....",
        "..L.MDMMDMDD.M..",
        "..DMMDDMDDMDDD..",
        "...DDDDDDDDDD...",
        "................",
        "................",
        "................",
    ],
    "crystalium_nugget": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "......KKK.......",
        ".....KWLMK......",
        "....KLLMMDK.....",
        "....KMMMDDK.....",
        ".....KDDDK......",
        "......KKK.......",
        "................",
        "................",
        "................",
        "................",
    ],
    "crystalium_sword": [
        "............KKK.",
        "...........KWLK.",
        "..........KWLMK.",
        ".........KWLMK..",
        "........KWLMK...",
        ".......KWLMK....",
        "......KWLMK.....",
        "..KK.KWLMK......",
        "..KPKWLMK.......",
        "...KPLMK........",
        "....KPPK........",
        "...KhKKPK.......",
        "..KhHK..KK......",
        ".KhHK...........",
        ".KHK............",
        "..K.............",
    ],
    "crystalium_pickaxe": [
        "................",
        "....KKKKKK......",
        "...KWLLLLMKK....",
        "....KKKKKMMDK...",
        "........KhKMDK..",
        ".......KhHK.KDK.",
        "......KhHK..KDK.",
        ".....KhHK...KMK.",
        "....KhHK.....K..",
        "...KhHK.........",
        "..KhHK..........",
        ".KhHK...........",
        ".KHK............",
        "..K.............",
        "................",
        "................",
    ],
    "crystalium_axe": [
        "................",
        "......KKK.......",
        ".....KWLMK......",
        "....KWLMMDK.....",
        "....KLMMDhK.....",
        ".....KMDhHK.....",
        "......KhHKDK....",
        ".....KhHK.KK....",
        "....KhHK........",
        "...KhHK.........",
        "..KhHK..........",
        ".KhHK...........",
        ".KHK............",
        "..K.............",
        "................",
        "................",
    ],
    "crystalium_shovel": [
        "................",
        "...........KKK..",
        "..........KWLMK.",
        ".........KWLMDK.",
        "........KLMMDK..",
        ".........KMDK...",
        "........KhKK....",
        ".......KhHK.....",
        "......KhHK......",
        ".....KhHK.......",
        "....KhHK........",
        "...KhHK.........",
        "..KhHK..........",
        "..KHK...........",
        "...K............",
        "................",
    ],
    "crystalium_hoe": [
        "................",
        ".....KKKKK......",
        "....KWLLMMK.....",
        ".....KKKKhMK....",
        "........KhKDK...",
        ".......KhHK.K...",
        "......KhHK......",
        ".....KhHK.......",
        "....KhHK........",
        "...KhHK.........",
        "..KhHK..........",
        ".KhHK...........",
        ".KHK............",
        "..K.............",
        "................",
        "................",
    ],
    "crystalium_hammer": [
        "...KKKKKKKKK....",
        "..KWLLLLLLMMK...",
        "..KLMMMPMMMDK...",
        "..KMMDDKDDMDK...",
        "...KKKKhKKKK....",
        ".......KhK......",
        "......KhHK......",
        "......KhHK......",
        ".....KhHK.......",
        ".....KhHK.......",
        "....KhHK........",
        "....KhHK........",
        "...KhHK.........",
        "...KHHK.........",
        "....KK..........",
        "................",
    ],
    "crystalium_helmet": [
        "................",
        "................",
        "................",
        "....KKKKKKKK....",
        "...KWLLLLLLMK...",
        "..KLMMMPMMMMDK..",
        "..KMMKKKKKKMDK..",
        "..KMK......KDK..",
        "..KDK......KDK..",
        "...K........K...",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
    ],
    "crystalium_chestplate": [
        "................",
        "..KKKK....KKKK..",
        ".KWLMK....KMLDK.",
        ".KLMMKKKKKKMMDK.",
        ".KMMMLLLLLMMMDK.",
        ".KKKMMMPMMMMKKK.",
        "...KMMMMMMMDK...",
        "...KLMMMMMMDK...",
        "...KMMMPMMMDK...",
        "...KMMMMMMDDK...",
        "...KDMMMMMDDK...",
        "...KKKKKKKKKK...",
        "................",
        "................",
        "................",
        "................",
    ],
    "crystalium_leggings": [
        "................",
        "...KKKKKKKKKK...",
        "...KLLLLLLLMK...",
        "...KMMMPMMMDK...",
        "...KMMKKKKMDK...",
        "...KMDK..KMDK...",
        "...KMDK..KMDK...",
        "...KLDK..KLDK...",
        "...KMDK..KMDK...",
        "...KMDK..KMDK...",
        "...KMDK..KMDK...",
        "...KKKK..KKKK...",
        "................",
        "................",
        "................",
        "................",
    ],
    "crystalium_boots": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "...KKKK..KKKK...",
        "...KLMK..KLMK...",
        "...KMDK..KMDK...",
        "...KMDK..KMDK...",
        "..KLMDK..KLMDK..",
        ".KLMMDK..KLMMDK.",
        ".KKKKKK..KKKKKK.",
        "................",
        "................",
        "................",
        "................",
    ],
    "crystalium_apple": [
        "................",
        "........KK......",
        ".......KhK.KK...",
        "........KHKVVK..",
        "....KKKKKKKVK...",
        "...KLWLMKMMMK...",
        "..KLWLMMMMMMDK..",
        "..KLLMMMMPMMDK..",
        "..KMMMMMMMMMDK..",
        "..KMMMMMMMMDDK..",
        "..KMMMMMMMDDDK..",
        "...KMMMMMDDDK...",
        "...KDMKKKKDDK...",
        "....KKK..KKK....",
        "................",
        "................",
    ],
    "crystalium_backpack": [
        "................",
        ".....KKKKKK.....",
        "....KB....BK....",
        "...KKKKKKKKKK...",
        "..KbbbbbbbbbBK..",
        "..KbbbbbbbbbBK..",
        "..KBBBBBBBBBBK..",
        "..KbbbKLMKbbBK..",
        "..KbbbKMDKbbBK..",
        "..KbbbbKKbbbBK..",
        "..KbbbbbbbbbBK..",
        "..KbbbbbbbbbBK..",
        "..KBBBBBBBBBBK..",
        "...KKKKKKKKKK...",
        "................",
        "................",
    ],
}

HANDHELD = {"crystalium_sword", "crystalium_pickaxe", "crystalium_axe", "crystalium_shovel",
            "crystalium_hoe", "crystalium_hammer"}


# ---------------------------------------------------------------------------
# Armure (64x32, layout "box UV" vanilla)
# ---------------------------------------------------------------------------
def box(img, u, v, w, h, d, rnd, visor=False):
    """Remplit la zone UV d'un cube (w,h,d) avec un motif cristallin ombré."""
    # dessus / dessous
    rects = [
        (u + d, v, w, d), (u + d + w, v, w, d),
        (u, v + d, d, h), (u + d, v + d, w, h), (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h),
    ]
    for idx, (x0, y0, rw, rh) in enumerate(rects):
        for y in range(y0, y0 + rh):
            for x in range(x0, x0 + rw):
                edge = x in (x0, x0 + rw - 1) or y in (y0, y0 + rh - 1)
                c = rnd.choice([P["M"], P["M"], P["L"], P["D"]])
                if edge:
                    c = P["D"]
                if (x + y) % 7 == 0 and not edge:
                    c = P["W"]
                img.putpixel((x, y), c)
        if visor and idx == 3:  # face avant du casque : visière
            for x in range(x0 + 1, x0 + rw - 1):
                for y in range(y0 + 3, y0 + 5):
                    img.putpixel((x, y), (0, 0, 0, 0))
            for x in range(x0 + 1, x0 + rw - 1):
                img.putpixel((x, y0 + 5), P["P"])


def armor_layers():
    rnd = random.Random(42)
    l1 = Image.new("RGBA", (64, 32))
    box(l1, 0, 0, 8, 8, 8, rnd, visor=True)   # tête
    box(l1, 16, 16, 8, 12, 4, rnd)            # torse
    box(l1, 40, 16, 4, 12, 4, rnd)            # bras
    box(l1, 0, 16, 4, 12, 4, rnd)             # jambes (bottes)
    l2 = Image.new("RGBA", (64, 32))
    box(l2, 16, 16, 8, 12, 4, rnd)            # ceinture
    box(l2, 0, 16, 4, 12, 4, rnd)             # jambes
    write_png(l1, "models", "armor", "crystalium_layer_1.png")
    write_png(l2, "models", "armor", "crystalium_layer_2.png")


# ---------------------------------------------------------------------------
# GUI (256x256) dessinés à la main, style vanilla
# ---------------------------------------------------------------------------
BG = hexc("c6c6c6")
WHITE = hexc("ffffff")
DARK = hexc("555555")
SLOTBG = hexc("8b8b8b")
BLACK = hexc("000000")
ACCENT = hexc("27b9c4")


def panel(img, x0, y0, w, h):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            img.putpixel((x, y), BG)
    # bordure noire arrondie
    for x in range(x0 + 2, x0 + w - 2):
        img.putpixel((x, y0), BLACK)
        img.putpixel((x, y0 + h - 1), BLACK)
    for y in range(y0 + 2, y0 + h - 2):
        img.putpixel((x0, y), BLACK)
        img.putpixel((x0 + w - 1, y), BLACK)
    for (x, y) in [(x0 + 1, y0 + 1), (x0 + w - 2, y0 + h - 2), (x0 + w - 2, y0 + 1), (x0 + 1, y0 + h - 2)]:
        img.putpixel((x, y), BLACK)
    # biseau
    for x in range(x0 + 2, x0 + w - 3):
        img.putpixel((x, y0 + 1), WHITE)
        img.putpixel((x, y0 + 2), WHITE)
        img.putpixel((x + 1, y0 + h - 2), DARK)
        img.putpixel((x + 1, y0 + h - 3), DARK)
    for y in range(y0 + 2, y0 + h - 3):
        img.putpixel((x0 + 1, y), WHITE)
        img.putpixel((x0 + 2, y), WHITE)
        img.putpixel((x0 + w - 2, y + 1), DARK)
        img.putpixel((x0 + w - 3, y + 1), DARK)
    for (x, y) in [(x0 + 1, y0), (x0, y0 + 1), (x0 + w - 2, y0), (x0 + w - 1, y0 + 1),
                   (x0, y0 + h - 2), (x0 + 1, y0 + h - 1), (x0 + w - 1, y0 + h - 2), (x0 + w - 2, y0 + h - 1)]:
        img.putpixel((x, y), (0, 0, 0, 0))
    for (x, y) in [(x0, y0), (x0 + w - 1, y0), (x0, y0 + h - 1), (x0 + w - 1, y0 + h - 1)]:
        img.putpixel((x, y), (0, 0, 0, 0))
    # liseré cristal en haut
    for x in range(x0 + 4, x0 + w - 4):
        img.putpixel((x, y0 + 3), ACCENT)


def slot(img, x, y, size=18):
    """Emplacement : (x,y) = coin haut-gauche du cadre (slot item à x+1,y+1)."""
    for yy in range(y, y + size):
        for xx in range(x, x + size):
            img.putpixel((xx, yy), SLOTBG)
    for i in range(size - 1):
        img.putpixel((x + i, y), hexc("373737"))
        img.putpixel((x, y + i), hexc("373737"))
        img.putpixel((x + size - 1 - i, y + size - 1), WHITE)
        img.putpixel((x + size - 1, y + size - 1 - i), WHITE)


def player_inv(img, top):
    for row in range(3):
        for col in range(9):
            slot(img, 7 + col * 18, top + row * 18)
    for col in range(9):
        slot(img, 7 + col * 18, top + 58)


def gui_crusher():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    panel(img, 0, 0, 176, 166)
    slot(img, 55, 16)
    slot(img, 55, 52)
    slot(img, 111, 30, 26)
    player_inv(img, 83)
    # emplacement de flamme (vide) et flèche (vide)
    for (x, y) in [(57, 37), (58, 36), (62, 37), (63, 37), (60, 39)]:
        img.putpixel((x, y), DARK)
    arrow(img, 79, 34, hexc("8b8b8b"))
    # sprites : flamme cristal (176,0) 14x14, flèche pleine (176,14) 24x17
    flame(img, 176, 0)
    arrow(img, 176, 14, ACCENT)
    return img


def arrow(img, x0, y0, color):
    for y in range(16):
        for x in range(24):
            inside = False
            if 5 <= y <= 10 and x <= 15:
                inside = True
            if x >= 15:
                half = 8 - (x - 15)
                if abs(y - 7.5) <= half:
                    inside = True
            if inside:
                img.putpixel((x0 + x, y0 + y), color)


def flame(img, x0, y0):
    rows = [
        "......L.......",
        "......LM......",
        ".....LMM......",
        ".....LMMD.....",
        "....LWMMD.....",
        "...LWLMMMD....",
        "...LWLMMMD..L.",
        "..LWLLMMMMD.M.",
        "..LWLLMMPMDMD.",
        ".LWWLLMMPMMDD.",
        ".LWLLMMPPMMDD.",
        ".LLLMMMPMMMDD.",
        "..MMMMMMMMMD..",
        "...DDDDDDDD...",
    ]
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x0 + x, y0 + y), P[ch])


def gui_backpack():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    panel(img, 0, 0, 176, 168)
    for row in range(3):
        for col in range(9):
            slot(img, 7 + col * 18, 17 + row * 18)
    player_inv(img, 84)
    return img


# ---------------------------------------------------------------------------
# JSON : blockstates, modèles, loot tables, recettes, tags, worldgen, langues
# ---------------------------------------------------------------------------
def r(name):
    return f"{MOD}:{name}"


SIMPLE_BLOCKS = ["crystalium_ore", "deepslate_crystalium_ore", "crystalium_block", "raw_crystalium_block"]


def gen_models():
    for b in SIMPLE_BLOCKS:
        write_json(ASSETS, f"blockstates/{b}.json", {"variants": {"": {"model": r(f"block/{b}")}}})
        write_json(ASSETS, f"models/block/{b}.json",
                   {"parent": "minecraft:block/cube_all", "textures": {"all": r(f"block/{b}")}})
        write_json(ASSETS, f"models/item/{b}.json", {"parent": r(f"block/{b}")})

    # obsidienne renforcée : 4 états de fissures
    write_json(ASSETS, "blockstates/reinforced_obsidian.json", {"variants": {
        f"cracks={i}": {"model": r(f"block/reinforced_obsidian_{i}")} for i in range(4)}})
    for i in range(4):
        write_json(ASSETS, f"models/block/reinforced_obsidian_{i}.json",
                   {"parent": "minecraft:block/cube_all", "textures": {"all": r(f"block/reinforced_obsidian_{i}")}})
    write_json(ASSETS, "models/item/reinforced_obsidian.json", {"parent": r("block/reinforced_obsidian_0")})

    # TNT
    write_json(ASSETS, "blockstates/crystalium_tnt.json", {"variants": {"": {"model": r("block/crystalium_tnt")}}})
    write_json(ASSETS, "models/block/crystalium_tnt.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": r("block/crystalium_tnt_top"), "bottom": r("block/crystalium_tnt_bottom"),
        "side": r("block/crystalium_tnt_side")}})
    write_json(ASSETS, "models/item/crystalium_tnt.json", {"parent": r("block/crystalium_tnt")})

    # Broyeur
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in rot.items():
        for lit in ("false", "true"):
            m = {"model": r("block/crusher_on" if lit == "true" else "block/crusher")}
            if y:
                m["y"] = y
            variants[f"facing={facing},lit={lit}"] = m
    write_json(ASSETS, "blockstates/crusher.json", {"variants": variants})
    for name, front in (("crusher", "crusher_front"), ("crusher_on", "crusher_front_on")):
        write_json(ASSETS, f"models/block/{name}.json", {"parent": "minecraft:block/orientable", "textures": {
            "top": r("block/crusher_top"), "front": r(f"block/{front}"), "side": r("block/crusher_side")}})
    write_json(ASSETS, "models/item/crusher.json", {"parent": r("block/crusher")})

    for item in ITEMS:
        parent = "minecraft:item/handheld" if item in HANDHELD else "minecraft:item/generated"
        write_json(ASSETS, f"models/item/{item}.json", {"parent": parent, "textures": {"layer0": r(f"item/{item}")}})


def self_drop(block):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                                  "entries": [{"type": "minecraft:item", "name": r(block)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}


def ore_drop(block):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{
        "type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": r(block), "conditions": [{
                "condition": "minecraft:match_tool",
                "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
            {"type": "minecraft:item", "name": r("raw_crystalium"), "functions": [
                {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune",
                 "formula": "minecraft:ore_drops"},
                {"function": "minecraft:explosion_decay"}]}]}]}]}


def gen_loot():
    base = f"{MOD}/loot_tables/blocks"
    for b in ("crystalium_ore", "deepslate_crystalium_ore"):
        write_json(DATA, f"{base}/{b}.json", ore_drop(b))
    for b in ("crystalium_block", "raw_crystalium_block", "crystalium_tnt", "crusher"):
        write_json(DATA, f"{base}/{b}.json", self_drop(b))
    write_json(DATA, f"{base}/reinforced_obsidian.json", {"type": "minecraft:block", "pools": [{
        "rolls": 1, "bonus_rolls": 0,
        "conditions": [{"condition": "minecraft:survives_explosion"}],
        "entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": r("reinforced_obsidian"), "conditions": [{
                "condition": "minecraft:block_state_property", "block": r("reinforced_obsidian"),
                "properties": {"cracks": "0"}}]},
            {"type": "minecraft:item", "name": "minecraft:obsidian"}]}]}]})


def item_ref(name):
    return {"item": name if ":" in name else r(name)}


def shaped(name, pattern, key, result, count=1):
    write_json(DATA, f"{MOD}/recipes/{name}.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
        "key": {k: item_ref(v) for k, v in key.items()},
        "result": {"item": r(result) if ":" not in result else result, "count": count}})


def shapeless(name, ingredients, result, count=1):
    write_json(DATA, f"{MOD}/recipes/{name}.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [item_ref(i) for i in ingredients],
        "result": {"item": r(result) if ":" not in result else result, "count": count}})


def cooking(name, ingredient, result, xp, kind):
    write_json(DATA, f"{MOD}/recipes/{name}_{kind}.json", {
        "type": f"minecraft:{kind}", "category": "misc", "ingredient": item_ref(ingredient), "result": r(result),
        "experience": xp, "cookingtime": 200 if kind == "smelting" else 100})


def gen_recipes():
    # Compression / décompression (aucune boucle "gagnante" possible : 9 <-> 1 strict)
    shaped("crystalium_block", ["III", "III", "III"], {"I": "crystalium_ingot"}, "crystalium_block")
    shapeless("crystalium_ingot_from_block", ["crystalium_block"], "crystalium_ingot", 9)
    shaped("crystalium_ingot_from_nuggets", ["NNN", "NNN", "NNN"], {"N": "crystalium_nugget"}, "crystalium_ingot")
    shapeless("crystalium_nugget", ["crystalium_ingot"], "crystalium_nugget", 9)
    shaped("raw_crystalium_block", ["RRR", "RRR", "RRR"], {"R": "raw_crystalium"}, "raw_crystalium_block")
    shapeless("raw_crystalium_from_block", ["raw_crystalium_block"], "raw_crystalium", 9)

    for kind in ("smelting", "blasting"):
        cooking("crystalium_ingot_from_raw", "raw_crystalium", "crystalium_ingot", 1.0, kind)
        cooking("crystalium_ingot_from_dust", "crystalium_dust", "crystalium_ingot", 0.5, kind)
        cooking("crystalium_ingot_from_ore", "crystalium_ore", "crystalium_ingot", 1.0, kind)
        cooking("crystalium_ingot_from_deepslate_ore", "deepslate_crystalium_ore", "crystalium_ingot", 1.0, kind)

    # Outils
    S = "minecraft:stick"
    shaped("crystalium_sword", [" I ", " I ", " S "], {"I": "crystalium_ingot", "S": S}, "crystalium_sword")
    shaped("crystalium_pickaxe", ["III", " S ", " S "], {"I": "crystalium_ingot", "S": S}, "crystalium_pickaxe")
    shaped("crystalium_axe", ["II ", "IS ", " S "], {"I": "crystalium_ingot", "S": S}, "crystalium_axe")
    shaped("crystalium_shovel", [" I ", " S ", " S "], {"I": "crystalium_ingot", "S": S}, "crystalium_shovel")
    shaped("crystalium_hoe", ["II ", " S ", " S "], {"I": "crystalium_ingot", "S": S}, "crystalium_hoe")
    shaped("crystalium_hammer", ["BBB", "BSB", " S "], {"B": "crystalium_block", "S": S}, "crystalium_hammer")

    # Armure
    shaped("crystalium_helmet", ["III", "I I"], {"I": "crystalium_ingot"}, "crystalium_helmet")
    shaped("crystalium_chestplate", ["I I", "III", "III"], {"I": "crystalium_ingot"}, "crystalium_chestplate")
    shaped("crystalium_leggings", ["III", "I I", "I I"], {"I": "crystalium_ingot"}, "crystalium_leggings")
    shaped("crystalium_boots", ["I I", "I I"], {"I": "crystalium_ingot"}, "crystalium_boots")

    # Faction / raid
    shaped("reinforced_obsidian", ["OIO", "IOI", "OIO"], {"O": "minecraft:obsidian", "I": "crystalium_ingot"},
           "reinforced_obsidian", 4)
    shaped("crystalium_tnt", ["GIG", "ITI", "GIG"],
           {"G": "minecraft:gunpowder", "I": "crystalium_ingot", "T": "minecraft:tnt"}, "crystalium_tnt")
    shaped("crusher", ["ICI", "CFC", "IPI"],
           {"I": "minecraft:iron_ingot", "C": "crystalium_ingot", "F": "minecraft:blast_furnace",
            "P": "minecraft:piston"}, "crusher")
    shaped("crystalium_apple", ["III", "IAI", "III"],
           {"I": "crystalium_ingot", "A": "minecraft:golden_apple"}, "crystalium_apple")
    shaped("crystalium_backpack", ["LIL", "ICI", "LIL"],
           {"L": "minecraft:leather", "I": "crystalium_ingot", "C": "minecraft:chest"}, "crystalium_backpack")

    # Broyeur : 1 -> 2 poudres. Rien ne retransforme un lingot en poudre (pas de boucle infinie).
    for src in ("raw_crystalium", "crystalium_ore", "deepslate_crystalium_ore"):
        write_json(DATA, f"{MOD}/recipes/crushing/{src}.json", {
            "type": r("crushing"), "ingredient": item_ref(src),
            "result": {"item": r("crystalium_dust"), "count": 2}, "time": 160})


def tag(base_ns, kind, name, values):
    write_json(DATA, f"{base_ns}/tags/{kind}/{name}.json", {"replace": False, "values": values})


def gen_tags():
    pick = ["crystalium_ore", "deepslate_crystalium_ore", "crystalium_block", "raw_crystalium_block",
            "reinforced_obsidian", "crusher"]
    tag("minecraft", "blocks", "mineable/pickaxe", [r(b) for b in pick])
    tag("minecraft", "blocks", "needs_diamond_tool",
        [r(b) for b in ("crystalium_ore", "deepslate_crystalium_ore", "crystalium_block", "raw_crystalium_block",
                        "reinforced_obsidian")])
    tag("minecraft", "blocks", "needs_iron_tool", [r("crusher")])
    tag("minecraft", "blocks", "wither_immune", [r("reinforced_obsidian")])
    tag("minecraft", "blocks", "dragon_immune", [r("reinforced_obsidian")])
    tag("minecraft", "blocks", "beacon_base_blocks", [r("crystalium_block")])
    tag("minecraft", "items", "beacon_payment_items", [r("crystalium_ingot")])
    tag(MOD, "blocks", "needs_crystalium_tool", [])
    tag(MOD, "blocks", "hammer_blacklist",
        [r("reinforced_obsidian"), "minecraft:obsidian", "minecraft:crying_obsidian", "minecraft:respawn_anchor",
         "minecraft:ancient_debris", "minecraft:spawner", "minecraft:budding_amethyst"])
    tag(MOD, "items", "backpack_blacklist", [])
    tag("forge", "blocks", "ores", [r("crystalium_ore"), r("deepslate_crystalium_ore")])
    tag("forge", "blocks", "ores/crystalium", [r("crystalium_ore"), r("deepslate_crystalium_ore")])
    tag("forge", "blocks", "storage_blocks/crystalium", [r("crystalium_block")])
    tag("forge", "items", "ores/crystalium", [r("crystalium_ore"), r("deepslate_crystalium_ore")])
    tag("forge", "items", "ingots/crystalium", [r("crystalium_ingot")])
    tag("forge", "items", "nuggets/crystalium", [r("crystalium_nugget")])
    tag("forge", "items", "raw_materials/crystalium", [r("raw_crystalium")])
    tag("forge", "items", "dusts/crystalium", [r("crystalium_dust")])
    tag("forge", "items", "storage_blocks/crystalium", [r("crystalium_block")])


def gen_worldgen():
    write_json(DATA, f"{MOD}/worldgen/configured_feature/crystalium_ore.json", {
        "type": "minecraft:ore", "config": {
            "size": 4, "discard_chance_on_air_exposure": 0.6,
            "targets": [
                {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
                 "state": {"Name": r("crystalium_ore")}},
                {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
                 "state": {"Name": r("deepslate_crystalium_ore")}}]}})
    write_json(DATA, f"{MOD}/worldgen/placed_feature/crystalium_ore.json", {
        "feature": r("crystalium_ore"), "placement": [
            {"type": "minecraft:count", "count": 4},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {
                "type": "minecraft:trapezoid", "min_inclusive": {"above_bottom": -48},
                "max_inclusive": {"absolute": 16}}},
            {"type": "minecraft:biome"}]})
    write_json(DATA, f"{MOD}/forge/biome_modifier/add_crystalium_ore.json", {
        "type": "forge:add_features", "biomes": "#minecraft:is_overworld",
        "features": r("crystalium_ore"), "step": "underground_ores"})


LANG = {
    "block.crystalium.crystalium_ore": ("Crystalium Ore", "Minerai de Crystalium"),
    "block.crystalium.deepslate_crystalium_ore": ("Deepslate Crystalium Ore", "Minerai de Crystalium des abîmes"),
    "block.crystalium.crystalium_block": ("Block of Crystalium", "Bloc de Crystalium"),
    "block.crystalium.raw_crystalium_block": ("Block of Raw Crystalium", "Bloc de Crystalium brut"),
    "block.crystalium.reinforced_obsidian": ("Reinforced Obsidian", "Obsidienne renforcée"),
    "block.crystalium.crystalium_tnt": ("Crystalium TNT", "TNT en Crystalium"),
    "block.crystalium.crusher": ("Crystalium Crusher", "Broyeur à Crystalium"),
    "item.crystalium.raw_crystalium": ("Raw Crystalium", "Crystalium brut"),
    "item.crystalium.crystalium_dust": ("Crystalium Dust", "Poudre de Crystalium"),
    "item.crystalium.crystalium_ingot": ("Crystalium Ingot", "Lingot de Crystalium"),
    "item.crystalium.crystalium_nugget": ("Crystalium Nugget", "Pépite de Crystalium"),
    "item.crystalium.crystalium_sword": ("Crystalium Sword", "Épée en Crystalium"),
    "item.crystalium.crystalium_pickaxe": ("Crystalium Pickaxe", "Pioche en Crystalium"),
    "item.crystalium.crystalium_axe": ("Crystalium Axe", "Hache en Crystalium"),
    "item.crystalium.crystalium_shovel": ("Crystalium Shovel", "Pelle en Crystalium"),
    "item.crystalium.crystalium_hoe": ("Crystalium Hoe", "Houe en Crystalium"),
    "item.crystalium.crystalium_hammer": ("Crystalium Hammer", "Marteau en Crystalium"),
    "item.crystalium.crystalium_helmet": ("Crystalium Helmet", "Casque en Crystalium"),
    "item.crystalium.crystalium_chestplate": ("Crystalium Chestplate", "Plastron en Crystalium"),
    "item.crystalium.crystalium_leggings": ("Crystalium Leggings", "Jambières en Crystalium"),
    "item.crystalium.crystalium_boots": ("Crystalium Boots", "Bottes en Crystalium"),
    "item.crystalium.crystalium_apple": ("Crystalium Apple", "Pomme en Crystalium"),
    "item.crystalium.crystalium_backpack": ("Crystalium Backpack", "Sacoche en Crystalium"),
    "entity.crystalium.crystalium_tnt": ("Primed Crystalium TNT", "TNT en Crystalium amorcée"),
    "itemGroup.crystalium": ("Crystalium Faction", "Crystalium Faction"),
    "container.crystalium.crusher": ("Crystalium Crusher", "Broyeur à Crystalium"),
    "tooltip.crystalium.hammer": ("Mines a 3x3 area", "Mine une zone de 3x3"),
    "tooltip.crystalium.hammer.sneak": ("Sneak to mine a single block", "Accroupi : mine un seul bloc"),
    "tooltip.crystalium.armor_set": ("Full set: Haste I + Speed I", "Set complet : Célérité I + Vitesse I"),
    "tooltip.crystalium.apple": ("Regeneration II, Absorption III, Resistance, Fire Resistance",
                                 "Régénération II, Absorption III, Résistance, Résistance au feu"),
    "tooltip.crystalium.backpack": ("%s/%s stacks", "%s/%s piles"),
    "message.crystalium.backpack_disabled": ("Backpacks are temporarily disabled on this server.",
                                             "Les sacoches sont temporairement désactivées sur ce serveur."),
}


def gen_lang():
    write_json(ASSETS, "lang/en_us.json", {k: v[0] for k, v in LANG.items()})
    write_json(ASSETS, "lang/fr_fr.json", {k: v[1] for k, v in LANG.items()})


def gen_textures():
    write_png(ore(STONE, 1), "block", "crystalium_ore.png")
    write_png(ore(DEEPSLATE, 2), "block", "deepslate_crystalium_ore.png")
    write_png(crystalium_block(), "block", "crystalium_block.png")
    write_png(raw_block(), "block", "raw_crystalium_block.png")
    for i in range(4):
        write_png(reinforced_obsidian(i), "block", f"reinforced_obsidian_{i}.png")
    write_png(tnt_side(), "block", "crystalium_tnt_side.png")
    write_png(tnt_top(), "block", "crystalium_tnt_top.png")
    write_png(tnt_top(bottom=True), "block", "crystalium_tnt_bottom.png")
    write_png(crusher_front(False), "block", "crusher_front.png")
    write_png(crusher_front(True), "block", "crusher_front_on.png")
    write_png(crusher_side(), "block", "crusher_side.png")
    write_png(crusher_top(), "block", "crusher_top.png")
    for name, rows in ITEMS.items():
        write_png(from_ascii(rows), "item", f"{name}.png")
    armor_layers()
    write_png(gui_crusher(), "gui", "crusher.png")
    write_png(gui_backpack(), "gui", "backpack.png")


# ===========================================================================
# v1.1 : nouveaux minerais (Azurite, Ignium, Nébulite) et machines
# ===========================================================================
def pal(K, D, M, L, W, extra=None):
    p = dict(P)
    p.update({"K": hexc(K), "D": hexc(D), "M": hexc(M), "L": hexc(L), "W": hexc(W)})
    if extra:
        p.update(extra)
    return p


AZ = pal("0a1a3a", "1b3f99", "2f6fe0", "7fb0ff", "e0ecff", {"Y": hexc("e8c547"), "G": hexc("4a4f57")})
IG = pal("3a0e05", "a8320c", "f06a1a", "ffb347", "fff1b8")
NE = pal("2a0a33", "6b1f8a", "b44ce0", "e59bff", "fbe8ff")
STEEL = pal("1c1d20", "3d4048", "6a6f7a", "a3a9b5", "e6e9ef", {"P": hexc("f06a1a"), "p": hexc("a8320c")})
INF = pal("0b2a33", "13707d", "27b9c4", "7ff0ea", "ffffff", {"P": hexc("b44ce0"), "p": hexc("e8c547")})

NETHERRACK = [hexc("6f2a2a"), hexc("5e2222"), hexc("7a3030"), hexc("4f1c1c")]
END_STONE = [hexc("dbdca0"), hexc("cfd096"), hexc("e6e7b0"), hexc("c4c58a")]

GEM = [
    "................",
    "................",
    "....KKKKKKKK....",
    "...KWWLLLMMDK...",
    "..KWLLLMMMMDDK..",
    "..KKKKKKKKKKKK..",
    "..KLLMMMMMMDDK..",
    "...KLMMMMMDDK...",
    "....KLMMMDDK....",
    ".....KMMDDK.....",
    "......KMDK......",
    ".......KK.......",
    "................",
    "................",
    "................",
    "................",
]
SHARD = [
    "................",
    "........K.......",
    ".......KWK......",
    "......KWLMK.....",
    "......KLMDK.....",
    ".....KWLMMDK....",
    ".....KLMMMDK....",
    "..K..KLMMDDK....",
    ".KWK.KLMMDDK....",
    ".KLMKKLMMDK.....",
    ".KLMDKLMDDK.....",
    "..KMDKKMDK......",
    "..KKKKKKKK......",
    "................",
    "................",
    "................",
]
FLAME_CRYSTAL = [
    "................",
    ".......K........",
    "......KWK.......",
    "......KLK..K....",
    ".....KWLMK.KK...",
    "....KWLLMK.KMK..",
    "....KLLMMDKKMK..",
    "...KWLMMMDKMDK..",
    "...KLLMMMMDMDK..",
    "...KLMMMMMMDDK..",
    "...KLMMMMMDDK...",
    "....KMMMMDDDK...",
    ".....KDDDDDK....",
    "......KKKKK.....",
    "................",
    "................",
]
CIRCUIT = [
    "................",
    "................",
    "..KKKKKKKKKKKK..",
    "..KDDDDDDDDDDK..",
    "..KDYYYDDYYYDK..",
    "..KDDDYDDYDDDK..",
    "..KDGGGGGGDDDK..",
    "..KDGWLMGGYYDK..",
    "..KDGGGGGGDDDK..",
    "..KDDDYDDDDYDK..",
    "..KDYYYDDYYYDK..",
    "..KDDDDDDDDDDK..",
    "..KKKKKKKKKKKK..",
    "................",
    "................",
    "................",
]
INGOT_ACCENT = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "........KKKKK...",
    "......KKWLLLMK..",
    "....KKWLPLMMDK..",
    "..KKLLLLMMMDDK..",
    "..KLMMMPMMDDK...",
    "..KMDDDDDDDK....",
    "..KKDDpDDKK.....",
    "...KKKKKK.......",
    "................",
    "................",
    "................",
]
INFUSED_SWORD = [
    "............KKK.",
    "...........KWLK.",
    "..........KWLPK.",
    ".........KWLPK..",
    "........KWLPK...",
    ".......KWLPK....",
    "......KWLPK.....",
    "..KK.KWLPK......",
    "..KpKWLPK.......",
    "...KpLPK........",
    "....KppK........",
    "...KhKKpK.......",
    "..KhHK..KK......",
    ".KhHK...........",
    ".KHK............",
    "..K.............",
]

V2_ITEMS = {
    "azurite": (GEM, AZ),
    "ignium_crystal": (FLAME_CRYSTAL, IG),
    "nebulite_shard": (SHARD, NE),
    "azurite_circuit": (CIRCUIT, AZ),
    "ignisteel_ingot": (INGOT_ACCENT, STEEL),
    "infused_crystalium_ingot": (INGOT_ACCENT, INF),
    "infused_crystalium_sword": (INFUSED_SWORD, INF),
}
V2_HANDHELD = {"infused_crystalium_sword"}


def gem_ore(base, seed, p):
    rnd = random.Random(seed)
    img = noise_tex(base, seed)
    for (x, y) in CRYSTAL_CLUSTERS:
        pts = [(1, 0, "L"), (0, 1, "M"), (1, 1, "W"), (2, 1, "M"), (1, 2, "D"), (0, 2, "D"), (2, 2, "M")]
        for dx, dy, ch in pts:
            px, py = x + dx + rnd.randint(0, 0), y + dy
            if 0 <= px < 16 and 0 <= py < 16:
                img.putpixel((px, py), p[ch])
    return img


def storage_block(p, seed):
    img = Image.new("RGBA", (16, 16))
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            c = rnd.choice([p["M"], p["M"], p["D"], p["L"]])
            if x % 8 == 0 or y % 8 == 0:
                c = p["L"]
            if x % 8 == 7 or y % 8 == 7:
                c = p["D"]
            img.putpixel((x, y), c)
    for (x, y) in ((2, 2), (10, 10), (10, 2), (2, 10)):
        img.putpixel((x, y), p["W"])
    return img


def alloy_front(lit):
    img = machine_base(21)
    for y in range(3, 7):
        for x in range(2, 14):
            img.putpixel((x, y), hexc("7a3b2e") if (x // 3 + y) % 2 else hexc("8f4a3a"))
    for x in range(4, 12):
        for y in range(8, 14):
            img.putpixel((x, y), hexc("1d1f22"))
    if lit:
        for (x, y) in [(5, 12), (6, 11), (7, 12), (8, 10), (9, 11), (10, 12), (6, 12), (9, 12), (8, 11), (7, 11)]:
            img.putpixel((x, y), IG["M"] if y < 12 else IG["L"])
        img.putpixel((8, 9), IG["W"])
    return img


def sifter_front(lit):
    img = machine_base(31)
    for x in range(3, 13):
        for y in range(3, 13):
            img.putpixel((x, y), hexc("caa472") if (x + y) % 2 else hexc("8a6a40"))
    for x in range(3, 13):
        img.putpixel((x, 3), P["G"])
        img.putpixel((x, 12), P["G"])
    if lit:
        for (x, y) in [(5, 13), (8, 14), (11, 13), (6, 14)]:
            img.putpixel((x, y), hexc("e0c890"))
    return img


def collector_top():
    img = machine_base(41)
    for r_ in range(6, 0, -1):
        c = NE["D"] if r_ % 2 else NE["M"]
        for x in range(8 - r_, 8 + r_):
            for y in range(8 - r_, 8 + r_):
                img.putpixel((x, y), c)
    img.putpixel((7, 7), hexc("000000"))
    img.putpixel((8, 8), hexc("000000"))
    img.putpixel((7, 8), hexc("000000"))
    img.putpixel((8, 7), hexc("000000"))
    return img


def collector_side():
    img = machine_base(42)
    for x in range(3, 13):
        img.putpixel((x, 7), NE["M"])
        img.putpixel((x, 8), NE["D"])
    img.putpixel((7, 4), NE["L"])
    img.putpixel((8, 11), NE["L"])
    return img


def gui_alloy():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    panel(img, 0, 0, 176, 166)
    slot(img, 37, 16)
    slot(img, 55, 16)
    slot(img, 46, 52)
    slot(img, 111, 30, 26)
    player_inv(img, 83)
    arrow(img, 79, 34, hexc("8b8b8b"))
    flame(img, 176, 0)
    arrow(img, 176, 14, IG["M"])
    return img


def gui_sifter():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    panel(img, 0, 0, 176, 166)
    slot(img, 55, 16)
    slot(img, 55, 52)
    for (x, y) in ((115, 25), (133, 25), (115, 43), (133, 43)):
        slot(img, x, y)
    player_inv(img, 83)
    arrow(img, 82, 34, hexc("8b8b8b"))
    flame(img, 176, 0)
    arrow(img, 176, 14, hexc("caa472"))
    return img


def gui_collector():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    panel(img, 0, 0, 176, 166)
    for row in range(3):
        for col in range(3):
            slot(img, 61 + col * 18, 16 + row * 18)
    player_inv(img, 83)
    return img


def machine_models(name, front, front_on, side, top):
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in rot.items():
        for lit in ("false", "true"):
            m = {"model": r(f"block/{name}_on" if lit == "true" else f"block/{name}")}
            if y:
                m["y"] = y
            variants[f"facing={facing},lit={lit}"] = m
    write_json(ASSETS, f"blockstates/{name}.json", {"variants": variants})
    for model, f in ((name, front), (f"{name}_on", front_on)):
        write_json(ASSETS, f"models/block/{model}.json", {"parent": "minecraft:block/orientable", "textures": {
            "top": r(f"block/{top}"), "front": r(f"block/{f}"), "side": r(f"block/{side}")}})
    write_json(ASSETS, f"models/item/{name}.json", {"parent": r(f"block/{name}")})


V2_CUBES = ["azurite_ore", "deepslate_azurite_ore", "ignium_ore", "nebulite_ore",
            "azurite_block", "ignium_block", "nebulite_block"]


def gen_v2_textures_models():
    write_png(gem_ore(STONE, 51, AZ), "block", "azurite_ore.png")
    write_png(gem_ore(DEEPSLATE, 52, AZ), "block", "deepslate_azurite_ore.png")
    write_png(gem_ore(NETHERRACK, 53, IG), "block", "ignium_ore.png")
    write_png(gem_ore(END_STONE, 54, NE), "block", "nebulite_ore.png")
    write_png(storage_block(AZ, 61), "block", "azurite_block.png")
    write_png(storage_block(IG, 62), "block", "ignium_block.png")
    write_png(storage_block(NE, 63), "block", "nebulite_block.png")
    write_png(alloy_front(False), "block", "alloy_furnace_front.png")
    write_png(alloy_front(True), "block", "alloy_furnace_front_on.png")
    write_png(machine_base(22), "block", "alloy_furnace_side.png")
    write_png(crusher_top(), "block", "alloy_furnace_top.png")
    write_png(sifter_front(False), "block", "sifter_front.png")
    write_png(sifter_front(True), "block", "sifter_front_on.png")
    write_png(machine_base(32), "block", "sifter_side.png")
    write_png(sifter_front(False), "block", "sifter_top.png")
    write_png(collector_top(), "block", "collector_top.png")
    write_png(collector_side(), "block", "collector_side.png")
    write_png(machine_base(43), "block", "collector_bottom.png")
    for name, (rows, p) in V2_ITEMS.items():
        write_png(from_ascii(rows, p), "item", f"{name}.png")
    write_png(gui_alloy(), "gui", "alloy_furnace.png")
    write_png(gui_sifter(), "gui", "sifter.png")
    write_png(gui_collector(), "gui", "collector.png")

    for b in V2_CUBES:
        write_json(ASSETS, f"blockstates/{b}.json", {"variants": {"": {"model": r(f"block/{b}")}}})
        write_json(ASSETS, f"models/block/{b}.json",
                   {"parent": "minecraft:block/cube_all", "textures": {"all": r(f"block/{b}")}})
        write_json(ASSETS, f"models/item/{b}.json", {"parent": r(f"block/{b}")})
    machine_models("alloy_furnace", "alloy_furnace_front", "alloy_furnace_front_on", "alloy_furnace_side", "alloy_furnace_top")
    machine_models("sifter", "sifter_front", "sifter_front_on", "sifter_side", "sifter_top")
    write_json(ASSETS, "blockstates/collector.json", {"variants": {"": {"model": r("block/collector")}}})
    write_json(ASSETS, "models/block/collector.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": r("block/collector_top"), "bottom": r("block/collector_bottom"), "side": r("block/collector_side")}})
    write_json(ASSETS, "models/item/collector.json", {"parent": r("block/collector")})
    for item in V2_ITEMS:
        parent = "minecraft:item/handheld" if item in V2_HANDHELD else "minecraft:item/generated"
        write_json(ASSETS, f"models/item/{item}.json", {"parent": parent, "textures": {"layer0": r(f"item/{item}")}})


def gem_ore_drop(block, item, min_c=1, max_c=1):
    fns = []
    if max_c > 1:
        fns.append({"function": "minecraft:set_count",
                    "count": {"type": "minecraft:uniform", "min": min_c, "max": max_c}})
    fns += [{"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
            {"function": "minecraft:explosion_decay"}]
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{
        "type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": r(block), "conditions": [{
                "condition": "minecraft:match_tool",
                "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
            {"type": "minecraft:item", "name": r(item), "functions": fns}]}]}]}


def tag_add(ns, kind, name, values):
    path = os.path.join(DATA, ns, "tags", kind, f"{name}.json")
    current = []
    if os.path.exists(path):
        with open(path, encoding="utf-8") as f:
            current = json.load(f)["values"]
    for v in values:
        if v not in current:
            current.append(v)
    write_json(DATA, f"{ns}/tags/{kind}/{name}.json", {"replace": False, "values": current})


def alloy(name, a, ca, b, cb, result, count=1, time=200):
    def ing(x):
        return {"tag": x[1:]} if x.startswith("#") else item_ref(x)
    write_json(DATA, f"{MOD}/recipes/alloying/{name}.json", {
        "type": r("alloying"),
        "input_a": {"ingredient": ing(a), "count": ca},
        "input_b": {"ingredient": ing(b), "count": cb},
        "result": {"item": r(result) if ":" not in result else result, "count": count}, "time": time})


def sifting(name, ingredient, results, time=100):
    write_json(DATA, f"{MOD}/recipes/sifting/{name}.json", {
        "type": r("sifting"), "ingredient": item_ref(ingredient), "time": time,
        "results": [{"item": i if ":" in i else r(i), "count": c, "chance": ch} for (i, c, ch) in results]})


def crushing(name, ingredient, result, count, time=160):
    write_json(DATA, f"{MOD}/recipes/crushing/{name}.json", {
        "type": r("crushing"), "ingredient": item_ref(ingredient),
        "result": {"item": result if ":" in result else r(result), "count": count}, "time": time})


def ore_feature(name, size, count, targets, height, biomes, step, discard=0.0):
    write_json(DATA, f"{MOD}/worldgen/configured_feature/{name}.json", {
        "type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": discard,
                                            "targets": targets}})
    write_json(DATA, f"{MOD}/worldgen/placed_feature/{name}.json", {
        "feature": r(name), "placement": [
            {"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": height}, {"type": "minecraft:biome"}]})
    write_json(DATA, f"{MOD}/forge/biome_modifier/add_{name}.json", {
        "type": "forge:add_features", "biomes": biomes, "features": r(name), "step": step})


def gen_v2_data():
    base = f"{MOD}/loot_tables/blocks"
    write_json(DATA, f"{base}/azurite_ore.json", gem_ore_drop("azurite_ore", "azurite", 1, 2))
    write_json(DATA, f"{base}/deepslate_azurite_ore.json", gem_ore_drop("deepslate_azurite_ore", "azurite", 1, 2))
    write_json(DATA, f"{base}/ignium_ore.json", gem_ore_drop("ignium_ore", "ignium_crystal"))
    write_json(DATA, f"{base}/nebulite_ore.json", gem_ore_drop("nebulite_ore", "nebulite_shard"))
    for b in ("azurite_block", "ignium_block", "nebulite_block", "alloy_furnace", "sifter", "collector"):
        write_json(DATA, f"{base}/{b}.json", self_drop(b))

    # Compression 9 <-> 1 (le bloc d'Ignium brûle exactement 9x le cristal : aucun gain possible)
    for item, block in (("azurite", "azurite_block"), ("ignium_crystal", "ignium_block"),
                        ("nebulite_shard", "nebulite_block")):
        shaped(block, ["XXX", "XXX", "XXX"], {"X": item}, block)
        shapeless(f"{item}_from_block", [block], item, 9)
    for kind in ("smelting", "blasting"):
        cooking("azurite_from_ore", "azurite_ore", "azurite", 0.7, kind)
        cooking("azurite_from_deepslate_ore", "deepslate_azurite_ore", "azurite", 0.7, kind)
        cooking("ignium_crystal_from_ore", "ignium_ore", "ignium_crystal", 0.7, kind)
        cooking("nebulite_shard_from_ore", "nebulite_ore", "nebulite_shard", 1.0, kind)

    shaped("azurite_circuit", [" R ", "AGA", " R "],
           {"R": "minecraft:redstone", "A": "azurite", "G": "minecraft:gold_ingot"}, "azurite_circuit", 2)
    shaped("alloy_furnace", ["NNN", "CFC", "NIN"],
           {"N": "minecraft:nether_bricks", "C": "azurite_circuit", "F": "minecraft:furnace",
            "I": "ignium_crystal"}, "alloy_furnace")
    shaped("sifter", ["SSS", "CBC", "III"],
           {"S": "minecraft:string", "C": "azurite_circuit", "B": "minecraft:barrel",
            "I": "ignisteel_ingot"}, "sifter")
    shaped("collector", [" H ", "ICI", "IEI"],
           {"H": "minecraft:hopper", "I": "ignisteel_ingot", "C": "azurite_circuit",
            "E": "minecraft:ender_pearl"}, "collector")
    shaped("infused_crystalium_sword", ["X", "X", "W"],
           {"X": "infused_crystalium_ingot", "W": "crystalium_sword"}, "infused_crystalium_sword")

    # Fonderie
    alloy("infused_crystalium_ingot", "crystalium_ingot", 1, "nebulite_shard", 2, "infused_crystalium_ingot", time=300)
    alloy("ignisteel_ingot", "minecraft:iron_ingot", 1, "ignium_crystal", 1, "ignisteel_ingot")
    alloy("reinforced_obsidian", "minecraft:obsidian", 1, "crystalium_nugget", 3, "reinforced_obsidian")

    # Tamiseur (max 4 résultats)
    sifting("gravel", "minecraft:gravel", [("minecraft:flint", 1, 0.25), ("minecraft:iron_nugget", 2, 0.2),
                                           ("azurite", 1, 0.05), ("crystalium_nugget", 1, 0.005)])
    sifting("sand", "minecraft:sand", [("minecraft:clay_ball", 1, 0.2), ("minecraft:gold_nugget", 1, 0.12),
                                       ("azurite", 1, 0.03), ("minecraft:cactus", 1, 0.02)])
    sifting("soul_sand", "minecraft:soul_sand", [("minecraft:quartz", 1, 0.25), ("minecraft:gold_nugget", 2, 0.1),
                                                 ("ignium_crystal", 1, 0.04), ("minecraft:nether_wart", 1, 0.05)])

    # Broyeur (aucune boucle : rien ne redevient pierre/minerai)
    crushing("cobblestone", "minecraft:cobblestone", "minecraft:gravel", 1, 100)
    crushing("gravel", "minecraft:gravel", "minecraft:sand", 1, 100)
    crushing("azurite_ore", "azurite_ore", "azurite", 3)
    crushing("deepslate_azurite_ore", "deepslate_azurite_ore", "azurite", 3)
    crushing("ignium_ore", "ignium_ore", "ignium_crystal", 2)
    crushing("nebulite_ore", "nebulite_ore", "nebulite_shard", 2)
    crushing("blaze_rod", "minecraft:blaze_rod", "minecraft:blaze_powder", 3, 100)

    # Tags
    tag_add("minecraft", "blocks", "mineable/pickaxe", [r(b) for b in V2_CUBES] +
            [r("alloy_furnace"), r("sifter"), r("collector")])
    tag_add("minecraft", "blocks", "needs_iron_tool",
            [r(b) for b in ("azurite_ore", "deepslate_azurite_ore", "ignium_ore", "azurite_block", "ignium_block",
                            "alloy_furnace", "sifter", "collector")])
    tag_add("minecraft", "blocks", "needs_diamond_tool", [r("nebulite_ore"), r("nebulite_block")])
    tag_add("minecraft", "blocks", "beacon_base_blocks", [r("azurite_block"), r("nebulite_block")])
    tag_add("minecraft", "items", "beacon_payment_items", [r("azurite")])
    for name, blocks in (("azurite", ["azurite_ore", "deepslate_azurite_ore"]), ("ignium", ["ignium_ore"]),
                         ("nebulite", ["nebulite_ore"])):
        tag_add("forge", "blocks", "ores", [r(b) for b in blocks])
        tag_add("forge", "blocks", f"ores/{name}", [r(b) for b in blocks])
        tag_add("forge", "items", f"ores/{name}", [r(b) for b in blocks])
    tag_add("forge", "items", "gems/azurite", [r("azurite")])
    tag_add("forge", "items", "gems/ignium", [r("ignium_crystal")])
    tag_add("forge", "items", "gems/nebulite", [r("nebulite_shard")])
    tag_add("forge", "items", "ingots/ignisteel", [r("ignisteel_ingot")])
    tag_add("forge", "items", "ingots/infused_crystalium", [r("infused_crystalium_ingot")])

    # Worldgen
    ore_feature("azurite_ore", 7, 6, [
        {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
         "state": {"Name": r("azurite_ore")}},
        {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
         "state": {"Name": r("deepslate_azurite_ore")}}],
        {"type": "minecraft:uniform", "min_inclusive": {"absolute": -32}, "max_inclusive": {"absolute": 64}},
        "#minecraft:is_overworld", "underground_ores", 0.2)
    ore_feature("ignium_ore", 5, 8, [
        {"target": {"predicate_type": "minecraft:block_match", "block": "minecraft:netherrack"},
         "state": {"Name": r("ignium_ore")}}],
        {"type": "minecraft:uniform", "min_inclusive": {"absolute": 10}, "max_inclusive": {"absolute": 117}},
        "#minecraft:is_nether", "underground_decoration")
    ore_feature("nebulite_ore", 3, 5, [
        {"target": {"predicate_type": "minecraft:block_match", "block": "minecraft:end_stone"},
         "state": {"Name": r("nebulite_ore")}}],
        {"type": "minecraft:uniform", "min_inclusive": {"absolute": 0}, "max_inclusive": {"absolute": 80}},
        "#minecraft:is_end", "underground_ores", 0.5)


LANG.update({
    "block.crystalium.azurite_ore": ("Azurite Ore", "Minerai d'Azurite"),
    "block.crystalium.deepslate_azurite_ore": ("Deepslate Azurite Ore", "Minerai d'Azurite des abîmes"),
    "block.crystalium.ignium_ore": ("Ignium Ore", "Minerai d'Ignium"),
    "block.crystalium.nebulite_ore": ("Nebulite Ore", "Minerai de Nébulite"),
    "block.crystalium.azurite_block": ("Block of Azurite", "Bloc d'Azurite"),
    "block.crystalium.ignium_block": ("Block of Ignium", "Bloc d'Ignium"),
    "block.crystalium.nebulite_block": ("Block of Nebulite", "Bloc de Nébulite"),
    "block.crystalium.alloy_furnace": ("Alloy Furnace", "Fonderie"),
    "block.crystalium.sifter": ("Sifter", "Tamiseur"),
    "block.crystalium.collector": ("Collector", "Collecteur"),
    "item.crystalium.azurite": ("Azurite", "Azurite"),
    "item.crystalium.azurite_circuit": ("Azurite Circuit", "Circuit en Azurite"),
    "item.crystalium.ignium_crystal": ("Ignium Crystal", "Cristal d'Ignium"),
    "item.crystalium.nebulite_shard": ("Nebulite Shard", "Éclat de Nébulite"),
    "item.crystalium.ignisteel_ingot": ("Ignisteel Ingot", "Lingot d'Ignacier"),
    "item.crystalium.infused_crystalium_ingot": ("Infused Crystalium Ingot", "Lingot de Crystalium infusé"),
    "item.crystalium.infused_crystalium_sword": ("Infused Crystalium Sword", "Épée en Crystalium infusé"),
    "container.crystalium.alloy_furnace": ("Alloy Furnace", "Fonderie"),
    "container.crystalium.sifter": ("Sifter", "Tamiseur"),
    "container.crystalium.collector": ("Collector", "Collecteur"),
    "tooltip.crystalium.infused_sword": ("Sets the target on fire", "Enflamme la cible"),
})


if __name__ == "__main__":
    gen_textures()
    gen_models()
    gen_loot()
    gen_recipes()
    gen_tags()
    gen_worldgen()
    gen_v2_textures_models()
    gen_v2_data()
    gen_lang()
    print("Ressources générées dans", os.path.normpath(ROOT))
