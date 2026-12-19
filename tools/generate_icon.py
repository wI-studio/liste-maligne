"""Génère l'icône de Liste Maligne (adaptive icon + legacy) dans app/src/main/res.

Usage : pip install pillow && python3 tools/generate_icon.py
"""
from PIL import Image, ImageDraw
import math, os, sys

S = 1024

def lerp(a, b, t): return a + (b - a) * t
def lerp_color(c1, c2, t): return tuple(int(lerp(c1[i], c2[i], t)) for i in range(3))

def paste_rotated(base, size, color, center, angle):
    w, h = size
    tile = Image.new("RGBA", (max(w, h) * 2, max(w, h) * 2), (0, 0, 0, 0))
    d = ImageDraw.Draw(tile)
    cx, cy = tile.size[0] // 2, tile.size[1] // 2
    d.ellipse([cx - w // 2, cy - h // 2, cx + w // 2, cy + h // 2], fill=color)
    tile = tile.rotate(angle, expand=False, resample=Image.BICUBIC)
    base.alpha_composite(tile, (int(center[0] - tile.size[0] / 2), int(center[1] - tile.size[1] / 2)))

def star(draw, center, r_out, r_in, color, rotation=0):
    pts = []
    for i in range(8):
        r = r_out if i % 2 == 0 else r_in
        a = math.radians(rotation + i * 45)
        pts.append((center[0] + r * math.cos(a), center[1] + r * math.sin(a)))
    draw.polygon(pts, fill=color)

img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

# soft shadow (drawn on its own layer so alpha blends correctly)
shadow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
sd = ImageDraw.Draw(shadow)
sd.ellipse([295, 808, 729, 872], fill=(40, 16, 70, 55))
img.alpha_composite(shadow)

# baguette sticks behind the fruit
def baguette(x0, y0, x1, y1):
    d.line([(x0, y0), (x1, y1)], fill=(227, 168, 84, 255), width=64)
    for cx, cy in [(x0, y0), (x1, y1)]:
        d.ellipse([cx - 32, cy - 32, cx + 32, cy + 32], fill=(227, 168, 84, 255))
    # score marks near the tip
    for t in (0.72, 0.84):
        cx, cy = lerp(x0, x1, t), lerp(y0, y1, t)
        d.line([(cx - 26, cy + 14), (cx + 26, cy - 14)], fill=(250, 226, 170, 255), width=12)

baguette(405, 480, 305, 245)
baguette(620, 480, 722, 250)

# pear (centre)
d.ellipse([468, 238, 556, 335], fill=(181, 217, 75, 255))          # small top
d.ellipse([424, 315, 600, 515], fill=(181, 217, 75, 255))          # big bottom
d.ellipse([460, 350, 505, 415], fill=(205, 232, 120, 255))         # highlight
d.line([(512, 255), (522, 212)], fill=(124, 63, 33, 255), width=15)
paste_rotated(img, (104, 44), (87, 178, 74, 255), (568, 222), 24)
d = ImageDraw.Draw(img)

# red apple (left)
d.ellipse([248, 292, 462, 506], fill=(232, 56, 70, 255))
d.ellipse([285, 330, 340, 400], fill=(255, 146, 152, 255))
d.line([(352, 302), (362, 250)], fill=(124, 63, 33, 255), width=16)
paste_rotated(img, (112, 46), (87, 178, 74, 255), (408, 252), -26)
d = ImageDraw.Draw(img)

# orange (right)
d.ellipse([572, 300, 786, 514], fill=(255, 159, 28, 255))
d.ellipse([612, 338, 664, 402], fill=(255, 205, 120, 255))
for cx, cy in [(725, 415), (752, 452), (700, 468)]:
    d.ellipse([cx - 9, cy - 9, cx + 9, cy + 9], fill=(230, 126, 10, 255))
d.line([(682, 310), (696, 260)], fill=(124, 63, 33, 255), width=15)
paste_rotated(img, (108, 44), (87, 178, 74, 255), (738, 256), 22)
d = ImageDraw.Draw(img)

# basket body: vertical gradient strips
top_y, bot_y = 470, 850
for i in range(60):
    t0, t1 = i / 60, (i + 1) / 60
    y0, y1 = lerp(top_y, bot_y, t0), lerp(top_y, bot_y, t1) + 2
    xl0, xr0 = lerp(215, 305, t0), lerp(809, 719, t0)
    xl1, xr1 = lerp(215, 305, t1), lerp(809, 719, t1)
    d.polygon([(xl0, y0), (xr0, y0), (xr1, y1), (xl1, y1)], fill=lerp_color((255, 122, 89), (234, 63, 47), t0) + (255,))

# slats (blended overlay), kept off-centre so the face stays clean
ov = Image.new("RGBA", (S, S), (0, 0, 0, 0))
od = ImageDraw.Draw(ov)
for t in [0.10, 0.24, 0.36, 0.64, 0.76, 0.90]:
    od.line([(lerp(215, 809, t), 518), (lerp(305, 719, t), 822)], fill=(122, 32, 22, 70), width=15)
img.alpha_composite(ov)
d = ImageDraw.Draw(img)

# rim (slight overhang, fully opaque)
d.rounded_rectangle([198, 438, 826, 514], radius=38, fill=(205, 56, 41, 255))

# happy face
d.ellipse([402, 592, 456, 646], fill=(57, 32, 24, 255))
d.ellipse([568, 592, 622, 646], fill=(57, 32, 24, 255))
d.ellipse([420, 604, 438, 622], fill=(255, 255, 255, 255))
d.ellipse([586, 604, 604, 622], fill=(255, 255, 255, 255))
d.arc([455, 612, 569, 722], start=20, end=160, fill=(57, 32, 24, 255), width=21)
cheeks = Image.new("RGBA", (S, S), (0, 0, 0, 0))
cd = ImageDraw.Draw(cheeks)
cd.ellipse([330, 648, 428, 700], fill=(255, 120, 130, 125))
cd.ellipse([596, 648, 694, 700], fill=(255, 120, 130, 125))
img.alpha_composite(cheeks)
d = ImageDraw.Draw(img)

# sparkles & confetti
star(d, (152, 228), 46, 15, (255, 197, 61, 255), 10)
star(d, (848, 262), 36, 12, (255, 255, 255, 255), -15)
star(d, (808, 140), 24, 8, (255, 107, 74, 255), 25)
for cx, cy, r, col in [(112, 425, 16, (255, 197, 61, 255)), (902, 455, 14, (87, 211, 154, 255)), (875, 625, 12, (255, 255, 255, 255)), (135, 645, 12, (255, 107, 74, 255))]:
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)

os.makedirs("/tmp/icon-preview", exist_ok=True)
bg = Image.new("RGBA", (S, S), (109, 40, 217, 255))
bg.alpha_composite(img)
bg.convert("RGB").save("/tmp/preview-violet.png")

densities = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
out_root = sys.argv[1] if len(sys.argv) > 1 else "app/src/main/res"
for name, px in densities.items():
    out_dir = os.path.join(out_root, f"mipmap-{name}")
    os.makedirs(out_dir, exist_ok=True)
    img.resize((px, px), Image.LANCZOS).save(os.path.join(out_dir, "ic_launcher_foreground.png"))
    legacy = Image.new("RGBA", (px, px), (109, 40, 217, 255))
    legacy.alpha_composite(img.resize((px, px), Image.LANCZOS))
    mask = Image.new("L", (px, px), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, px, px], radius=int(px * 0.22), fill=255)
    legacy.putalpha(mask)
    legacy.save(os.path.join(out_dir, "ic_launcher.png"))
    legacy.save(os.path.join(out_dir, "ic_launcher_round.png"))
print("done ->", "/tmp/preview-violet.png", "| densities ->", out_root)
