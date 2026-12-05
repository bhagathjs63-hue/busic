#!/usr/bin/env python3
"""Regenerate every BUSIC launcher icon.

Usage:
  python3 scripts/make_icons.py                 # placeholder "B" icon
  python3 scripts/make_icons.py my_logo.png     # use YOUR logo (square PNG, transparent bg best)
  python3 scripts/make_icons.py my_logo.png "#101018"   # ...and a custom background color
"""
import sys, os
from PIL import Image, ImageDraw, ImageFont

RES = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res")
BG = sys.argv[2] if len(sys.argv) > 2 else "#0E0E14"
ACCENT = "#FF3D5A"

def placeholder(size=1024):
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    font = None
    for f in ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
              "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf"]:
        if os.path.exists(f):
            font = ImageFont.truetype(f, int(size * 0.62)); break
    if font is None: font = ImageFont.load_default()
    bb = d.textbbox((0, 0), "B", font=font)
    w, h = bb[2] - bb[0], bb[3] - bb[1]
    d.text(((size - w) / 2 - bb[0], (size - h) / 2 - bb[1]), "B", font=font, fill=ACCENT)
    return im

def load_fg():
    if len(sys.argv) > 1 and os.path.exists(sys.argv[1]):
        im = Image.open(sys.argv[1]).convert("RGBA")
        s = max(im.size); sq = Image.new("RGBA", (s, s), (0, 0, 0, 0))
        sq.paste(im, ((s - im.width) // 2, (s - im.height) // 2)); return sq
    return placeholder()

def silhouette(im, color=(255, 255, 255)):
    out = Image.new("RGBA", im.size, color + (0,)); out.putalpha(im.getchannel("A")); return out

def adaptive_layer(fg, px):
    # Adaptive icons: 108dp canvas, visible safe zone is the inner 66%.
    canvas = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    inner = int(px * 0.60)
    f = fg.resize((inner, inner), Image.LANCZOS)
    canvas.paste(f, ((px - inner) // 2, (px - inner) // 2), f); return canvas

def legacy(fg, px, round_=False):
    bg = Image.new("RGBA", (px, px), BG)
    inner = int(px * 0.72)
    f = fg.resize((inner, inner), Image.LANCZOS)
    bg.paste(f, ((px - inner) // 2, (px - inner) // 2), f)
    mask = Image.new("L", (px, px), 0); d = ImageDraw.Draw(mask)
    if round_: d.ellipse((0, 0, px - 1, px - 1), fill=255)
    else: d.rounded_rectangle((0, 0, px - 1, px - 1), radius=int(px * 0.22), fill=255)
    bg.putalpha(mask); return bg

fg = load_fg()
legacy_sizes = {"ldpi": 36, "mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
adapt_sizes = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}

def save(im, rel):
    p = os.path.join(RES, rel); os.makedirs(os.path.dirname(p), exist_ok=True); im.save(p)

for dpi, px in legacy_sizes.items():
    save(legacy(fg, px), f"mipmap-{dpi}/ic_launcher.png")
    save(legacy(fg, px, True), f"mipmap-{dpi}/ic_launcher_round.png")
for dpi, px in adapt_sizes.items():
    save(adaptive_layer(fg, px), f"mipmap-{dpi}/ic_launcher_foreground.png")
    save(adaptive_layer(silhouette(fg), px), f"mipmap-{dpi}/ic_launcher_monochrome.png")
for dpi in ["mdpi", "hdpi", "xxhdpi", "xxxhdpi"]:
    save(legacy(fg, 512), f"mipmap-{dpi}/ic_launcher_static.png")
save(silhouette(fg).resize((512, 512), Image.LANCZOS), "drawable/ic_launcher_nobg.png")

# background colors
for name in ["ic_launcher_background.xml"]:
    p = os.path.join(RES, "values", name)
    open(p, "w").write(f'<?xml version="1.0" encoding="utf-8"?>\n<resources>\n  <color name="ic_launcher_background">{BG.lower()}</color>\n</resources>\n')
print("done")
