#!/usr/bin/env python3
"""Genera los iconos de Android y la pantalla de inicio a partir de assets-src/*.svg (logo «Halo»).
Necesita rsvg-convert (librsvg) y Pillow."""
import subprocess
from pathlib import Path
from PIL import Image
root = Path(__file__).resolve().parent.parent
res, src = root / "android/app/src/main/res", root / "assets-src"
def svg(name, size, out): subprocess.run(["rsvg-convert", "-w", str(size), "-h", str(size), str(src / name), "-o", str(out)], check=True)
for dpi, s in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
    d = res / f"mipmap-{dpi}"; a = s * 108 // 48
    svg("icono.svg", s, d / "ic_launcher.png"); svg("icono-redondo.svg", s, d / "ic_launcher_round.png")
    svg("icono-nota.svg", a, d / "ic_launcher_foreground.png"); svg("icono-fondo.svg", a, d / "ic_launcher_background.png")
svg("icono.svg", 512, src / "icono-512.png")
ic0 = Image.open(src / "icono-512.png").convert("RGBA")
for p in res.glob("drawable*/splash.png"):
    w, h = Image.open(p).size; im = Image.new("RGB", (w, h), (11, 7, 25)); s = int(min(w, h) * 0.28)
    ic = ic0.resize((s, s), Image.LANCZOS); im.paste(ic, ((w - s) // 2, (h - s) // 2), ic); im.save(p)
print("Iconos generados")
