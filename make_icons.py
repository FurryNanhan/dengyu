# -*- coding: utf-8 -*-
"""生成各密度启动图标：· — 的灯语意象"""
from PIL import Image, ImageDraw
import os

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'app', 'src', 'main', 'res')
SIZES = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}

BG = (11, 13, 18, 255)
AMBER = (255, 180, 84, 255)
GLOW = (255, 180, 84, 46)

for name, S in SIZES.items():
    big = S * 4
    im = Image.new('RGBA', (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)

    # 圆角底
    r = int(big * 0.23)
    d.rounded_rectangle([0, 0, big - 1, big - 1], radius=r, fill=BG)

    # 微光晕
    cx = big * 0.5
    d.ellipse([cx - big * 0.30, big * 0.10, cx + big * 0.30, big * 0.70], fill=GLOW)

    # 点
    cy = big * 0.40
    rr = big * 0.105
    d.ellipse([cx - rr, cy - rr, cx + rr, cy + rr], fill=AMBER)

    # 划
    w, h = big * 0.34, big * 0.088
    y = big * 0.635
    d.rounded_rectangle([cx - w / 2, y - h / 2, cx + w / 2, y + h / 2], radius=h / 2, fill=AMBER)

    im = im.resize((S, S), Image.LANCZOS)

    out = os.path.join(BASE, 'mipmap-' + name)
    os.makedirs(out, exist_ok=True)
    im.save(os.path.join(out, 'ic_launcher.png'))
    print('mipmap-%s/ic_launcher.png  %dpx' % (name, S))
