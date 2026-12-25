#!/usr/bin/env python3
"""通常形式または Android スパース形式の super.img から指定した論理パーティションだけを抽出する。"""

from __future__ import annotations

import argparse
import struct
from contextlib import closing
from pathlib import Path
from tempfile import TemporaryDirectory


SPARSE_MAGIC = 0xED26FF3A
LP_GEOMETRY_MAGIC = 0x616C4467
LP_HEADER_MAGIC = 0x414C5030


class SparseReader:
    def __init__(self, path: Path) -> None:
        self.file = path.open("rb")
        try:
            self._read_header()
        except Exception:
            self.file.close()
            raise

    def _read_exact(self, size: int) -> bytes:
        data = self.file.read(size)
        if len(data) != size:
            raise ValueError(f"truncated image: expected {size} bytes, got {len(data)}")
        return data

    def _read_header(self) -> None:
        header = self._read_exact(28)
        magic, _, _, file_header_size, chunk_header_size, block_size, _, chunk_count, _ = (
            struct.unpack("<IHHHHIIII", header)
        )
        self.sparse = magic == SPARSE_MAGIC
        self.block_size = block_size
        self.chunks: list[tuple[int, int, str, int | bytes | None]] = []
        if not self.sparse:
            return

        if file_header_size < 28 or chunk_header_size < 12 or not block_size:
            raise ValueError("invalid sparse header")
        self.file.seek(file_header_size)
        output_block = 0
        for _ in range(chunk_count):
            chunk_header = self._read_exact(chunk_header_size)
            chunk_type, _, chunk_blocks, total_size = struct.unpack(
                "<HHII", chunk_header[:12]
            )
            data_offset = self.file.tell()
            data_size = total_size - chunk_header_size
            if chunk_type == 0xCAC1:
                if data_size != chunk_blocks * block_size:
                    raise ValueError("invalid sparse raw chunk size")
                value: int | bytes | None = data_offset
                kind = "raw"
            elif chunk_type == 0xCAC2:
                if data_size != 4:
                    raise ValueError("invalid sparse fill chunk size")
                value = self._read_exact(4)
                kind = "fill"
            elif chunk_type == 0xCAC3 and data_size == 0:
                value = None
                kind = "zero"
            elif chunk_type == 0xCAC4 and chunk_blocks == 0 and data_size == 4:
                self._read_exact(4)
                continue
            else:
                raise ValueError(f"invalid sparse chunk: {chunk_type:#x}")
            self.chunks.append((output_block, chunk_blocks, kind, value))
            self.file.seek(data_offset + total_size - chunk_header_size)
            output_block += chunk_blocks

    def read(self, offset: int, size: int) -> bytes:
        if offset < 0 or size < 0:
            raise ValueError("negative read offset or size")
        if not self.sparse:
            self.file.seek(offset)
            return self._read_exact(size)

        output = bytearray()
        while size:
            block = offset // self.block_size
            chunk = next(
                (item for item in self.chunks if item[0] <= block < item[0] + item[1]),
                None,
            )
            if chunk is None:
                raise ValueError(f"missing sparse block at offset {offset}")
            within = offset - chunk[0] * self.block_size
            take = min(size, chunk[1] * self.block_size - within)
            if chunk[2] == "raw":
                self.file.seek(int(chunk[3]) + within)
                output.extend(self._read_exact(take))
            elif chunk[2] == "fill":
                fill = bytes(chunk[3])
                output.extend((fill * (take // 4 + 2))[within % 4 : within % 4 + take])
            else:
                output.extend(bytes(take))
            offset += take
            size -= take
        return bytes(output)


def extract(super_image: Path, output_dir: Path, requested: set[str]) -> None:
    reader = SparseReader(super_image)
    with closing(reader.file):
        extract_partitions(reader, output_dir, requested)


def extract_partitions(reader: SparseReader, output_dir: Path, requested: set[str]) -> None:
    geometry = reader.read(4096, 4096)
    if struct.unpack("<I", geometry[:4])[0] != LP_GEOMETRY_MAGIC:
        raise ValueError("LP geometry not found")

    metadata = reader.read(4096 * 3, 4096 * 64)
    if struct.unpack("<I", metadata[:4])[0] != LP_HEADER_MAGIC:
        raise ValueError("LP metadata header not found")

    header_size = struct.unpack("<I", metadata[8:12])[0]
    descriptors = struct.unpack("<12I", metadata[0x50:0x80])
    partition_offset, partition_count, partition_size = descriptors[0:3]
    extent_offset, extent_count, extent_size = descriptors[3:6]
    tables = metadata[header_size:]

    extents = [
        struct.unpack(
            "<QIQI",
            tables[extent_offset + index * extent_size :][
                :extent_size
            ],
        )
        for index in range(extent_count)
    ]

    output_dir.mkdir(parents=True, exist_ok=True)
    found: set[str] = set()
    for index in range(partition_count):
        entry = tables[
            partition_offset + index * partition_size :
            partition_offset + (index + 1) * partition_size
        ]
        name = entry[:36].split(b"\0", 1)[0].decode()
        first_extent, extent_count_for_partition = struct.unpack("<II", entry[40:48])
        if name not in requested:
            continue
        found.add(name)
        output_path = output_dir / f"{name}.img"
        end_extent = first_extent + extent_count_for_partition
        if end_extent > len(extents):
            raise ValueError(f"{name}: missing extents")
        selected = extents[first_extent:end_extent]
        expected_size = sum(extent[0] for extent in selected) * 512
        # 検証前の出力で既存の正常なイメージを上書きしない。
        with TemporaryDirectory(dir=output_dir) as directory:
            temporary = Path(directory) / "partition.img"
            with temporary.open("wb") as output:
                for sectors, target_type, target_data, _ in selected:
                    if target_type not in (0, 1):
                        raise ValueError(f"{name}: unsupported extent type {target_type}")
                    remaining = sectors * 512
                    # 線形領域の開始位置は絶対セクター番号であり、割り当て境界を加算しない。
                    source_offset = target_data * 512
                    while remaining:
                        chunk_size = min(remaining, 64 << 20)
                        data = reader.read(source_offset, chunk_size) if target_type == 0 else bytes(chunk_size)
                        if len(data) != chunk_size or output.write(data) != chunk_size:
                            raise ValueError(f"{name}: incomplete partition data")
                        source_offset += chunk_size
                        remaining -= chunk_size
            actual_size = temporary.stat().st_size
            if actual_size != expected_size:
                raise ValueError(f"{name}: expected {expected_size} bytes, got {actual_size}")
            temporary.replace(output_path)
        print(f"{name}\t{actual_size}\t{output_path}")

    missing = requested - found
    if missing:
        raise ValueError(f"partitions not found: {', '.join(sorted(missing))}")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("super_image", type=Path)
    parser.add_argument("output_dir", type=Path)
    parser.add_argument("partitions", nargs="+")
    args = parser.parse_args()
    extract(args.super_image, args.output_dir, set(args.partitions))


if __name__ == "__main__":
    main()
