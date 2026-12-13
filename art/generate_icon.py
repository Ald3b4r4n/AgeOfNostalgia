"""Gera o ícone do Age of Nostalgia em todos os formatos usados pelo projeto.

Uso: python art/generate_icon.py   (requer Pillow)

Desenho original: um escudo heráldico azul-real com borda dourada, uma torre de
castelo com ameias, porta em arco e uma coroa com rubi, sobre fundo noturno.
É o mesmo emblema que a interface desenha (ui/components/Components.kt).

Saídas:
  art/nostalgia.png (512), art/nostalgia-1024.png, art/nostalgia.ico
  desktop/src/main/resources/nostalgia.png
  android/src/main/res/mipmap-*/ic_launcher*.png (legado, redondo e camadas adaptativas)
  android/src/main/res/mipmap-anydpi-v26/ic_launcher*.xml
  android/src/main/res/drawable-*/ic_stat_nostalgia.png (notificação, branco)
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
ART = ROOT / "art"
RES = ROOT / "android" / "src" / "main" / "res"

GOLD_LIGHT = (246, 217, 142)
GOLD = (224, 176, 84)
GOLD_DARK = (169, 121, 42)
ROYAL = (38, 64, 122)
NIGHT_BLUE = (22, 34, 63)
NIGHT = (11, 16, 32)
CRIMSON = (176, 48, 58)
SS = 4


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def vgradient(size, top, bottom):
    w, h = size
    img = Image.new("RGB", size)
    d = ImageDraw.Draw(img)
    for y in range(h):
        d.line([(0, y), (w, y)], fill=lerp(top, bottom, y / max(1, h - 1)))
    return img


def bezier(p0, p1, p2, p3, n=40):
    pts = []
    for i in range(n + 1):
        t = i / n
        mt = 1 - t
        x = mt**3 * p0[0] + 3 * mt * mt * t * p1[0] + 3 * mt * t * t * p2[0] + t**3 * p3[0]
        y = mt**3 * p0[1] + 3 * mt * mt * t * p1[1] + 3 * mt * t * t * p2[1] + t**3 * p3[1]
        pts.append((x, y))
    return pts


def shield(w, h, inset, x0=0.0, y0=0.0):
    l, r, t = x0 + w * 0.14 + inset, x0 + w * 0.86 - inset, y0 + h * 0.10 + inset
    tip = (x0 + w * 0.5, y0 + h * 0.94 - inset)
    pts = [(l, t), (r, t), (r, y0 + h * 0.52)]
    pts += bezier((r, y0 + h * 0.52), (r, y0 + h * 0.74), (x0 + w * 0.66, y0 + h * 0.86), tip)
    pts += bezier(tip, (x0 + w * 0.34, y0 + h * 0.86), (l, y0 + h * 0.74), (l, y0 + h * 0.52))
    return pts


def emblem(size: int, silhouette: bool = False) -> Image.Image:
    """O emblema num quadrado transparente de `size` pixels."""
    S = size * SS
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    w = h = S
    # Escudo: borda dourada com gradiente diagonal
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).polygon(shield(w, h, 0), fill=255)
    if silhouette:
        img.paste((255, 255, 255, 255), (0, 0), mask)
    else:
        border = Image.new("RGB", (S, S))
        bd = ImageDraw.Draw(border)
        for i in range(S):
            bd.line([(i, 0), (0, i)], fill=lerp(GOLD_LIGHT, GOLD_DARK, i / S / 2))
            bd.line([(S - 1, i), (i, S - 1)], fill=lerp(GOLD_LIGHT, GOLD_DARK, 0.5 + i / S / 2))
        img.paste(border, (0, 0), mask)
        inner = Image.new("L", (S, S), 0)
        ImageDraw.Draw(inner).polygon(shield(w, h, w * 0.035), fill=255)
        img.paste(vgradient((S, S), ROYAL, NIGHT_BLUE), (0, 0), inner)

    d = ImageDraw.Draw(img)
    tower = GOLD if not silhouette else (0, 0, 0, 0)
    cut = NIGHT_BLUE if not silhouette else (255, 255, 255, 255)
    tl, tr, top, bottom = w * 0.36, w * 0.64, h * 0.40, h * 0.76
    if silhouette:
        # Na notificação a torre é um recorte no escudo branco.
        d.rectangle([tl, top, tr, bottom], fill=(0, 0, 0, 0))
    else:
        tg = vgradient((int(tr - tl), int(bottom - top + h * 0.06)), GOLD_LIGHT, GOLD_DARK)
        tmask = Image.new("L", tg.size, 0)
        tmd = ImageDraw.Draw(tmask)
        tmd.rectangle([0, h * 0.06, tg.size[0], tg.size[1]], fill=255)
        merlon = (tr - tl) / 5
        for i in (0, 2, 4):
            tmd.rectangle([i * merlon, 0, (i + 1) * merlon, h * 0.07], fill=255)
        img.paste(tg, (int(tl), int(top - h * 0.06)), tmask)
    if silhouette:
        merlon = (tr - tl) / 5
        for i in (0, 2, 4):
            d.rectangle([tl + i * merlon, top - h * 0.06, tl + (i + 1) * merlon, top], fill=(0, 0, 0, 0))
    # Porta em arco e janela
    door = [(w * 0.46, bottom), (w * 0.46, h * 0.64)]
    door += bezier((w * 0.46, h * 0.64), (w * 0.46, h * 0.57), (w * 0.54, h * 0.57), (w * 0.54, h * 0.64))
    door += [(w * 0.54, bottom)]
    d.polygon(door, fill=cut)
    d.rectangle([w * 0.485, h * 0.47, w * 0.515, h * 0.53], fill=cut)
    # Coroa
    crown = [(w * 0.38, h * 0.30), (w * 0.36, h * 0.17), (w * 0.44, h * 0.24), (w * 0.5, h * 0.15),
             (w * 0.56, h * 0.24), (w * 0.64, h * 0.17), (w * 0.62, h * 0.30)]
    d.polygon(crown, fill=GOLD_LIGHT if not silhouette else (0, 0, 0, 0))
    if not silhouette:
        r = w * 0.022
        d.ellipse([w * 0.5 - r, h * 0.255 - r, w * 0.5 + r, h * 0.255 + r], fill=CRIMSON)
    return img.resize((size, size), Image.LANCZOS)


def background(size: int, round_mask: bool = False, rounded: bool = True) -> Image.Image:
    S = size * SS
    bg = Image.new("RGB", (S, S))
    d = ImageDraw.Draw(bg)
    c = S / 2
    for r in range(int(S * 0.75), 0, -2):
        t = r / (S * 0.75)
        d.ellipse([c - r, c * 0.85 - r, c + r, c * 0.85 + r], fill=lerp((70, 40, 70), NIGHT, t))
    out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    mask = Image.new("L", (S, S), 0)
    md = ImageDraw.Draw(mask)
    if round_mask:
        md.ellipse([0, 0, S - 1, S - 1], fill=255)
    elif rounded:
        md.rounded_rectangle([0, 0, S - 1, S - 1], radius=S * 0.22, fill=255)
    else:
        md.rectangle([0, 0, S, S], fill=255)
    out.paste(bg, (0, 0), mask)
    return out.resize((size, size), Image.LANCZOS)


def full_icon(size: int, round_mask: bool = False) -> Image.Image:
    img = background(size, round_mask)
    e = emblem(int(size * 0.84))
    shadow = Image.new("RGBA", img.size, (0, 0, 0, 0))
    sh = e.split()[3].point(lambda a: a * 0.6)
    shadow.paste((0, 0, 0, 255), ((size - e.width) // 2, (size - e.height) // 2 + size // 40), sh)
    img.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(size / 60)))
    img.alpha_composite(e, ((size - e.width) // 2, (size - e.height) // 2))
    return img


def main():
    ART.mkdir(exist_ok=True)
    big = full_icon(1024)
    big.save(ART / "nostalgia-1024.png")
    big.resize((512, 512), Image.LANCZOS).save(ART / "nostalgia.png")
    big.save(ART / "nostalgia.ico", sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
    res_dir = ROOT / "desktop" / "src" / "main" / "resources"
    res_dir.mkdir(parents=True, exist_ok=True)
    big.resize((256, 256), Image.LANCZOS).save(res_dir / "nostalgia.png")
    (ROOT / "docs").mkdir(exist_ok=True)
    big.resize((420, 420), Image.LANCZOS).save(ROOT / "docs" / "icone.png")

    densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
    for name, scale in densities.items():
        d = RES / f"mipmap-{name}"
        d.mkdir(parents=True, exist_ok=True)
        legacy = int(48 * scale)
        full_icon(legacy).save(d / "ic_launcher.png")
        full_icon(legacy, round_mask=True).save(d / "ic_launcher_round.png")
        layer = int(108 * scale)
        background(layer, rounded=False).save(d / "ic_launcher_background.png")
        fg = Image.new("RGBA", (layer, layer), (0, 0, 0, 0))
        e = emblem(int(layer * 0.62))  # zona segura de 66dp em 108dp
        fg.alpha_composite(e, ((layer - e.width) // 2, (layer - e.height) // 2))
        fg.save(d / "ic_launcher_foreground.png")
        dd = RES / f"drawable-{name}"
        dd.mkdir(parents=True, exist_ok=True)
        emblem(int(24 * scale), silhouette=True).save(dd / "ic_stat_nostalgia.png")

    anydpi = RES / "mipmap-anydpi-v26"
    anydpi.mkdir(parents=True, exist_ok=True)
    xml = ('<?xml version="1.0" encoding="utf-8"?>\n'
           '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
           '    <background android:drawable="@mipmap/ic_launcher_background" />\n'
           '    <foreground android:drawable="@mipmap/ic_launcher_foreground" />\n'
           '    <monochrome android:drawable="@mipmap/ic_launcher_foreground" />\n'
           '</adaptive-icon>\n')
    (anydpi / "ic_launcher.xml").write_text(xml, encoding="utf-8")
    (anydpi / "ic_launcher_round.xml").write_text(xml, encoding="utf-8")
    print("Ícones gerados.")


if __name__ == "__main__":
    main()
