#!/usr/bin/env python3
"""ライセンス一覧とリリース依存関係を照合し、本文と帰属表示の参照先を検査する。"""
import json
from pathlib import Path

root = Path(__file__).resolve().parent.parent
runtime = set((root / "app/build/runtime-dependencies.txt").read_text().splitlines())
assets = root / "app/src/main/assets"
items = json.loads((assets / "legal/libraries.json").read_text())
listed = {
    item["id"] + ":" + item["version"]
    for item in items
    if ":" in item["id"] and not item.get("reference", False)
}
if listed != runtime:
    raise SystemExit(
        "License catalog must match release dependencies. Update legal/libraries.json."
    )
for item in items:
    if not (assets / item["asset"]).is_file():
        raise SystemExit("Missing license file: " + item["asset"])
    if item["id"] == "org.jetbrains.kotlin:kotlin-stdlib":
        expected_asset = f"legal/KOTLIN-{item['version']}.txt"
        if item["asset"] != expected_asset:
            raise SystemExit("Kotlin license version mismatch: " + item["asset"])
        body = (assets / expected_asset).read_text()
        apache = assets / "legal/APACHE-2.0.txt"
        marker = "[[INCLUDE:legal/APACHE-2.0.txt]]"
        if not apache.is_file() or body.count(marker) != 3 or "[[INCLUDE:" in body.replace(marker, ""):
            raise SystemExit("Invalid Apache license references: " + expected_asset)
    notice = item.get("notice", "")
    if notice.startswith("legal/") and not (assets / notice).is_file():
        raise SystemExit("Missing attribution file: " + notice)
print(f"License catalog verified: {len(runtime)} runtime components.")
