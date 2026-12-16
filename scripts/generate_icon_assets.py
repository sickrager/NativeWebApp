#!/usr/bin/env python3
"""Erzeugt die Store-/Branding-PNGs von NativeWebApp aus der Logo-Geometrie.

Quelle der Geometrie ist app/src/main/assets/logo.svg (identisch zu den
Vektor-Foregrounds der adaptiven Icons). Das Skript arbeitet ausschließlich
mit der Python-Standardbibliothek (Supersampling-Renderer, PNG-Encoder),
benötigt also auf dem CI-Runner keine zusätzlichen Pakete.

Erzeugte Dateien:
  - app/src/main/nativewebapp-playstore.png            512x512, Glyphe auf #F3E5F5
  - app/src/main/nativewebapp_shortcut-playstore.png   512x512, Glyphe auf #F3E5F5
  - app/src/main/nativewebapp_white-playstore.png      512x512, weiße Glyphe auf #8E24AA
  - app/src/main/web_hi_res_512.png                    512x512, Glyphe auf #F3E5F5
  - fastlane/metadata/android/en-US/images/icon.png    512x512, Glyphe auf #F3E5F5
  - graphics/logo.png                                 200x200, transparent, SVG-Randlage

Die Dateien liegen außerhalb von res/ und nehmen nicht am Build teil.
Alte native_alpha-*-playstore.png werden gelöscht (Umbenennung + Inhaltstausch,
Issue #210).
"""
import os
import struct
import sys
import zlib

REPO_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))

# Geometrie aus logo.svg (ViewBox 24,21,60,60; zwei abgerundete Quadrate + Punkt)
SQ1 = (29, 27, 61, 59, 10)
SQ2 = (47, 45, 79, 77, 10)
DOT = (63, 26, 6)
C_SQ1 = (0x5E, 0x35, 0xB1)
C_SQ2 = (0x8E, 0x24, 0xAA)
C_DOT = (0xAB, 0x47, 0xBC)
C_WHITE = (255, 255, 255)
BG_MAIN = (0xF3, 0xE5, 0xF5)
BG_WHITE = (0x8E, 0x24, 0xAA)


def in_rounded_rect(x, y, x0, y0, x1, y1, r):
    if x0 + r <= x <= x1 - r or y0 + r <= y <= y1 - r:
        return x0 <= x <= x1 and y0 <= y <= y1
    for cx, cy in ((x0 + r, y0 + r), (x1 - r, y0 + r), (x0 + r, y1 - r), (x1 - r, y1 - r)):
        if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
            return True
    return False


def render(size, bg, colors, gmap, ss=4):
    """Rendert die Glyphe; bg=None => transparenter Hintergrund.

    gmap = (Skalierung, offsetX, offsetY) in Bruchteilen der Kantenlänge,
    bezogen auf die SVG-Einheiten (u): Pixel(x) = (u * skalierung + offset) * size.
    Vektor-Drawable-Lage: (1/108, 0, 0). logo.svg-Lage (ViewBox 24,21,60,60,
    Breite 108): Einheit u -> (u - 24) * 1.8 px, also (1.8/108, -24*1.8/108, ...).
    """
    scale, offx, offy = gmap
    S = size * ss
    sc = scale * S
    ox = offx * S
    oy = offy * S
    sq1 = (SQ1[0] * sc + ox, SQ1[1] * sc + oy, SQ1[2] * sc + ox, SQ1[3] * sc + oy, SQ1[4] * sc)
    sq2 = (SQ2[0] * sc + ox, SQ2[1] * sc + oy, SQ2[2] * sc + ox, SQ2[3] * sc + oy, SQ2[4] * sc)
    dot = (DOT[0] * sc + ox, DOT[1] * sc + oy, DOT[2] * sc)
    c1, c2, c3 = colors
    rows = []
    for py in range(size):
        for px in range(size):
            r = g = b = a = 0
            for sy in range(ss):
                for sx in range(ss):
                    x = px * ss + sx + 0.5
                    y = py * ss + sy + 0.5
                    col = None
                    if in_rounded_rect(x, y, *sq1):
                        col = c1
                    if col is None and in_rounded_rect(x, y, *sq2):
                        col = c2
                    if col is None and (x - dot[0]) ** 2 + (y - dot[1]) ** 2 <= dot[2] ** 2:
                        col = c3
                    if col is None:
                        if bg is None:
                            continue
                        col = bg
                    r += col[0]
                    g += col[1]
                    b += col[2]
                    a += 255
            n = ss * ss
            rows.append((r // n, g // n, b // n, a // n))
    return rows


def write_png(path, size, rows):
    raw = b""
    for y in range(size):
        raw += b"\x00" + b"".join(bytes(rows[y * size + x]) for x in range(size))

    def chunk(tag, data):
        return (
            struct.pack(">I", len(data))
            + tag
            + data
            + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
        )

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)
    return os.path.getsize(path)


def main():
    vector_map = (1.0 / 108.0, 0.0, 0.0)
    logo_map = (1.8 / 108.0, -24 * 1.8 / 108.0, -21 * 1.8 / 108.0)
    jobs = [
        ("app/src/main/nativewebapp-playstore.png", 512, BG_MAIN, (C_SQ1, C_SQ2, C_DOT), vector_map),
        ("app/src/main/nativewebapp_shortcut-playstore.png", 512, BG_MAIN, (C_SQ1, C_SQ2, C_DOT), vector_map),
        ("app/src/main/nativewebapp_white-playstore.png", 512, BG_WHITE, (C_WHITE, C_WHITE, C_WHITE), vector_map),
        ("app/src/main/web_hi_res_512.png", 512, BG_MAIN, (C_SQ1, C_SQ2, C_DOT), vector_map),
        ("fastlane/metadata/android/en-US/images/icon.png", 512, BG_MAIN, (C_SQ1, C_SQ2, C_DOT), vector_map),
        ("graphics/logo.png", 200, None, (C_SQ1, C_SQ2, C_DOT), logo_map),
    ]
    for rel, size, bg, colors, gmap in jobs:
        rows = render(size, bg, colors, gmap)
        n = write_png(os.path.join(REPO_ROOT, rel), size, rows)
        print(f"erzeugt {rel} ({size}x{size}, {n} Bytes)")
    removed = [
        "app/src/main/native_alpha-playstore.png",
        "app/src/main/native_alpha_shortcut-playstore.png",
        "app/src/main/native_alpha_white-playstore.png",
    ]
    for rel in removed:
        p = os.path.join(REPO_ROOT, rel)
        if os.path.exists(p):
            os.remove(p)
            print(f"entfernt {rel}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
