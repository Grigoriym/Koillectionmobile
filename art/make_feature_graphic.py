# Builds the 1024x500 Play feature graphic from the source image.
# Usage: python3 art/make_feature_graphic.py art/koillectionmobile_logo_src.png fastlane/metadata/android/en-US/images/featureGraphic.png
import sys
from PIL import Image, ImageDraw, ImageFont
src = Image.open(sys.argv[1]).convert('RGB')
W, H = 1024, 500
img = Image.new('RGB', (W, H), (0x22, 0xA0, 0xA1))
book = src.crop((212, 198, 812, 826)).resize((360, 377), Image.LANCZOS)
from PIL import ImageFilter
def keep(c):
    r, g, b = c
    return 255 if abs(r - 34) + abs(g - 160) + abs(b - 161) > 60 else 0
m = Image.new('L', book.size)
m.putdata([keep(c) for c in book.getdata()])
m = m.filter(ImageFilter.MaxFilter(3)).filter(ImageFilter.GaussianBlur(1))
img.paste(book, (60, (H - 377) // 2), m)
d = ImageDraw.Draw(img)
title = ImageFont.truetype('/usr/share/fonts/truetype/ubuntu/Ubuntu-B.ttf', 64)
sub = ImageFont.truetype('/usr/share/fonts/truetype/ubuntu/Ubuntu-R.ttf', 30)
x = 450
d.text((x, 180), 'KoillectionMobile', font=title, fill=(255, 255, 255))
d.text((x, 270), 'Your Koillection catalogue,', font=sub, fill=(232, 246, 246))
d.text((x, 308), 'on your phone', font=sub, fill=(232, 246, 246))
img.save(sys.argv[2])
