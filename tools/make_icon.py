#!/usr/bin/env python3
"""Generate src/res/drawable-nodpi/icon.png (requires Pillow)."""
import os
from PIL import Image, ImageDraw

S = 512
img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.rounded_rectangle([8, 8, S - 8, S - 8], radius=110, fill=(24, 24, 34, 255))
d.rounded_rectangle([56, 196, S - 56, 316], radius=60, fill=(38, 38, 52, 255))
cy, r = 256, 34
d.polygon([(140 - r * 0.8, cy), (140 + r * 0.7, cy - r), (140 + r * 0.7, cy + r)],
          outline=(255, 255, 255), width=13)
d.ellipse([256 - r, cy - r, 256 + r, cy + r], outline=(255, 183, 197), width=14)
d.rectangle([372 - r * 0.85, cy - r * 0.85, 372 + r * 0.85, cy + r * 0.85],
            outline=(255, 255, 255), width=13)
d.ellipse([216, 96, 254, 140], fill=(120, 200, 130))
d.ellipse([258, 96, 296, 140], fill=(120, 200, 130))
out = os.path.join(os.path.dirname(__file__), "..", "src", "res",
                   "drawable-nodpi", "icon.png")
os.makedirs(os.path.dirname(out), exist_ok=True)
img.save(out)
print("wrote", out)
