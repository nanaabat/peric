#!/usr/bin/env python3
"""Original placeholder art for Egyir.

These are simple pixel drawings made for this repository. They are not
sprites from Angry Birds or any other game. Re-run from the repo root:

    python3 tools/generate_placeholders.py
"""

from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "assets"
ICONS = ROOT / "lwjgl3" / "src" / "main" / "resources"

# Window the desktop and HTML launchers open, and the background scale in Egyir.
WINDOW_W, WINDOW_H = 960, 540
BACKGROUND_SCALE = 0.35
BG_W = round(WINDOW_W / BACKGROUND_SCALE)
BG_H = round(WINDOW_H / BACKGROUND_SCALE)

BIRD_SCALE = 30  # texture / 30 is the on-screen bird, so a 30px drawing is 1:1
BIRD_PX = 30

# Monster draw height is textureHeight / 8, draw width is birdTextureWidth / 25.
MONSTER_SCALE = 8
MONSTER_W, MONSTER_H = 36, 40

CRATE_SCALE = 5
CRATE_PX = 48

SLINGSHOT_W, SLINGSHOT_H = 96, 160

BODY = (42, 104, 156, 255)
BODY_DARK = (22, 58, 96, 255)
BELLY = (255, 220, 160, 255)
BEAK = (226, 122, 48, 255)
WING = (96, 170, 204, 255)
EYE = (255, 248, 236, 255)
PUPIL = (28, 28, 36, 255)
CHEEK = (214, 112, 112, 255)


def scale_nearest(image, factor):
    return image.resize((image.width * factor, image.height * factor), Image.NEAREST)


def disc(pixels, cx, cy, radius, color, width, height):
    r2 = radius * radius
    for y in range(height):
        for x in range(width):
            if (x - cx) * (x - cx) + (y - cy) * (y - cy) <= r2:
                pixels[x, y] = color


def blit_disc(image, cx, cy, radius, color):
    disc(image.load(), cx, cy, radius, color, image.width, image.height)


def bird_frame(frame):
    image = Image.new("RGBA", (BIRD_PX, BIRD_PX), (0, 0, 0, 0))
    pixels = image.load()
    # Tail sits behind the body and stays put while the wing flaps.
    for offset in range(4):
        pixels[4 + offset // 2, 14 + offset] = BODY_DARK
        pixels[5 + offset // 2, 14 + offset] = BODY_DARK

    blit_disc(image, 16, 16, 10, BODY_DARK)
    blit_disc(image, 16, 16, 8, BODY)
    blit_disc(image, 17, 18, 4, BELLY)

    # Eight wing poses. The wing is a short row of pixels pivoting on the body.
    lifts = (7, 5, 3, 1, 0, 2, 4, 6)
    lift = lifts[frame]
    for step in range(7):
        x = 11 - step
        y = 17 - int(lift * step / 6)
        if 0 <= x < BIRD_PX and 0 <= y < BIRD_PX:
            pixels[x, y] = WING
            if y + 1 < BIRD_PX:
                pixels[x, y + 1] = WING_EDGE if step % 2 == 0 else WING

    pixels[22, 14] = BEAK
    pixels[23, 14] = BEAK
    pixels[24, 15] = BEAK
    pixels[23, 15] = BEAK
    pixels[22, 15] = BEAK
    pixels[23, 16] = BEAK

    for dx in range(3):
        for dy in range(3):
            pixels[19 + dx, 11 + dy] = EYE
    pixels[21, 12] = PUPIL
    pixels[21, 13] = PUPIL
    pixels[14, 17] = CHEEK
    pixels[15, 17] = CHEEK
    return image


WING_EDGE = (64, 130, 168, 255)


def monster_frame(blink):
    image = Image.new("RGBA", (MONSTER_W, MONSTER_H), (0, 0, 0, 0))
    pixels = image.load()
    shell = (92, 64, 130, 255)
    shell_dark = (58, 38, 86, 255)
    spot = (186, 150, 86, 255)
    # Rounded body. Taller than it is wide so the forced 36×40 draw stays even.
    for y in range(10, 36):
        for x in range(6, 30):
            pixels[x, y] = shell
    for y in range(12, 34):
        for x in range(4, 32):
            pixels[x, y] = shell
    for x in range(8, 28):
        pixels[x, 9] = shell_dark
        pixels[x, 36] = shell_dark
    # Feet
    for x in range(8, 14):
        pixels[x, 37] = shell_dark
        pixels[x, 38] = shell_dark
    for x in range(22, 28):
        pixels[x, 37] = shell_dark
        pixels[x, 38] = shell_dark
    # Antennae. The second frame leans them inward.
    lean = 1 if blink else 0
    for i in range(8):
        pixels[12 - i // 3 + lean, 9 - i] = spot
        pixels[23 + i // 3 - lean, 9 - i] = spot
    pixels[10 + lean, 1] = (230, 200, 120, 255)
    pixels[25 - lean, 1] = (230, 200, 120, 255)
    if blink:
        for x in range(10, 16):
            pixels[x, 20] = PUPIL
        for x in range(20, 26):
            pixels[x, 20] = PUPIL
    else:
        for dx in range(4):
            for dy in range(4):
                pixels[11 + dx, 18 + dy] = EYE
                pixels[21 + dx, 18 + dy] = EYE
        pixels[13, 19] = PUPIL
        pixels[14, 20] = PUPIL
        pixels[23, 19] = PUPIL
        pixels[24, 20] = PUPIL
    # A small notch of a mouth, not a pig snout.
    pixels[16, 27] = shell_dark
    pixels[17, 28] = shell_dark
    pixels[18, 28] = shell_dark
    pixels[19, 27] = shell_dark
    return image


def crate_image():
    image = Image.new("RGBA", (CRATE_PX, CRATE_PX), (0, 0, 0, 0))
    pixels = image.load()
    board = (176, 122, 64, 255)
    board_dark = (122, 78, 36, 255)
    edge = (78, 48, 24, 255)
    for y in range(CRATE_PX):
        for x in range(CRATE_PX):
            pixels[x, y] = board
    for i in range(CRATE_PX):
        pixels[i, 0] = edge
        pixels[i, CRATE_PX - 1] = edge
        pixels[0, i] = edge
        pixels[CRATE_PX - 1, i] = edge
        pixels[i, i] = board_dark
        pixels[i, CRATE_PX - 1 - i] = board_dark
        if i % 8 == 0:
            pixels[i, 1] = board_dark
            pixels[1, i] = board_dark
    # A second plank line so the box reads as wood rather than a flat square.
    for x in range(2, CRATE_PX - 2):
        pixels[x, CRATE_PX // 2] = board_dark
    return image


def slingshot_image():
    image = Image.new("RGBA", (SLINGSHOT_W, SLINGSHOT_H), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    wood = (122, 78, 40, 255)
    wood_dark = (74, 46, 24, 255)
    band = (70, 74, 82, 255)
    # Handle and two forks. Height is 160 because Egyir uses height * 0.7 as the anchor.
    draw.rounded_rectangle((40, 70, 56, 154), radius=6, fill=wood, outline=wood_dark)
    draw.polygon([(44, 78), (18, 18), (30, 12), (52, 62)], fill=wood)
    draw.polygon([(52, 78), (78, 18), (66, 12), (44, 62)], fill=wood)
    draw.line([(24, 22), (48, 36), (72, 22)], fill=band, width=3)
    draw.ellipse((44, 30, 52, 38), fill=(210, 196, 170, 255))
    return image


def white_circle():
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    draw.ellipse((2, 2, 30, 30), fill=(255, 255, 255, 230))
    return image


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def background_image():
    image = Image.new("RGB", (BG_W, BG_H), (126, 196, 224))
    draw = ImageDraw.Draw(image)
    horizon = BG_H - int(75 / WINDOW_H * BG_H)
    sky_top = (118, 190, 220)
    sky_horizon = (255, 206, 156)
    for y in range(horizon):
        color = lerp(sky_top, sky_horizon, y / max(1, horizon - 1))
        draw.line([(0, y), (BG_W, y)], fill=color)
    ground_top = (168, 132, 78)
    ground_bottom = (122, 86, 48)
    for y in range(horizon, BG_H):
        t = (y - horizon) / max(1, BG_H - horizon - 1)
        draw.line([(0, y), (BG_W, y)], fill=lerp(ground_top, ground_bottom, t))

    # Sun and two clouds, high in the sky.
    draw.ellipse((BG_W - 520, 80, BG_W - 280, 320), fill=(255, 214, 110))
    draw.ellipse((180, 140, 460, 280), fill=(255, 255, 255))
    draw.ellipse((300, 100, 560, 250), fill=(255, 255, 255))
    draw.ellipse((1500, 160, 1860, 320), fill=(248, 252, 255))

    # Hills sitting on the horizon.
    draw.ellipse((-200, horizon - 280, 1200, horizon + 220), fill=(86, 140, 78))
    draw.ellipse((700, horizon - 220, 2000, horizon + 260), fill=(68, 118, 72))
    draw.ellipse((1600, horizon - 180, 3000, horizon + 240), fill=(96, 148, 82))
    # Re-cover the ground so the hills do not spill below the floor line.
    for y in range(horizon, BG_H):
        t = (y - horizon) / max(1, BG_H - horizon - 1)
        draw.line([(0, y), (BG_W, y)], fill=lerp(ground_top, ground_bottom, t))
    draw.line([(0, horizon), (BG_W, horizon)], fill=(92, 64, 36), width=6)

    # Painted fork at the anchor Egyir computes: (128, 50 + slingshotHeight * 0.7).
    # The slingshot sprite itself is loaded and not drawn; this mark shows the pocket.
    anchor_x = 128 / BACKGROUND_SCALE
    anchor_y_from_bottom = (50 + SLINGSHOT_H * 0.7) / BACKGROUND_SCALE
    anchor_y = BG_H - anchor_y_from_bottom
    fork = slingshot_image().resize((int(SLINGSHOT_W / BACKGROUND_SCALE), int(SLINGSHOT_H / BACKGROUND_SCALE)), Image.NEAREST)
    # Place the pocket (near the top of the sprite) on the anchor.
    paste_x = int(anchor_x - fork.width / 2)
    paste_y = int(anchor_y - fork.height * 0.18)
    image.paste(fork, (paste_x, paste_y), fork)
    return image


def icon_image(size):
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    margin = max(1, size // 16)
    draw.ellipse((margin, margin, size - margin, size - margin), fill=BODY, outline=BODY_DARK)
    eye = max(2, size // 6)
    draw.ellipse((size * 0.52, size * 0.28, size * 0.52 + eye, size * 0.28 + eye), fill=EYE)
    pupil = max(1, eye // 2)
    draw.ellipse((size * 0.52 + eye - pupil, size * 0.28 + eye // 3, size * 0.52 + eye, size * 0.28 + eye // 3 + pupil), fill=PUPIL)
    draw.polygon(
        [(size * 0.78, size * 0.48), (size * 0.96, size * 0.56), (size * 0.78, size * 0.64)],
        fill=BEAK,
    )
    return image


def save_bird_set(directory, transform):
    directory.mkdir(parents=True, exist_ok=True)
    for frame in range(8):
        image = scale_nearest(transform(bird_frame(frame)), BIRD_SCALE)
        image.save(directory / f"frame-{frame + 1}.png")


def main():
    ASSETS.mkdir(parents=True, exist_ok=True)
    ICONS.mkdir(parents=True, exist_ok=True)

    save_bird_set(ASSETS, lambda image: image)
    save_bird_set(ASSETS / "AngryBirdsLeft", lambda image: image.transpose(Image.FLIP_LEFT_RIGHT))
    save_bird_set(ASSETS / "AngryBirdsUp", lambda image: image.transpose(Image.ROTATE_90))
    save_bird_set(ASSETS / "AngryBirdsDown", lambda image: image.transpose(Image.ROTATE_270))

    scale_nearest(monster_frame(False), MONSTER_SCALE).save(ASSETS / "monster-1.png")
    scale_nearest(monster_frame(True), MONSTER_SCALE).save(ASSETS / "monster-2.png")
    scale_nearest(crate_image(), CRATE_SCALE).save(ASSETS / "crates.png")
    slingshot_image().save(ASSETS / "slingshot.png")
    white_circle().save(ASSETS / "white-circle.png")
    background_image().save(ASSETS / "Full-Background.png", optimize=True)

    for size in (16, 32, 64, 128):
        icon_image(size).save(ICONS / f"egyir{size}.png")

    print(f"background {BG_W}x{BG_H}")
    print(f"wrote placeholders under {ASSETS}")


if __name__ == "__main__":
    main()
