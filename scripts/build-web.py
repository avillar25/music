#!/usr/bin/env python3
"""Genera www/ a partir de src/: index.html con versión e historial, y la librería de etiquetas."""
from pathlib import Path
import json, re, shutil
root = Path(__file__).resolve().parent.parent
src = root / "src"
t = (src / "template.html").read_text(encoding="utf-8")
version = (root / "VERSION").read_text(encoding="utf-8").strip()
log = []
for block in re.split(r"^## ", (root / "CHANGELOG.md").read_text(encoding="utf-8"), flags=re.M)[1:]:
    head, _, body = block.partition("\n")
    m = re.match(r"v?([\d.]+)\s*(?:—|-)?\s*(.*)", head.strip())
    if m: log.append({"v": "v" + m.group(1), "date": m.group(2).strip(), "text": body.strip()})
import base64
def font(path):
    return "data:font/woff2;base64," + base64.b64encode((root / path).read_bytes()).decode()
t = t.replace("__FONT_PIXEL__", font("src/fonts/pixel.woff2"))
t = t.replace("__FONT_TERM__", font("src/fonts/terminal.woff2"))
t = t.replace("__APP_VERSION__", "v" + version)
t = t.replace("__CHANGELOG__", json.dumps(log, ensure_ascii=False).replace("</", "<\\/"))
(root / "www").mkdir(exist_ok=True)
(root / "www" / "index.html").write_text(t, encoding="utf-8")
shutil.copy(src / "jsmediatags.min.js", root / "www" / "jsmediatags.min.js")
print("www/ generado")
