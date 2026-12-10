# Builds the adaptive icon monochrome layer (themed icons) from the source image.
# Usage: python3 art/make_monochrome.py art/koillectionmobile_logo_src.png androidApp/src/main/res preview.png
import sys
from PIL import Image
src = Image.open(sys.argv[1]).convert('RGB')
res = sys.argv[2]
w, h = src.size
px = src.load()
mask = Image.new('L', (w, h), 0)
mp = mask.load()
for y in range(h):
    for x in range(w):
        r, g, b = px[x, y]
        lum = 0.299 * r + 0.587 * g + 0.114 * b
        dark = lum < 75
        spine = r > 150 and g < 100 and b < 100 and x < 315
        if dark or spine:
            mp[x, y] = 255
# Image Asset placed the 1024px source at 80% of the 108dp layer.
canvas = round(w / 0.8)
off = (canvas - w) // 2
full = Image.new('L', (canvas, canvas), 0)
full.paste(mask, (off, off))
white = Image.new('L', (canvas, canvas), 255)
for d, size in [('mdpi', 108), ('hdpi', 162), ('xhdpi', 216), ('xxhdpi', 324), ('xxxhdpi', 432)]:
    a = full.resize((size, size), Image.LANCZOS)
    out = Image.merge('RGBA', (white.resize((size, size)),) * 3 + (a,))
    out.save(f'{res}/mipmap-{d}/ic_launcher_monochrome.webp', lossless=True)
# preview: black on light grey, xxxhdpi
a = full.resize((432, 432), Image.LANCZOS)
prev = Image.new('RGB', (432, 432), (230, 230, 230))
prev.paste((20, 60, 60), (0, 0), a)
prev.save(sys.argv[3])
