#!/usr/bin/env python3
"""Fingerprint deterministic chunk-generation data directly from Anvil files."""

from __future__ import annotations

import argparse
import gzip
import hashlib
import json
import struct
import zlib
from pathlib import Path


ROOT_TAGS = ("sections", "Heightmaps", "block_entities", "structures")
FINGERPRINT_CATEGORIES = ("block_states", "biomes", "lighting", "Heightmaps", "block_entities", "structures")


class NbtReader:
    def __init__(self, data: bytes) -> None:
        self.data = data
        self.offset = 0

    def read(self, size: int) -> bytes:
        end = self.offset + size
        if end > len(self.data):
            raise ValueError("truncated NBT payload")
        value = self.data[self.offset:end]
        self.offset = end
        return value

    def byte(self) -> int:
        return self.read(1)[0]

    def int32(self) -> int:
        return struct.unpack(">i", self.read(4))[0]

    def string(self) -> str:
        length = struct.unpack(">H", self.read(2))[0]
        return self.read(length).decode("utf-8")

    def skip_payload(self, tag_type: int) -> None:
        fixed_sizes = {1: 1, 2: 2, 3: 4, 4: 8, 5: 4, 6: 8}
        if tag_type in fixed_sizes:
            self.read(fixed_sizes[tag_type])
        elif tag_type == 7:
            self.read(self.int32())
        elif tag_type == 8:
            self.string()
        elif tag_type == 9:
            element_type = self.byte()
            length = self.int32()
            if length < 0:
                raise ValueError("negative NBT list length")
            for _ in range(length):
                self.skip_payload(element_type)
        elif tag_type == 10:
            while True:
                child_type = self.byte()
                if child_type == 0:
                    break
                self.string()
                self.skip_payload(child_type)
        elif tag_type == 11:
            self.read(self.int32() * 4)
        elif tag_type == 12:
            self.read(self.int32() * 8)
        else:
            raise ValueError(f"unsupported NBT tag type {tag_type}")

    def root_tags(self) -> dict[str, bytes]:
        if self.byte() != 10:
            raise ValueError("chunk NBT root is not a compound")
        self.string()
        result: dict[str, bytes] = {}
        while True:
            start = self.offset
            tag_type = self.byte()
            if tag_type == 0:
                break
            name = self.string()
            self.skip_payload(tag_type)
            if name in ROOT_TAGS:
                result[name] = self.data[start:self.offset]
        return result


def named_tag_payload(raw_tag: bytes, expected_type: int) -> NbtReader:
    reader = NbtReader(raw_tag)
    tag_type = reader.byte()
    if tag_type != expected_type:
        raise ValueError(f"expected NBT tag type {expected_type}, got {tag_type}")
    reader.string()
    return reader


def read_compound_entries(reader: NbtReader) -> dict[str, bytes]:
    entries: dict[str, bytes] = {}
    while True:
        start = reader.offset
        tag_type = reader.byte()
        if tag_type == 0:
            break
        name = reader.string()
        reader.skip_payload(tag_type)
        entries[name] = reader.data[start:reader.offset]
    return entries


def list_values(raw_list: bytes) -> list[bytes]:
    reader = named_tag_payload(raw_list, 9)
    element_type = reader.byte()
    length = reader.int32()
    values = []
    for _ in range(length):
        start = reader.offset
        reader.skip_payload(element_type)
        values.append(reader.data[start:reader.offset])
    return values


def long_array(raw_array: bytes) -> list[int]:
    reader = named_tag_payload(raw_array, 12)
    length = reader.int32()
    return [struct.unpack(">Q", reader.read(8))[0] for _ in range(length)]


def semantic_paletted_container(raw_container: bytes, size: int, minimum_bits: int) -> bytes:
    reader = named_tag_payload(raw_container, 10)
    entries = read_compound_entries(reader)
    palette = list_values(entries["palette"])
    digest = hashlib.sha256()
    digest.update(struct.pack(">I", size))
    if len(palette) == 1:
        value = palette[0]
        encoded = struct.pack(">I", len(value)) + value
        for _ in range(size):
            digest.update(encoded)
        return digest.digest()

    bits = max(minimum_bits, (len(palette) - 1).bit_length())
    values_per_long = 64 // bits
    mask = (1 << bits) - 1
    storage = long_array(entries["data"])
    expected_longs = (size + values_per_long - 1) // values_per_long
    if len(storage) != expected_longs:
        raise ValueError(f"invalid paletted storage length {len(storage)}, expected {expected_longs}")
    for index in range(size):
        palette_index = (storage[index // values_per_long] >> ((index % values_per_long) * bits)) & mask
        if palette_index >= len(palette):
            raise ValueError(f"palette index {palette_index} exceeds palette size {len(palette)}")
        value = palette[palette_index]
        digest.update(struct.pack(">I", len(value)))
        digest.update(value)
    return digest.digest()


def section_categories(raw_sections: bytes) -> dict[str, bytes]:
    reader = named_tag_payload(raw_sections, 9)
    if reader.byte() != 10:
        raise ValueError("chunk sections are not compounds")
    length = reader.int32()
    categories = {name: bytearray() for name in ("block_states", "biomes", "lighting")}
    for _ in range(length):
        entries = read_compound_entries(reader)
        y_value = entries.get("Y", b"")
        for name, size, minimum_bits in (("block_states", 4096, 4), ("biomes", 64, 0)):
            raw_value = entries.get(name)
            value = b"" if raw_value is None else semantic_paletted_container(raw_value, size, minimum_bits)
            categories[name].extend(struct.pack(">I", len(y_value)))
            categories[name].extend(y_value)
            categories[name].extend(struct.pack(">I", len(value)))
            categories[name].extend(value)
        light_values = entries.get("BlockLight", b"") + entries.get("SkyLight", b"")
        categories["lighting"].extend(struct.pack(">I", len(y_value)))
        categories["lighting"].extend(y_value)
        categories["lighting"].extend(struct.pack(">I", len(light_values)))
        categories["lighting"].extend(light_values)
    return {name: bytes(value) for name, value in categories.items()}


def canonical_compound_list(raw_list: bytes) -> bytes:
    reader = named_tag_payload(raw_list, 9)
    element_type = reader.byte()
    length = reader.int32()
    if length > 0 and element_type != 10:
        raise ValueError("expected a list of compounds")
    values = []
    for _ in range(length):
        start = reader.offset
        read_compound_entries(reader)
        values.append(reader.data[start:reader.offset])
    output = bytearray(struct.pack(">I", len(values)))
    for value in sorted(values):
        output.extend(struct.pack(">I", len(value)))
        output.extend(value)
    return bytes(output)


def read_chunk(world: Path, chunk_x: int, chunk_z: int) -> bytes:
    region_x = chunk_x // 32
    region_z = chunk_z // 32
    region_path = world / "region" / f"r.{region_x}.{region_z}.mca"
    with region_path.open("rb") as handle:
        index = (chunk_x & 31) + (chunk_z & 31) * 32
        handle.seek(index * 4)
        location = int.from_bytes(handle.read(4), "big")
        sector = location >> 8
        if sector == 0:
            raise KeyError(f"chunk {chunk_x},{chunk_z} is absent from {region_path.name}")
        handle.seek(sector * 4096)
        length = struct.unpack(">I", handle.read(4))[0]
        compression = handle.read(1)[0]
        payload = handle.read(length - 1)

    if compression == 1:
        return gzip.decompress(payload)
    if compression == 2:
        return zlib.decompress(payload)
    if compression == 3:
        return payload
    raise ValueError(f"unsupported region compression type {compression} in {region_path}")


def update_hash(digest: hashlib._Hash, chunk_x: int, chunk_z: int, value: bytes | None) -> None:
    digest.update(struct.pack(">ii", chunk_x, chunk_z))
    if value is None:
        digest.update(struct.pack(">i", -1))
    else:
        digest.update(struct.pack(">I", len(value)))
        digest.update(value)


def fingerprint(world: Path, x1: int, z1: int, x2: int, z2: int) -> dict[str, object]:
    category_hashes = {name: hashlib.sha256() for name in FINGERPRINT_CATEGORIES}
    combined = hashlib.sha256()
    chunks = 0
    for chunk_x in range(min(x1, x2), max(x1, x2) + 1):
        for chunk_z in range(min(z1, z2), max(z1, z2) + 1):
            tags = NbtReader(read_chunk(world, chunk_x, chunk_z)).root_tags()
            categories = section_categories(tags["sections"])
            categories["Heightmaps"] = tags.get("Heightmaps")
            categories["block_entities"] = canonical_compound_list(tags["block_entities"])
            categories["structures"] = tags.get("structures")
            for name in FINGERPRINT_CATEGORIES:
                value = categories.get(name)
                update_hash(category_hashes[name], chunk_x, chunk_z, value)
                combined.update(name.encode("ascii"))
                update_hash(combined, chunk_x, chunk_z, value)
            chunks += 1
    return {
        "world": str(world.resolve()),
        "range": [min(x1, x2), min(z1, z2), max(x1, x2), max(z1, z2)],
        "chunks": chunks,
        "sha256": combined.hexdigest(),
        "categories": {name: digest.hexdigest() for name, digest in category_hashes.items()},
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("world", type=Path, help="world directory containing region/")
    parser.add_argument("x1", type=int)
    parser.add_argument("z1", type=int)
    parser.add_argument("x2", type=int)
    parser.add_argument("z2", type=int)
    args = parser.parse_args()
    print(json.dumps(fingerprint(args.world, args.x1, args.z1, args.x2, args.z2), indent=2))


if __name__ == "__main__":
    main()
