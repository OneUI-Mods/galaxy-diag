#!/usr/bin/env python3
"""リトルエンディアンの Qualcomm ELF32 で、ファイルに実体がある領域を比較する。

セクション表のないイメージでも種別、仮想アドレス、フラグで対応付け、
同じキーの領域はプログラムヘッダーに現れる順で比較する。入力は変更しない。
"""

from __future__ import annotations

import argparse
import hashlib
import struct
from dataclasses import dataclass
from itertools import zip_longest
from pathlib import Path


ELF_HEADER = struct.Struct("<16sHHIIIIIHHHHHH")
PROGRAM_HEADER = struct.Struct("<IIIIIIII")


@dataclass(frozen=True)
class Segment:
    index: int
    kind: int
    offset: int
    virtual_address: int
    file_size: int
    memory_size: int
    flags: int
    data: bytes

    @property
    def key(self) -> tuple[int, int, int]:
        return self.kind, self.virtual_address, self.flags


def read_segments(path: Path) -> list[Segment]:
    image = path.read_bytes()
    if len(image) < ELF_HEADER.size:
        raise ValueError(f"{path}: truncated ELF header")
    header = ELF_HEADER.unpack_from(image)
    ident = header[0]
    if ident[:4] != b"\x7fELF" or ident[4] != 1 or ident[5] != 1:
        raise ValueError(f"{path}: expected ELF32 little-endian image")
    program_offset = header[5]
    program_entry_size = header[9]
    program_count = header[10]
    if program_entry_size != PROGRAM_HEADER.size:
        raise ValueError(f"{path}: unexpected program-header size {program_entry_size}")

    segments: list[Segment] = []
    for index in range(program_count):
        offset = program_offset + index * program_entry_size
        kind, file_offset, virtual_address, _, file_size, memory_size, flags, _ = (
            PROGRAM_HEADER.unpack_from(image, offset)
        )
        end = file_offset + file_size
        if end > len(image):
            raise ValueError(f"{path}: segment {index} extends past EOF")
        if file_size:
            segments.append(
                Segment(
                    index,
                    kind,
                    file_offset,
                    virtual_address,
                    file_size,
                    memory_size,
                    flags,
                    image[file_offset:end],
                )
            )
    return segments


def difference_runs(left: bytes, right: bytes, base: int) -> list[tuple[int, int]]:
    limit = min(len(left), len(right))
    runs: list[tuple[int, int]] = []
    start: int | None = None
    for index in range(limit):
        different = left[index] != right[index]
        if different and start is None:
            start = index
        elif not different and start is not None:
            runs.append((base + start, base + index))
            start = None
    if start is not None:
        runs.append((base + start, base + limit))
    if len(left) != len(right):
        runs.append((base + limit, base + max(len(left), len(right))))
    return runs


def group_segments(segments: list[Segment]) -> dict[tuple[int, int, int], list[Segment]]:
    groups: dict[tuple[int, int, int], list[Segment]] = {}
    for segment in segments:
        groups.setdefault(segment.key, []).append(segment)
    return groups


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("left", type=Path)
    parser.add_argument("right", type=Path)
    parser.add_argument("--max-runs", type=int, default=12)
    arguments = parser.parse_args()

    left_by_key = group_segments(read_segments(arguments.left))
    right_by_key = group_segments(read_segments(arguments.right))

    print(f"left_sha256={hashlib.sha256(arguments.left.read_bytes()).hexdigest()}")
    print(f"right_sha256={hashlib.sha256(arguments.right.read_bytes()).hexdigest()}")
    all_keys = sorted(left_by_key.keys() | right_by_key.keys(), key=lambda key: (key[1], key))
    for key in all_keys:
        left_group = left_by_key.get(key, [])
        right_group = right_by_key.get(key, [])
        kind, virtual_address, flags = key
        prefix = f"0x{virtual_address:08x} type={kind} flags=0x{flags:x}"
        repeated = max(len(left_group), len(right_group)) > 1
        if repeated or len(left_group) != len(right_group):
            print(f"{prefix} left_count={len(left_group)} right_count={len(right_group)}")
        pairs = zip_longest(left_group, right_group)
        for occurrence, (left, right) in enumerate(pairs, start=1):
            label = f"{prefix} occurrence={occurrence}" if repeated else prefix
            if left is None or right is None:
                side = "right-only" if left is None else "left-only"
                segment = right if left is None else left
                assert segment is not None
                print(f"{label} {side} size=0x{segment.file_size:x}")
                continue

            different_bytes = sum(
                first != second for first, second in zip(left.data, right.data)
            ) + abs(left.file_size - right.file_size)
            state = "identical" if different_bytes == 0 else "different"
            print(
                f"{label} {state} "
                f"left=0x{left.file_size:x} right=0x{right.file_size:x} "
                f"different_bytes={different_bytes}"
            )
            if different_bytes:
                runs = difference_runs(left.data, right.data, virtual_address)
                rendered = ", ".join(
                    f"0x{start:08x}-0x{end - 1:08x}" for start, end in runs[: arguments.max_runs]
                )
                suffix = " ..." if len(runs) > arguments.max_runs else ""
                print(f"  runs={rendered}{suffix}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
