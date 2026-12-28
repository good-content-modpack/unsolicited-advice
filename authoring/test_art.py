import runpy
import unittest
from pathlib import Path
from unittest.mock import patch

from PIL import Image


class RepresentativeTextureTest(unittest.TestCase):
    def test_shipped_sleeves_match_authoring_and_cover_the_trader_uvs(self):
        art = Path(__file__).with_name('art.py')
        captures = {}

        def capture(image, path):
            captures[path.name] = image.copy()

        with patch.object(Image.Image, 'save', capture):
            runpy.run_path(str(art))
        texture_path = art.parent.parent / 'src/main/resources/assets/unsolicited_advice/textures/entity/representative.png'
        with Image.open(texture_path) as image:
            self.assertEqual(captures[texture_path.name].tobytes(), image.convert('RGBA').tobytes())
            # The arm top/bottom rectangles and the contiguous four side faces both use this island.
            for x1, y1, x2, y2 in [(48, 22, 56, 26), (44, 26, 60, 34)]:
                self.assertEqual((255, 255), image.convert('RGBA').getchannel('A').crop((x1, y1, x2, y2)).getextrema())
            self.assertEqual(0, image.convert('RGBA').getpixel((60, 26))[3], 'unrelated UV remains transparent')
