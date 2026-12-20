"""Check that the preview's GIFs keep the colours of what they show."""
import importlib.util
import tempfile
import unittest
from pathlib import Path

SHOE, SOCK = (17, 17, 24), (250, 250, 252)


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'needs Pillow, as the preview does')
class PreviewGifTests(unittest.TestCase):
    def frame(self, n):
        """A sky of many blues that changes from frame to frame, with a tiny shoe and sock walking over it."""
        from PIL import Image
        sky = [(60 + x // 2 + n, 130 + y, 200 + (x + y) // 4) for y in range(100) for x in range(160)]
        image = Image.new('RGB', (160, 100))
        image.putdata(sky)
        image.paste(SHOE, (10 + n, 80, 18 + n, 83))
        image.paste(SOCK, (10 + n, 77, 13 + n, 80))
        return image

    def test_small_shapes_keep_their_colour_in_every_frame(self):
        from PIL import Image
        from preview_gif import write_gif
        frames = [self.frame(n) for n in range(20)]
        with tempfile.TemporaryDirectory() as folder:
            target = Path(folder) / 'walk.gif'
            write_gif(frames, target)
            with Image.open(target) as gif:
                self.assertEqual((gif.n_frames, gif.info['duration'], gif.info['loop']), (20, 40, 0))
                shoes, socks = set(), set()
                for n in range(gif.n_frames):
                    gif.seek(n)
                    shown = gif.convert('RGB')
                    shoes.add(shown.getpixel((14 + n, 81)))
                    socks.add(shown.getpixel((11 + n, 78)))
        for seen, meant in ((shoes, SHOE), (socks, SOCK)):
            self.assertEqual(len(seen), 1, f'the same colour in every frame: {seen}')
            self.assertLess(max(abs(a - b) for a, b in zip(seen.pop(), meant, strict=True)), 12, f'the colour meant: {meant}')


if __name__ == '__main__':
    unittest.main()
