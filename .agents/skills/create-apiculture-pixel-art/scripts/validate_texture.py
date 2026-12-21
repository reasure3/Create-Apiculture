"""Validate 16x16 block, item or overlay textures, one frame at a time."""

import json
from pathlib import Path

from analyze_palette import analyze, frames, load_texture, texture_parser


def animation_report(path: Path, count: int) -> dict:
    """Read the timeline of a local Java Edition strip with 16x16 frames."""
    data = json.loads(path.read_text(encoding="utf-8-sig"))
    anim = data.get("animation") if isinstance(data, dict) else None
    if not isinstance(anim, dict):
        raise ValueError("expected an animation object")
    for key in ("width", "height"):
        if key in anim and (type(anim[key]) is not int or anim[key] != 16):
            raise ValueError("only 16x16 frames are supported")
    default = anim.get("frametime", 1)
    if type(default) is not int or default < 1:
        raise ValueError("frametime must be a positive integer")
    interpolate = anim.get("interpolate", False)
    if type(interpolate) is not bool:
        raise ValueError("interpolate must be a boolean")
    sequence = anim.get("frames", [])
    if not isinstance(sequence, list):
        raise ValueError("frames must be a list")
    order, ticks = [], []
    for i, entry in enumerate(sequence or range(count)):
        index, time = entry, default
        if isinstance(entry, dict):
            index, time = entry.get("index"), entry.get("time", default)
        if type(index) is not int or not 0 <= index < count:
            raise ValueError(f"frames[{i}] index must be an integer in 0..{count - 1}")
        if type(time) is not int or time < 1:
            raise ValueError(f"frames[{i}] time must be a positive integer")
        order.append(index)
        ticks.append(time)
    return dict(order=order, ticks=ticks, cycle_ticks=sum(ticks), interpolate=interpolate)


def main() -> int:
    parser = texture_parser(__doc__)
    parser.add_argument("--kind", choices=["block", "item", "overlay"], default="block")
    parser.add_argument("--max-colors", type=int, metavar="N", help="fail above N visible RGB colors (default warn above 14)")
    parser.add_argument("--min-margin", type=int, metavar="N", help="clear pixels on every edge (default item 1, others 0)")
    parser.add_argument("--allow-alpha", action="store_true", help="allow partially transparent pixels")
    parser.add_argument("--mcmeta", action="store_true",
                        help="also read the local .png.mcmeta timeline (implies --sheet)")
    args = parser.parse_args()
    if args.mcmeta and args.jar:
        parser.error("--mcmeta requires a local PNG")
    if args.mcmeta:
        args.sheet = True
    if args.max_colors is not None and args.max_colors < 1:
        parser.error("--max-colors must be positive")
    if args.min_margin is None:
        args.min_margin = 1 if args.kind == "item" else 0
    if args.min_margin < 0:
        parser.error("--min-margin must be nonnegative")

    image = load_texture(parser, args)
    errors, warnings = [], []
    animation = None
    limit = args.max_colors or 14
    if not args.sheet and image.size != (16, 16):
        errors.append("expected 16x16 pixels (use --sheet for a vertical strip)")
    else:
        try:
            for i, frame in enumerate(frames(image, args.sheet)):
                stats = analyze(frame)
                if not stats["color_count"]:
                    errors.append(f"[{i}] empty frame")
                    continue
                if args.kind == "block" and stats["transparent"]:
                    errors.append(f"[{i}] {stats['transparent']} fully transparent pixels in block")
                if not args.allow_alpha and stats["translucent"]:
                    errors.append(f"[{i}] {stats['translucent']} partially transparent pixels")
                if min(stats["margins"].values()) < args.min_margin:
                    errors.append(f"[{i}] expected at least {args.min_margin}px on every edge")
                if stats["color_count"] > limit:
                    issues = warnings if args.max_colors is None else errors
                    issues.append(f"[{i}] {stats['color_count']} visible colors exceed {limit}")
        except ValueError as error:
            errors.append(str(error))

    if args.mcmeta and image.width == 16 and image.height % 16 == 0:
        try:
            animation = animation_report(Path(args.source + ".mcmeta"), image.height // 16)
        except OSError as error:
            parser.error(str(error))
        except ValueError as error:
            errors.append(f"mcmeta: {error}")

    status = "FAIL" if errors else "PASS"
    if args.json:
        report = dict(status=status, kind=args.kind, width=image.width, height=image.height,
                      errors=errors, warnings=warnings)
        if animation:
            report["animation"] = animation
        print(json.dumps(report))
    else:
        print(f"{status}  {args.kind}  {image.width}x{image.height}")
        if animation:
            print(f"order={animation['order']} ticks={animation['ticks']} "
                  f"cycle_ticks={animation['cycle_ticks']} interpolate={animation['interpolate']}")
        for warning in warnings:
            print("WARN", warning)
        for error in errors:
            print("ERROR", error)
    return int(bool(errors))


if __name__ == "__main__":
    raise SystemExit(main())
