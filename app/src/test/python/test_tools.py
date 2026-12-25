"""小さな合成イメージで抽出と比較のコマンドを検証する。"""

import struct
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


TOOLS = Path(__file__).resolve().parents[4] / "tools"


def super_image(sparse=False, data_size=512, extent_count=2):
    # 一つの線形領域と一つのゼロ領域を持つ論理パーティションを作る。
    metadata_start = 3 * 4096
    data_start = metadata_start + 64 * 4096
    image = bytearray(data_start)
    struct.pack_into("<I", image, 4096, 0x616C4467)
    struct.pack_into("<I4xI", image, metadata_start, 0x414C5030, 128)
    struct.pack_into("<6I", image, metadata_start + 80, 0, 1, 52, 52, 2, 24)
    table = metadata_start + 128
    struct.pack_into("<36s4xII", image, table, b"vendor", 0, extent_count)
    struct.pack_into("<QIQI", image, table + 52, 1, 0, data_start // 512, 0)
    struct.pack_into("<QIQI", image, table + 76, 1, 1, 0, 0)
    image.extend(b"A" * data_size)
    if not sparse:
        return image
    blocks = data_start // 512 + 1
    header = struct.pack("<IHHHHIIII", 0xED26FF3A, 1, 0, 28, 12, 512, blocks, 1, 0)
    chunk = struct.pack("<HHII", 0xCAC1, 0, blocks, 12 + blocks * 512)
    return header + chunk + image


def elf_image(segments):
    header = struct.pack(
        "<16sHHIIIIIHHHHHH", b"\x7fELF\x01\x01", 2, 0, 1, 0, 52, 0, 0, 52, 32, len(segments), 0, 0, 0
    )
    offset = len(header) + 32 * len(segments)
    for data in segments:
        header += struct.pack("<8I", 1, offset, 0x1000, 0, len(data), len(data), 5, 1)
        offset += len(data)
    return header + b"".join(segments)


class ToolTest(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.directory = Path(temporary.name)

    def extract(self, image):
        path = self.directory / "super.img"
        path.write_bytes(image)
        return subprocess.run(
            [sys.executable, TOOLS / "extract_lp_partition.py", path, self.directory, "vendor"],
            capture_output=True, text=True, timeout=10,
        )

    def test_raw_and_sparse_images_reject_short_reads_and_preserve_previous_output(self):
        output = self.directory / "vendor.img"
        for sparse in (False, True):
            with self.subTest(sparse=sparse):
                result = self.extract(super_image(sparse))
                self.assertEqual(result.returncode, 0, result.stderr)
                self.assertEqual(output.read_bytes(), b"A" * 512 + bytes(512))
                output.write_bytes(b"previous")
                result = self.extract(super_image(sparse, data_size=125))
                self.assertNotEqual(result.returncode, 0)
                self.assertIn("expected 512 bytes, got 125", result.stderr)
                self.assertEqual(output.read_bytes(), b"previous")

    def test_missing_extent_is_an_error(self):
        result = self.extract(super_image(extent_count=3))
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("missing extents", result.stderr)
        self.assertFalse((self.directory / "vendor.img").exists())

    def compare(self, left, right):
        first = self.directory / "left.elf"
        second = self.directory / "right.elf"
        first.write_bytes(elf_image(left))
        second.write_bytes(elf_image(right))
        return subprocess.check_output(
            [sys.executable, TOOLS / "compare_cp_oem_elf.py", first, second], text=True, timeout=10
        )

    def test_earlier_difference_survives_identical_final_segment(self):
        result = self.compare([b"AB", b"C"], [b"AX", b"C"])
        self.assertIn("occurrence=1 different", result)
        self.assertIn("runs=0x00001001-0x00001001", result)
        self.assertIn("occurrence=2 identical", result)

    def test_reordered_and_extra_segments_are_reported(self):
        result = self.compare([b"A", b"B"], [b"B", b"A", b"C"])
        self.assertIn("left_count=2 right_count=3", result)
        self.assertIn("occurrence=1 different", result)
        self.assertIn("occurrence=2 different", result)
        self.assertIn("occurrence=3 right-only", result)
        self.assertIn("occurrence=2 left-only", self.compare([b"A", b"B"], [b"A"]))


if __name__ == "__main__":
    unittest.main()
