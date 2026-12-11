#!/usr/bin/env python3
"""The owner's Ztunes mark: a red disc on a black tile, a black Z inside it.

    python3 scripts/brand/final.py master [#RRGGBB]   # assets/brand/ztunes.svg
    python3 scripts/brand/final.py shades <out.png>   # shade options side by side

Construction (100 box, disc r = 40 at the centre, so the disc is 80 % of the tile):
  the Z is three subpaths — a top bar (y 28..39), a bottom bar (y 61..72) and a parallelogram
  running from the top-right corner down to the bottom-left (16 units wide horizontally,
  through the disc's centre). Everything sits inside a 44 x 44 square centred on the disc, so
  the glyph's corners stay ~9 units clear of the rim at every size.
"""
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]

TILE = "#000000"
GLYPH_INK = "#000000"
RED = "#FE3535"          # the ONE accent (see layout.css / Tokens)
SHADES = [("Ztunes red", "#FE3535"), ("Crimson", "#E02020"), ("Vermilion", "#FF5040")]
DISC_R = 40.0

# The Z: top bar, bottom bar, diagonal — one path in the 100 box.
Z_PATH = "M28 28H72V39H28ZM28 61H72V72H28ZM56 28H72L44 72H28Z"


def master(red=RED):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" width="100" height="100">'
            f'<rect id="bg" width="100" height="100" fill="{TILE}"/>'
            f'<g id="mark"><circle id="disc" cx="50" cy="50" r="{DISC_R:g}" fill="{red}"/>'
            f'<path id="glyph" fill="{GLYPH_INK}" d="{Z_PATH}"/></g></svg>\n')


def shades(out):
    import importlib.util
    spec = importlib.util.spec_from_file_location("gb", HERE / "gen-brand.py")
    gb = importlib.util.module_from_spec(spec); spec.loader.exec_module(gb)
    W, H = 1500, 900
    b = [f'<rect width="{W}" height="{H}" fill="#F2F2F7"/>', f'<rect y="330" width="{W}" height="300" fill="#1C1C1E"/>',
         '<defs><linearGradient id="wall" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#2B3A67"/>'
         '<stop offset="1" stop-color="#B06AB3"/></linearGradient></defs>',
         f'<rect y="630" width="{W}" height="270" fill="url(#wall)"/>']
    for i, (name, hexc) in enumerate(SHADES):
        m = master(hexc)
        x0 = 40 + i * 490
        b.append(gb.framed(m, x0, 30, 240))
        for sz, oy in ((64, 0), (32, 84), (16, 136)):
            b.append(gb.framed(m, x0 + 270, 60 + oy, sz))
        tag = "  (shipped)" if hexc == RED else ""
        b.append(f'<text x="{x0}" y="300" font-family="Helvetica Neue" font-size="22" fill="#1C1C1E">{name} {hexc}{tag}</text>')
        b.append(gb.framed(m, x0, 370, 180))
        for sz, oy in ((64, 0), (32, 84), (16, 136)):
            b.append(gb.framed(m, x0 + 210, 380 + oy, sz))
        b.append(f'<rect x="{x0 - 10}" y="680" width="300" height="100" rx="26" fill="#fff" fill-opacity="0.22"/>')
        for k in range(3):
            b.append(gb.framed(m, x0 + 8 + k * 96, 698, 64) if k == 1 else
                     f'<rect x="{x0 + 8 + k * 96}" y="698" width="64" height="64" rx="14" fill="{["#0A84FF", "#FF9F0A"][k // 2]}"/>')
    r = gb.Renderer()
    try:
        r.add(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">{"".join(b)}</svg>',
              out, f"{W}x{H}")
        r.run()
    finally:
        r.close()


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else ""
    if cmd == "master":
        red = sys.argv[2] if len(sys.argv) > 2 else RED
        p = ROOT / "assets/brand/ztunes.svg"
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(master(red)); print("wrote", p)
    elif cmd == "shades":
        shades(sys.argv[2])
    else:
        sys.exit(__doc__)
