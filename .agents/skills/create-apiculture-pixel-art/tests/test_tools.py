"""Run with python -B tests/test_tools.py. Uses generated fixtures only."""

import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from zipfile import ZipFile

from PIL import Image


SCRIPTS = Path(__file__).resolve().parents[1] / "scripts"


class ToolTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)

    def cli(self, script, *args, code=0):
        result = subprocess.run(
            [sys.executable, "-B", SCRIPTS / (script + ".py"), *args],
            cwd=self.root, capture_output=True, text=True, timeout=30,
        )
        self.assertEqual(result.returncode, code, result.stdout + result.stderr)
        self.assertNotIn("Traceback", result.stderr)
        if "--json" in args and code != 2:
            return json.loads(result.stdout)

    def test_jar_frames(self):
        sheet = Image.new("RGB", (16, 32), "blue")
        sheet.paste("red", (0, 0, 16, 16))
        sheet.save(self.root / "strip.png")
        with ZipFile(self.root / "pack.jar", "w") as jar:
            jar.write(self.root / "strip.png", "assets/test/textures/block/strip.png")
        report = self.cli("analyze_palette", "test:block/strip", "--jar", "pack.jar", "--sheet", "--json")
        self.assertEqual([f["palette"][0]["rgb"] for f in report["frames"]], ["#FF0000", "#0000FF"])
        self.cli("validate_texture", "strip.png", code=1)
        self.cli("validate_texture", "strip.png", "--sheet")
        self.cli("analyze_palette", "test:block/missing", "--jar", "pack.jar", code=2)

    def test_palette_region_in_atlas_and_frames(self):
        atlas = Image.new("RGB", (32, 32), "blue")
        atlas.paste("red", (22, 22, 32, 32))
        atlas.save(self.root / "atlas.png")
        report = self.cli("analyze_palette", "atlas.png", "--region", "22,22,31,31", "--json")
        self.assertEqual(report["region"], [22, 22, 31, 31])
        self.assertEqual(report["frames"][0]["opaque"], 100)
        self.assertEqual(report["frames"][0]["color_count"], 1)
        atlas.crop((16, 0, 32, 32)).save(self.root / "strip.png")
        result = self.cli("analyze_palette", "strip.png", "--sheet", "--region", "6,6,15,15", "--json")
        self.assertEqual([f["palette"][0]["rgb"] for f in result["frames"]], ["#0000FF", "#FF0000"])
        self.cli("analyze_palette", "strip.png", "--sheet", "--region", "6,6,15,16", code=2)

    def test_animation_timeline(self):
        Image.new("RGB", (16, 64), "red").save(self.root / "strip.png")
        meta = self.root / "strip.png.mcmeta"
        args = ["validate_texture", "strip.png", "--mcmeta", "--json"]
        self.cli(*args, code=2)
        meta.write_text('{"animation":{"frametime":4}}')
        self.assertEqual(self.cli(*args)["animation"], dict(order=[0, 1, 2, 3], ticks=[4] * 4,
                                                          cycle_ticks=16, interpolate=False))
        meta.write_text('{"animation":{"frames":[0,{"index":2,"time":4},0],"interpolate":true}}')
        self.assertEqual(self.cli(*args)["animation"], dict(order=[0, 2, 0], ticks=[1, 4, 1],
                                                          cycle_ticks=6, interpolate=True))
        for invalid in ({"frames": [4]}, {"frames": [True]}, {"frames": [{"index": 1, "time": 0}]},
                        {"frametime": -1}, {"interpolate": "false"}, {"width": 32}):
            meta.write_text(json.dumps({"animation": invalid}))
            self.assertTrue(self.cli(*args, code=1)["errors"])

    def test_item_alpha_and_margin(self):
        item = Image.new("RGBA", (16, 16), (0, 255, 0, 0))
        item.paste("red", (1, 2, 15, 14))
        item.save(self.root / "item.png")
        report = self.cli("analyze_palette", "item.png", "--json")["frames"][0]
        self.assertEqual(report["color_count"], 1)
        self.assertEqual(report["margins"], dict(left=1, top=2, right=1, bottom=2))
        self.cli("validate_texture", "item.png")
        self.cli("validate_texture", "item.png", "--kind", "item")
        self.cli("validate_texture", "item.png", "--kind", "item", "--min-margin", "2", code=1)
        item.putpixel((5, 5), (255, 0, 0, 100))
        item.save(self.root / "partial.png")
        self.cli("validate_texture", "partial.png", "--kind", "overlay", code=1)
        self.cli("validate_texture", "partial.png", "--kind", "overlay", "--allow-alpha")
        self.cli("render_preview", "item.png", "--kind", "item", "-o", "slot.png")

    def test_cutout_and_edge_pixels(self):
        image = Image.new("RGBA", (16, 16))
        image.save(self.root / "empty.png")
        self.cli("validate_texture", "empty.png", code=1)
        for x in range(16):
            image.putpixel((x, 15 - x), (255, 255, 255, 255))
        image.save(self.root / "diagonal.png")
        for kind in ("block", "item"):
            report = self.cli("validate_texture", "diagonal.png", "--kind", kind, "--json")
            self.assertEqual(report["warnings"], [])
        self.cli("validate_texture", "diagonal.png", "--kind", "item", "--min-margin", "1", code=1)

    def test_color_limit(self):
        block = Image.new("L", (16, 16))
        block.putdata([i % 15 for i in range(256)])
        block.save(self.root / "block.png")
        self.assertTrue(self.cli("validate_texture", "block.png", "--json")["warnings"])
        self.cli("validate_texture", "block.png", "--max-colors", "14", code=1)

    def test_state_mask_and_overwrite_protection(self):
        before = Image.new("RGBA", (16, 16))
        before.save(self.root / "before.png")
        before.putpixel((1, 1), (255, 0, 0, 0))
        before.putpixel((10, 12), (0, 0, 0, 255))
        before.save(self.root / "after.png")
        pair = ["before.png", "after.png", "--require-change", "--json"]
        ok = self.cli("compare_states", *pair, "--allow", "5,11,10,12")
        self.assertEqual(ok["changed"], [[10, 12]])
        failed = self.cli("compare_states", *pair, "--allow", "5,11,9,12", "--diff", "diff.png", code=1)
        self.assertEqual(failed["violations"], [[10, 12]])
        self.cli("compare_states", *pair, "--diff", "after.png", code=2)
        self.cli("compare_states", "after.png", "after.png", "--require-change", code=1)

    def test_jar_border_checks_position_even_with_the_same_palette(self):
        tile = Image.new("RGB", (16, 16), "black")
        tile.putpixel((0, 0), (255, 255, 255))
        draft = self.root / "draft.png"
        tile.save(draft)
        with ZipFile(self.root / "pack.jar", "w") as jar:
            jar.write(draft, "assets/test/textures/block/frame.png")
        pair = ["test:block/frame", "draft.png", "--jar", "pack.jar", "--json"]
        self.cli("compare_states", *pair)
        tile.paste("blue", (2, 2, 14, 14))
        tile.save(draft)
        self.cli("compare_states", *pair, code=1)
        allowed = ["--allow", "2,2,13,13"]
        self.assertEqual(self.cli("compare_states", *pair, *allowed)["changed_count"], 144)
        tile.putpixel((0, 0), (0, 0, 0))
        tile.putpixel((1, 0), (255, 255, 255))
        tile.save(draft)
        error = self.cli("compare_states", *pair, *allowed, code=1)
        self.assertEqual(error["violations"], [[0, 0], [1, 0]])

    def test_approved_stack_order_and_identity(self):
        Image.new("RGB", (16, 16), "red").save(self.root / "base.png")
        trim = Image.new("RGBA", (16, 16))
        trim.paste("blue", (0, 0, 16, 2))
        trim.save(self.root / "trim.png")
        glint = Image.new("RGBA", (16, 16))
        glint.putpixel((1, 1), (255, 255, 255, 255))
        glint.save(self.root / "glint.png")
        face = Image.new("RGB", (16, 16), "red")
        face.paste("blue", (0, 0, 16, 2))
        face.putpixel((1, 1), (255, 255, 255))
        face.save(self.root / "face.png")
        pair = ["compare_states", "base.png", "face.png", "--json"]
        self.cli(*pair, "--identical", code=1)
        self.cli(*pair, "--identical", "--allow", "0,0,1,1", code=2)
        stack = ["--layer", "trim.png", "--layer", "glint.png"]
        self.assertEqual(self.cli(*pair, *stack, "--identical")["changed_count"], 0)
        wrong = self.cli(*pair, "--layer", "glint.png", "--layer", "trim.png", code=1)
        self.assertEqual(wrong["violations"], [[1, 1]])
        face.putpixel((7, 8), (10, 20, 30))
        face.save(self.root / "face.png")
        self.assertEqual(self.cli(*pair, *stack, code=1)["violations"], [[7, 8]])

    def test_sheet_masks_and_unchanged_frames(self):
        Image.new("RGB", (16, 16), "red").save(self.root / "off.png")
        strip = Image.new("RGB", (16, 64), "red")
        strip.putpixel((10, 53), (0, 0, 255))
        strip.save(self.root / "on.png")
        pair = ["compare_states", "off.png", "on.png", "--json"]
        self.cli(*pair, code=2)
        allowed = ["--sheet", "--allow", "5,3,10,5"]
        self.assertEqual(self.cli(*pair, *allowed)["changed"], [[3, 10, 5]])
        same = self.cli(*pair, *allowed, "--require-change", code=1)
        self.assertEqual(same["unchanged_frames"], [0, 1, 2])
        strip.putpixel((11, 53), (0, 0, 255))
        strip.save(self.root / "other.png")
        result = self.cli("compare_states", "on.png", "other.png", *allowed,
                          "--diff", "diff.png", "--json", code=1)
        self.assertEqual(result["violations"], [[3, 11, 5]])
        with Image.open(self.root / "diff.png") as diff:
            self.assertEqual(diff.size, (16, 64))
            self.assertEqual(diff.getpixel((11, 53)), (235, 50, 60, 255))
        strip.crop((0, 0, 16, 32)).save(self.root / "two.png")
        self.cli("compare_states", "on.png", "two.png", "--sheet", code=2)
        self.cli(*pair, "--sheet", "--allow", "0,0,16,16", code=2)

    def test_tile_wall_has_no_gaps_or_mirroring(self):
        tile = Image.new("RGB", (16, 16), "red")
        tile.putpixel((0, 0), (0, 0, 255))
        tile.save(self.root / "tile.png")
        opts = ["--kind", "tile", "--scale", "4", "-o", "proof.png"]
        self.cli("render_preview", "tile.png", "tile.png", *opts, code=2)
        self.cli("render_preview", "tile.png", *opts)
        with Image.open(self.root / "proof.png") as proof:
            for x in range(3):
                for y in range(3):
                    left, top = 8 + 64 * x, 60 + 64 * y
                    self.assertEqual(proof.getpixel((left, top))[:3], (0, 0, 255))
                    self.assertEqual(proof.getpixel((left + 63, top + 63))[:3], (255, 0, 0))
            self.assertEqual(len(set(proof.getpixel((216, 60))[:3])), 1)

    def test_views_and_order(self):
        for name, color in (("a", "red"), ("b", "blue")):
            folder = self.root / name
            folder.mkdir()
            for face in ("front", "back", "side", "top", "bottom", "surface"):
                Image.new("RGB", (16, 16), color).save(folder / (face + ".png"))
        for kind in ("block", "basin"):
            opts = ["--filled"] if kind == "basin" else []
            target = kind + ".png"
            self.cli("render_preview", "a", "b", "--kind", kind, *opts, "--scale", "4", "-o", target)
            with Image.open(self.root / target) as proof:
                # Sample the lower left front strip, one texel inside each block.
                self.assertEqual([proof.getpixel((12 + i * 64, proof.height - 14))[:3] for i in range(4)],
                                 [(255, 0, 0), (0, 0, 255)] * 2)
            self.cli("render_preview", "a", "-o", target, code=2)
        self.cli("render_preview", "a", "--kind", "basin", "-o", "dry.png")
        self.cli("render_preview", "missing", "-o", "missing.png", code=2)


if __name__ == "__main__":
    unittest.main()
