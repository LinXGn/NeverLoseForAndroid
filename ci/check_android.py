"""Check ELF segments in the AAR, and final APK splits, alignment and notices."""
import argparse
import os
from pathlib import Path
import struct
import subprocess
import zipfile

PAGE = 16 * 1024
MACHINES = {"arm64-v8a": 183, "armeabi-v7a": 40, "x86_64": 62, "x86": 3}
SPLITS = {"arm64-v8a", "armeabi-v7a", "x86_64"}
NOTICES = ("COPYING", "LICENSE", "NOTICE.md", "AUTHORS", "libcore/LICENSE", "xray/LICENSE",
           "sing-box/LICENSE", "sing-box/common/ja3/LICENSE")


def check_elf(data, abi, name):
    if data[:4] != b"\x7fELF" or data[5] != 1 or data[4] not in (1, 2):
        raise ValueError(f"{name}: expected little-endian ELF")
    wide = data[4] == 2
    if struct.unpack_from("<H", data, 18)[0] != MACHINES[abi] or wide != ("64" in abi):
        raise ValueError(f"{name}: wrong ABI")
    offset = struct.unpack_from("<Q" if wide else "<I", data, 32 if wide else 28)[0]
    size, count = struct.unpack_from("<HH", data, 54 if wide else 42)
    loads = 0
    for i in range(count):
        header = struct.unpack_from("<II6Q" if wide else "<8I", data, offset + i * size)
        if header[0] != 1:
            continue
        loads += 1
        pos, addr = header[2:4] if wide else header[1:3]
        align = header[-1]
        if align < PAGE or align & (align - 1) or (pos - addr) % align:
            raise ValueError(f"{name}: invalid PT_LOAD {i}, p_align={align:#x}")
    if not loads:
        raise ValueError(f"{name}: no PT_LOAD")
    print(f"OK {name}: {loads} aligned PT_LOAD segments")


def check_archive(path):
    apk = path.suffix == ".apk"
    found = set()
    with zipfile.ZipFile(path) as archive:
        for entry in archive.infolist():
            if not entry.filename.endswith(".so"):
                continue
            prefix, abi, name = entry.filename.split("/")
            if prefix != ("lib" if apk else "jni") or abi not in MACHINES:
                raise ValueError(f"Unexpected native file {entry.filename}")
            if apk and entry.compress_type != zipfile.ZIP_STORED:
                raise ValueError(f"{entry.filename}: standard builds require uncompressed libraries")
            check_elf(archive.read(entry), abi, entry.filename)
            found.add((abi, name))
        abis = {abi for abi, _ in found}
        if not abis or any((abi, "libgojni.so") not in found for abi in abis):
            raise ValueError(f"{path}: missing libgojni")
        if not apk:
            if not SPLITS <= abis:
                raise ValueError(f"{path}: missing ABIs {SPLITS - abis}")
            return
        if any((abi, "libnlxray.so") not in found for abi in abis):
            raise ValueError(f"{path}: missing libnlxray")
        if len(abis) != 1:
            raise ValueError(f"{path}: expected a split APK")
        for notice in NOTICES:
            if archive.read("assets/licenses/" + notice) != Path(notice).read_bytes():
                raise ValueError(f"{path}: stale {notice}")
    tools = Path(os.environ["ANDROID_HOME"]) / "build-tools" / "36.1.0"
    subprocess.run([tools / "zipalign", "-c", "-P", "16", "4", path], check=True)
    return abis.pop()


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("path", type=Path, help="libcore.aar or one APK variant directory")
    path = parser.parse_args().path
    if path.suffix == ".aar":
        check_archive(path)
    else:
        results = [check_archive(p) for p in sorted(path.glob("*.apk"))]
        if sorted(results) != sorted(SPLITS):
            raise SystemExit(f"Expected exactly one APK per ABI, got {results}")
