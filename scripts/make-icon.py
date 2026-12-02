#!/usr/bin/env python3
"""Genera el icono (nota musical sobre degradado naranja) y la pantalla de inicio de Android."""
from pathlib import Path
from PIL import Image, ImageDraw
root = Path(__file__).resolve().parent.parent
res = root / "android/app/src/main/res"
A, B, BG, INK = (255, 106, 61), (255, 179, 71), (11, 11, 13), (17, 17, 17)

def gradient(s):
    im = Image.new("RGB", (s, s)); px = im.load()
    for y in range(s):
        for x in range(s):
            t = (x + y) / (2 * s - 2); px[x, y] = tuple(int(A[i] + (B[i] - A[i]) * t) for i in range(3))
    return im

def note(d, s, ox=0, oy=0, k=1.0, col=INK):
    """Doble corchea, centrada; k = escala relativa."""
    u = s * k / 24; c = lambda x, y: (ox + s / 2 + (x - 12) * u, oy + s / 2 + (y - 12) * u)
    w = max(2, int(2.4 * u))
    for a, b in [((9, 18), (9, 6)), ((9, 6), (20, 4)), ((20, 4), (20, 16))]:
        d.line([c(*a), c(*b)], fill=col, width=w)
    for x, y in [(6.5, 18), (17.5, 16)]:
        cx, cy = c(x, y); r = 3 * u; d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)

def icon(s, rounded):
    big = s * 4; im = gradient(big).convert("RGBA"); d = ImageDraw.Draw(im)
    note(d, big, k=0.62)
    m = Image.new("L", (big, big), 0); md = ImageDraw.Draw(m)
    (md.ellipse if rounded else lambda b, fill: md.rounded_rectangle(b, radius=big * 0.22, fill=fill))([0, 0, big - 1, big - 1], fill=255)
    im.putalpha(m); return im.resize((s, s), Image.LANCZOS)

def foreground(s):
    big = s * 4; im = Image.new("RGBA", (big, big), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    note(d, big, k=0.42); return im.resize((s, s), Image.LANCZOS)

sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for dpi, s in sizes.items():
    folder = res / f"mipmap-{dpi}"; folder.mkdir(parents=True, exist_ok=True)
    icon(s, False).save(folder / "ic_launcher.png"); icon(s, True).save(folder / "ic_launcher_round.png")
    foreground(int(s * 108 / 48)).save(folder / "ic_launcher_foreground.png")
# Fondo del icono adaptable: color naranja
(res / "values").mkdir(exist_ok=True)
(res / "values" / "ic_launcher_background.xml").write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <color name="ic_launcher_background">#FF6A3D</color>\n</resources>\n')
# Pantallas de inicio: fondo oscuro con el icono en el centro
for p in res.glob("drawable*/splash.png"):
    w, h = Image.open(p).size; im = Image.new("RGB", (w, h), BG)
    s = int(min(w, h) * 0.28); ic = icon(s, False); im.paste(ic, ((w - s) // 2, (h - s) // 2), ic); im.save(p)
big = icon(512, False); (root / "assets-src").mkdir(exist_ok=True); big.save(root / "assets-src" / "icono-512.png")
print("Iconos generados")
