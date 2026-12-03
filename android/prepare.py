"""Prepara versões Android independentes dos dois sistemas."""
from pathlib import Path
import re

root = Path(__file__).resolve().parent.parent
for brand in ("buffet", "monteiro"):
    html = (root / brand / "index.html").read_text(encoding="utf-8")
    html = re.sub(
        r'<a href="(?:Buffet_Tropical_ADM_v4|Monteiro_Eventos_ADM_v4)\.html"[^>]*>.*?</a>',
        "", html, flags=re.I | re.S
    )
    folder = root / "android" / "app" / "src" / brand / "assets"
    folder.mkdir(parents=True, exist_ok=True)
    (folder / "index.html").write_text(html, encoding="utf-8")
    print(f"Android assets preparados: {brand}")
