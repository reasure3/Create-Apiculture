"""Measure visible RGB colors, luma and margins of a PNG or a texture in a JAR."""

import argparse
from collections import Counter
import json
from pathlib import Path
import re
from zipfile import BadZipFile, ZipFile

from PIL import Image


def texture_parser(description: str) -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description=description)
    parser.add_argument("source", help="PNG path or, with --jar, an ID such as minecraft:block/oak_planks")
    parser.add_argument("--jar", type=Path, help="read the texture from this JAR in memory")
    parser.add_argument("--sheet", action="store_true", help="split a vertical strip into 16x16 frames")
    parser.add_argument("--json", action="store_true", help="print JSON instead of text")
    return parser


def load_texture(parser, args) -> Image.Image:
    def decode(stream):
        with Image.open(stream, formats=["PNG"]) as image:
            if image.n_frames != 1:
                raise ValueError("expected a static PNG or a vertical strip, not an APNG")
            return image.convert("RGBA")

    try:
        if not args.jar:
            with Path(args.source).open("rb") as stream:
                return decode(stream)
        match = re.fullmatch(r"([a-z0-9_.-]+):([a-z0-9_./-]+)", args.source)
        if not match or any(part in ("", ".", "..") for part in match[2].split("/")):
            raise ValueError("expected a texture ID such as minecraft:block/oak_planks")
        with ZipFile(args.jar) as jar:
            with jar.open(f"assets/{match[1]}/textures/{match[2]}.png") as stream:
                return decode(stream)
    except (OSError, ValueError, SyntaxError, KeyError, RuntimeError, BadZipFile,
            Image.DecompressionBombError) as error:
        parser.error(str(error))


def frames(image: Image.Image, sheet: bool):
    if not sheet:
        yield image
        return
    if image.width != 16 or image.height % 16:
        raise ValueError("a sheet must be 16 pixels wide and a multiple of 16 pixels high")
    for y in range(0, image.height, 16):
        yield image.crop((0, y, 16, y + 16))


def rectangle(value: str) -> tuple[int, int, int, int]:
    try:
        x1, y1, x2, y2 = map(int, value.split(","))
    except ValueError:
        raise argparse.ArgumentTypeError("expected x1,y1,x2,y2") from None
    if not (0 <= x1 <= x2 and 0 <= y1 <= y2):
        raise argparse.ArgumentTypeError("expected 0 <= x1 <= x2 and 0 <= y1 <= y2")
    return x1, y1, x2, y2


def analyze(image: Image.Image) -> dict:
    alpha = image.getchannel("A")
    counts = alpha.histogram()
    box = alpha.getbbox()
    margins = None
    width = height = 0
    if box:
        x, y, right, bottom = box
        margins = dict(left=x, top=y, right=image.width - right, bottom=image.height - bottom)
        width, height = right - x, bottom - y

    colors = Counter()
    for y in range(image.height):
        for x in range(image.width):
            r, g, b, a = image.getpixel((x, y))
            if a:
                colors[r, g, b] += 1
    palette = [
        {"rgb": f"#{r:02X}{g:02X}{b:02X}", "count": count,
         "luma": round(0.2126 * r + 0.7152 * g + 0.0722 * b, 2)}
        for (r, g, b), count in colors.most_common()
    ]
    return dict(opaque=counts[255], translucent=sum(counts[1:255]), transparent=counts[0],
                visible_width=width, visible_height=height, margins=margins,
                color_count=len(colors), palette=palette)


def main() -> int:
    parser = texture_parser(__doc__)
    parser.add_argument("--region", type=rectangle, metavar="x1,y1,x2,y2",
                        help="measure an inclusive region in each frame, in source pixels")
    args = parser.parse_args()
    image = load_texture(parser, args)
    if not args.sheet and image.width == 16 and image.height > 16 and image.height % 16 == 0:
        parser.error("use --sheet to analyze a vertical strip of 16x16 frames")
    try:
        reports = []
        for frame in frames(image, args.sheet):
            if args.region:
                x1, y1, x2, y2 = args.region
                if x2 >= frame.width or y2 >= frame.height:
                    parser.error("--region extends beyond the frame")
                frame = frame.crop((x1, y1, x2 + 1, y2 + 1))
            reports.append(analyze(frame))
    except ValueError as error:
        parser.error(str(error))
    if args.json:
        report = dict(width=image.width, height=image.height, frames=reports)
        if args.region:
            report["region"] = args.region
        print(json.dumps(report))
    else:
        print(f"{image.width}x{image.height}  frames={len(reports)}  margins=L,T,R,B  palette=RGB:count:Y'")
        if args.region:
            print(f"region={args.region}  margins relative to region")
        for i, frame in enumerate(reports):
            margins = tuple(frame["margins"].values()) if frame["margins"] else "empty"
            print(f"[{i}] opaque={frame['opaque']} translucent={frame['translucent']} "
                  f"transparent={frame['transparent']} visible={frame['visible_width']}x{frame['visible_height']} "
                  f"margins={margins} colors={frame['color_count']}")
            print(" ".join(f"{c['rgb']}:{c['count']}:{c['luma']}" for c in frame["palette"]))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
