from PIL import Image
import math

N = 32
OUT = "src/main/resources/assets/heartblade/textures/item/"


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


# ---------------------------------------------------------------- SWORD
def make_sword():
    img = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    filled = {}

    OUTLINE = hexc("#14050c")
    blade_cols = {
        -3: hexc("#ffa08a"),
        -2: hexc("#f03a52"),
        -1: hexc("#b3142f"),
        0: hexc("#ff5a1f"),
        1: hexc("#8a0f2b"),
        2: hexc("#5e0a22"),
        3: hexc("#3b0717"),
    }
    GLOW_A = hexc("#ffe58a")
    GLOW_B = hexc("#ffb23a")
    GOLD_L = hexc("#fff0a0")
    GOLD = hexc("#ffc93c")
    GOLD_D = hexc("#b97a10")
    GOLD_DD = hexc("#7a4a08")
    RUBY = hexc("#ff2a55")
    RUBY_L = hexc("#ffc2d0")
    RUBY_D = hexc("#a00a30")
    HANDLE_A = hexc("#3b1d2e")
    HANDLE_B = hexc("#6a2f4d")

    def in_glow_rune(s):
        for a, b in ((12, 14.5), (16, 18.5), (20, 22.5), (24, 26.5)):
            if a <= s <= b:
                return True
        return False

    for y in range(N):
        for x in range(N):
            s = (x - y + 31) / 2.0  # position along the sword (0 = pommel, 31 = tip)
            d = x + y - 31  # offset across the sword
            c = None

            # --- blade
            if 10.5 <= s <= 30.6:
                hw = 3.2 if s <= 24 else 3.2 - (s - 24) * (2.8 / 6.6)
                if abs(d) <= hw:
                    dd = max(-3, min(3, d))
                    c = blade_cols[dd]
                    if dd == 0:
                        c = GLOW_A if in_glow_rune(s) else GLOW_B if s > 11 else blade_cols[0]
                    if dd in (-1, 1) and in_glow_rune(s) and 0:
                        c = GLOW_B
                    if s > 29.2:
                        c = hexc("#fff4e0")

            # --- guard (with raised wings)
            wing = abs(d) >= 6
            if 8.5 <= s < (11.9 if wing else 10.5) and abs(d) <= 9:
                if abs(d) <= 1:
                    c = RUBY_L if (d == -1 and s < 9.6) else RUBY if s < 10 else RUBY_D
                else:
                    c = GOLD_L if d < 0 and s > 9.4 else GOLD if s > 9.4 else GOLD_D
                    if abs(d) >= 8:
                        c = GOLD_D

            # --- handle
            if 3.5 <= s < 8.5 and abs(d) <= 1.2:
                c = HANDLE_A if int(s * 2) % 2 == 0 else HANDLE_B
                if d == -1:
                    c = HANDLE_B

            # --- pommel
            if 1.4 <= s < 3.5 and abs(d) <= 2.4:
                c = GOLD if d <= 0 else GOLD_D
                if abs(d) <= 1 and 1.9 <= s <= 3.1:
                    c = RUBY if d >= 0 else RUBY_L

            if c is not None:
                filled[(x, y)] = c

    # outline
    for (x, y) in list(filled.keys()):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            p = (x + dx, y + dy)
            if p not in filled and 0 <= p[0] < N and 0 <= p[1] < N:
                filled.setdefault(p, None)
    for p, c in list(filled.items()):
        if c is None:
            filled[p] = OUTLINE

    # blood-red aura around the outline (semi transparent)
    aura = {}
    for (x, y), c in filled.items():
        if c != OUTLINE:
            continue
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            p = (x + dx, y + dy)
            s = (p[0] - p[1] + 31) / 2.0
            if p not in filled and 0 <= p[0] < N and 0 <= p[1] < N and s > 10:
                aura[p] = (255, 50, 70, 70)

    px = img.load()
    for p, c in aura.items():
        px[p] = c
    for p, c in filled.items():
        px[p] = c

    # sparkles
    for (x, y, col) in ((24, 7, "#ffffff"), (22, 5, "#ffd0d8"), (27, 12, "#ffe58a"), (18, 12, "#ffd0d8")):
        if (x, y) not in filled:
            px[x, y] = hexc(col, 235)
    return img


# ---------------------------------------------------------------- HEART (vanilla style, 9x9 in a 16x16 canvas)
def make_heart():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rows = [
        "..OO.OO..",
        ".OWRORRRO.",
        "OWRRRRRRO",
        "ORRRRRRRO",
        "ORRRRRRRO",
        ".ORRRRRO.",
        "..ORRRO..",
        "...ORO...",
        "....O....",
    ]
    colors = {"O": hexc("#2b0000"), "R": hexc("#ff1313"), "W": hexc("#ffffff")}
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in colors:
                px[x + 3, y + 3] = colors[ch]
    return img


make_sword().save(OUT + "blood_blade.png")
make_heart().save(OUT + "heart.png")

