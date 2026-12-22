"""Check that the preview's animated WebPs play every frame at 25 fps and keep the colours of what they show."""
import importlib.util
import tempfile
import unittest
from pathlib import Path

SHOE, SOCK, HOUSE = (17, 17, 24), (250, 250, 252), (30, 150, 210)


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class PreviewWebpTests(unittest.TestCase):
    def frame(self, n):
        """A sky of many blues that changes from frame to frame, the house's blue in it and a shoe and sock walking over it."""
        from PIL import Image
        sky = [(60 + x // 2 + n, 130 + y // 2, 200 + (x + y) // 8) for y in range(100) for x in range(160)]
        image = Image.new('RGB', (160, 100))
        image.putdata(sky)
        image.paste(HOUSE, (100, 20, 140, 60))
        image.paste(SHOE, (10 + n, 80, 22 + n, 86))
        image.paste(SOCK, (10 + n, 74, 16 + n, 80))
        return image

    def test_every_frame_plays_at_25_fps_and_loops(self):
        from PIL import Image
        from preview_webp import write_webp
        with tempfile.TemporaryDirectory() as folder:
            target = Path(folder) / 'walk.webp'
            write_webp([self.frame(n) for n in range(20)], target)
            with Image.open(target) as webp:
                self.assertEqual((webp.format, webp.n_frames, webp.info['loop']), ('WEBP', 20, 0))
                webp.seek(5)
                webp.load()
                self.assertEqual(webp.info['duration'], 40)

    def test_shapes_keep_their_colour_in_every_frame(self):
        from PIL import Image
        from preview_webp import write_webp
        with tempfile.TemporaryDirectory() as folder:
            target = Path(folder) / 'walk.webp'
            write_webp([self.frame(n) for n in range(20)], target)
            with Image.open(target) as webp:
                for n in range(webp.n_frames):
                    webp.seek(n)
                    shown = webp.convert('RGB')
                    for point, meant in (((120, 40), HOUSE), ((16 + n, 83), SHOE), ((13 + n, 77), SOCK)):
                        seen = shown.getpixel(point)
                        off = max(abs(a - b) for a, b in zip(seen, meant, strict=True))
                        # Lossy keeps colour at half the size, so a small shape drifts a little, but not to another colour.
                        self.assertLess(off, 16, f'frame {n} at {point}: {seen}, meant {meant}')


if __name__ == '__main__':
    unittest.main()
