"""Render a PNG proof of a cube, open basin, item or repeating 16px tile."""

import argparse
from pathlib import Path

from PIL import Image, ImageDraw, ImageOps

from compare_states import load_state


def faces(folder, basin):
    result = {}
    for name in ("front", "right", "back", "left", "top", "bottom"):
        path = folder / f"{name}.png"
        if name in ("left", "right") and not path.exists():
            path = folder / "side.png"
        result[name] = load_state(path)
    if basin:
        result["surface"] = load_state(folder / "surface.png")
        for name in ("front", "right", "back", "left"):
            result[name] = result[name].crop((0, 0, 16, 8))
    return result


def iso(textures, scale, basin, filled, below=False):
    """Project one world unit per texel. Rear view looks up at the opposite corner."""
    height = 8 if basin else 16
    out = Image.new("RGBA", (32 * scale, (16 + height) * scale))

    def face(tile, origin, axis, brightness=1.0):
        # Orthographic projection: X along down-right, Z along down-left, Y up.
        x, y, z = origin
        sx = (16 + x - z) * scale
        sy = (height - y + (x + z) / 2) * scale
        a, b, c, d = {"top": (1, -1, .5, .5), "front": (1, 0, .5, 1),
                      "right": (1, 0, -.5, 1)}[axis]
        det = (a * d - b * c) * scale
        inverse = (d / det, -b / det, (b * sy - d * sx) / det,
                   -c / det, a / det, (c * sx - a * sy) / det)
        if brightness != 1.0:
            lut = [round(v * brightness) for v in range(256)]
            tile = tile.point(lut * 3 + list(range(256)))
        out.alpha_composite(tile.transform(out.size, Image.Transform.AFFINE, inverse,
                                           resample=Image.Resampling.NEAREST))

    if below:
        # Flip the vertical axis during drawing and restore it in the final image.
        face(ImageOps.mirror(textures["bottom"]), (0, height, 0), "top", .65)
        front, right = map(ImageOps.flip, (textures["back"], textures["left"]))
    else:
        front, right = textures["front"], textures["right"]
        top = textures["top"]
        if not basin:
            face(top, (0, height, 0), "top")
        else:
            level = 6 if filled else 3
            face(textures["surface"].crop((2, 2, 14, 14)), (2, level, 2), "top")
            face(textures["back"].crop((2, 0, 14, 8 - level)), (2, 8, 2), "front", .74)
            face(textures["left"].crop((2, 0, 14, 8 - level)), (2, 8, 14), "right", .63)
            for x in (4, 10):
                face(top.crop((x, 2, x + 2, 14)), (x, 7, 2), "top")
                edge = top.crop((x + 1, 2, x + 2, 14)).transpose(Image.Transpose.ROTATE_90)
                face(ImageOps.mirror(edge), (x + 2, 7, 14), "right", .72)
            for u, v, end_u, end_v in ((0, 0, 16, 2), (0, 2, 2, 14),
                                       (14, 2, 16, 14), (0, 14, 16, 16)):
                face(top.crop((u, v, end_u, end_v)), (u, 8, v), "top")
    face(front, (0, height, 16), "front", .91)
    face(right, (16, height, 16), "right", .73)
    return ImageOps.flip(out) if below else out


def enlarge(image, scale):
    return image.resize((image.width * scale, image.height * scale), Image.Resampling.NEAREST)


def gray(image):
    result = ImageOps.grayscale(image).convert("RGBA")
    result.putalpha(image.getchannel("A"))
    return result


def board(width, height):
    return Image.new("RGBA", (width, height), "#252830")


def label(sheet, xy, text):
    ImageDraw.Draw(sheet).text(xy, text, fill="#edf0f3")


def block_sheet(folders, scale, basin, filled):
    models = [faces(folder, basin) for folder in folders]
    first = models[0]
    side = first["front"].height
    s = scale
    pad = 2 * s
    row_y = 32 + (36 + side) * s
    sheet = board(136 * s, row_y + 26 + (side + 2) * s)
    for below, caption, x in ((False, "FRONT / RIGHT / TOP", pad),
                              (True, "BACK / LEFT / BOTTOM", 36 * s)):
        label(sheet, (x, 7), caption)
        sheet.alpha_composite(iso(first, s, basin, filled, below), (x, 24 + 8 * s))
    label(sheet, (70 * s, 7), "UV   /   LEFT   FRONT   RIGHT   BACK")
    # Fold-out net. The bottom edge of top.png meets the top edge of front.png.
    for name, x, y in (("top", 16, 0), ("left", 0, 16), ("front", 16, 16),
                       ("right", 32, 16), ("back", 48, 16), ("bottom", 16, 16 + side)):
        sheet.alpha_composite(enlarge(first[name], s), ((70 + x) * s, 24 + y * s))

    row = Image.new("RGBA", (64, side))
    for i in range(4):
        row.alpha_composite(models[i % len(models)]["front"], (16 * i, 0))
    for x, image, title in ((pad, row, "FRONT"), (70 * s, gray(row), "GRAYSCALE")):
        label(sheet, (x, row_y), title + "   /   1x")
        sheet.alpha_composite(image, (x + 100, row_y))
        sheet.alpha_composite(enlarge(image, s), (x, row_y + 24))
    return sheet


def tile_sheet(path, scale):
    tile = load_state(path)
    wall = Image.new("RGBA", (48, 48))
    for y in range(0, 48, 16):
        for x in range(0, 48, 16):
            wall.paste(tile, (x, y))
    width = wall.width * scale
    sheet = board(2 * width + 24, width + 68)
    for x, image, title in ((8, wall, "TILE"), (16 + width, gray(wall), "GRAYSCALE")):
        label(sheet, (x, 24), title + "   /   1x")
        sheet.alpha_composite(image, (x + width - 48, 6))
        sheet.alpha_composite(enlarge(image, scale), (x, 60))
    return sheet


def item_sheet(paths, scale):
    width = max(104, 20 * scale)
    sheet = board(width * len(paths), 24 + 40 * scale)
    for idx, path in enumerate(paths):
        item = load_state(path)
        x = idx * width + width // 2
        label(sheet, (x - 45, 6), f"{idx + 1}   /   1x")
        sheet.alpha_composite(item, (x + 16, 4))
        for row, bg in enumerate(("#dcdcdc", "#37383d")):
            y = 24 + row * 20 * scale
            sheet.paste(bg, (idx * width, y, (idx + 1) * width, y + 20 * scale))
            sheet.alpha_composite(enlarge(item, scale), (x - 8 * scale, y + 2 * scale))
    return sheet


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("inputs", nargs="+", type=Path, help="1-4 face directories or item PNGs, or one tile PNG")
    parser.add_argument("--kind", choices=("block", "basin", "item", "tile"), default="block")
    parser.add_argument("--filled", action="store_true", help="raise the basin surface to Y=6")
    parser.add_argument("--scale", type=int, default=8, help="integer magnification, 4 to 16")
    parser.add_argument("-o", "--output", type=Path, required=True, help="new preview PNG")
    args = parser.parse_args()
    if len(args.inputs) > 4 or not 4 <= args.scale <= 16:
        parser.error("expected 1 to 4 inputs and a scale from 4 to 16")
    if args.filled and args.kind != "basin":
        parser.error("--filled requires --kind basin")
    if args.kind == "tile" and len(args.inputs) != 1:
        parser.error("--kind tile requires a single 16x16 PNG")
    if args.output.suffix.lower() != ".png":
        parser.error("output must be a new .png file")
    try:
        if args.kind == "item":
            preview = item_sheet(args.inputs, args.scale)
        elif args.kind == "tile":
            preview = tile_sheet(args.inputs[0], args.scale)
        else:
            preview = block_sheet(args.inputs, args.scale, args.kind == "basin", args.filled)
        with args.output.open("xb") as output:
            preview.save(output, "PNG")
    except (OSError, ValueError, SyntaxError, Image.DecompressionBombError) as error:
        parser.error(str(error))
    print(f"{args.output}  {preview.width}x{preview.height}")


if __name__ == "__main__":
    main()
