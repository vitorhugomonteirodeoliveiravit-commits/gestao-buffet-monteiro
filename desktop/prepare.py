"""Prepara o instalador da marca; evita misturar os dados das empresas."""
import json
import re
import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

brand = sys.argv[1] if len(sys.argv) > 1 else "buffet"
if brand not in ("buffet", "monteiro"):
    raise SystemExit("Empresa inválida")
root = Path(__file__).resolve().parent
source = root.parent / brand / "index.html"
target = root / "app"
assets = root / "build"
target.mkdir(exist_ok=True)
assets.mkdir(exist_ok=True)
html = source.read_text(encoding="utf-8")
# Os apps nativos são independentes; a troca entre marcas não acontece por URL local.
html = re.sub(r'<a href="(?:Buffet_Tropical_ADM_v4|Monteiro_Eventos_ADM_v4)\.html"[^>]*>.*?</a>', '', html, flags=re.I|re.S)
(target / "index.html").write_text(html, encoding="utf-8")

conf = {"buffet":("Buffet Tropical","#8B2547","BT"),"monteiro":("Monteiro Eventos","#205496","ME")}
name,hex_color,letters = conf[brand]
(target / "brand.json").write_text(json.dumps({"code":brand,"title":name,"background":"#f5f7fb"},ensure_ascii=False),encoding="utf-8")
im = Image.new("RGBA",(512,512),hex_color)
d = ImageDraw.Draw(im)
d.rounded_rectangle((30,30,482,482),radius=95,fill=hex_color)
try: font = ImageFont.truetype("C:/Windows/Fonts/arialbd.ttf",220)
except OSError: font = ImageFont.load_default()
bbox = d.textbbox((0,0),letters,font=font)
x=(512-(bbox[2]-bbox[0]))//2-bbox[0]
y=(512-(bbox[3]-bbox[1]))//2-bbox[1]
d.text((x,y),letters,fill="white",font=font)
im.save(assets / "icon.ico",format="ICO",sizes=[(16,16),(24,24),(32,32),(48,48),(64,64),(128,128),(256,256)])
print(f"Preparado {name}")
