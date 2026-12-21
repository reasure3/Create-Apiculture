"""Check 16×16 states or frame strips against a PNG, a stack of layers or a JAR texture."""

import argparse
import json
from pathlib import Path

from PIL import Image

from analyze_palette import load_texture, rectangle


def state_rect(value: str) -> tuple[int, int, int, int]:
    box = rectangle(value)
    if max(box) >= 16:
        raise argparse.ArgumentTypeError("state coordinates must be between 0 and 15")
    return box


def check_size(image, name, sheet):
    if image.width != 16 or image.height % 16 or (not sheet and image.height != 16):
        expected = "16x16 frames in one column" if sheet else "a single 16x16 PNG frame"
        raise ValueError(f"{name} must contain {expected}")


def load_state(path: Path, sheet=False) -> Image.Image:
    with Image.open(path, formats=["PNG"]) as image:
        if image.n_frames != 1:
            raise ValueError(f"{path} must be a static PNG or strip")
        check_size(image, path, sheet)
        return image.convert("RGBA")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", metavar="before", help="baseline PNG or texture ID with --jar")
    parser.add_argument("after", type=Path)
    parser.add_argument("--jar", type=Path, help="read the baseline texture ID from this JAR in memory")
    parser.add_argument("--layer", type=Path, action="append", default=[],
                        help="composite a static PNG onto the baseline in memory, repeat in drawing order")
    parser.add_argument("--sheet", action="store_true",
                        help="pair vertical 16x16 frames by index, repeating a single frame if needed")
    parser.add_argument("--allow", type=state_rect, action="append", metavar="x1,y1,x2,y2",
                        help="inclusive rectangle from (0,0), repeatable (default all, none with --jar or --layer)")
    parser.add_argument("--identical", action="store_true", help="fail on any visible change")
    parser.add_argument("--require-change", action="store_true", help="require a visible change in each pair")
    parser.add_argument("--json", action="store_true", help="print JSON instead of text")
    parser.add_argument("--diff", type=Path, help="new PNG path (green allowed, red violation, transparent unchanged)")
    args = parser.parse_args()
    if args.diff and args.diff.suffix.lower() != ".png":
        parser.error("--diff must be a new .png file")
    if args.identical and (args.allow or args.require_change):
        parser.error("--identical cannot be combined with --allow or --require-change")
    allowed = args.allow or ([] if args.jar or args.identical or args.layer else [(0, 0, 15, 15)])
    changed, violations, unchanged_frames = [], [], []
    try:
        before = load_texture(parser, args)
        check_size(before, args.source, args.sheet)
        after = load_state(args.after, args.sheet)
        if before.height != after.height and min(before.height, after.height) != 16:
            parser.error("expected equal frame counts or one static frame")
        for path in args.layer:
            layer = load_state(path)
            for offset in range(0, before.height, 16):
                before.alpha_composite(layer, (0, offset))
        height = max(before.height, after.height)
        diff = Image.new("RGBA", (16, height)) if args.diff else None
        for i in range(height // 16):
            count = len(changed)
            for y in range(16):
                row = i * 16 + y
                for x in range(16):
                    old = before.getpixel((x, row % before.height))
                    new = after.getpixel((x, row % after.height))
                    if old == new or old[3] == new[3] == 0:
                        continue
                    point = (i, x, y) if args.sheet else (x, y)
                    changed.append(point)
                    ok = any(x1 <= x <= x2 and y1 <= y <= y2 for x1, y1, x2, y2 in allowed)
                    if not ok:
                        violations.append(point)
                    if diff is not None:
                        diff.putpixel((x, row), (32, 190, 100, 255) if ok else (235, 50, 60, 255))
            if len(changed) == count:
                unchanged_frames.append(i)
        if args.diff:
            with args.diff.open("xb") as output:
                diff.save(output, format="PNG")
    except (OSError, ValueError, SyntaxError, Image.DecompressionBombError) as error:
        parser.error(str(error))

    errors = []
    if violations:
        errors.append("changes outside allowed rectangles")
    if args.require_change and unchanged_frames:
        errors.append(f"no visible change in frames {unchanged_frames}")
    status = "FAIL" if errors else "PASS"
    if args.json:
        print(json.dumps({
            "status": status, "errors": errors, "allowed": allowed,
            "frame_count": height // 16, "unchanged_frames": unchanged_frames,
            "changed_count": len(changed), "changed": changed,
            "violation_count": len(violations), "violations": violations,
        }))
    else:
        print(f"{status}  frames={height // 16}  changed={len(changed)}  violations={len(violations)}")
        for error in errors:
            print(error)
        if violations:
            axes = "frame,x,y" if args.sheet else "x,y"
            print(f"Outside ({axes}):", " ".join(map(str, violations)))
    return int(bool(errors))


if __name__ == "__main__":
    raise SystemExit(main())
