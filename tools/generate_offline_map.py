#!/usr/bin/env python3
"""Generate the screenshots-only offline political atlas from pinned Natural Earth data."""

from __future__ import annotations

import json
from collections import defaultdict
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
RESOURCE_DIR = ROOT / "app/src/screenshots/res/raw"
NATURAL_EARTH_COMMIT = "ca96624a56bd078437bca8184e78163e5039ad19"
BASE_URL = f"https://raw.githubusercontent.com/nvkelso/natural-earth-vector/{NATURAL_EARTH_COMMIT}/geojson"


def load_geojson(filename: str) -> dict:
    raw = subprocess.check_output(
        ["curl", "--fail", "--location", "--silent", "--show-error", "--retry", "3", f"{BASE_URL}/{filename}"],
        text=True,
    )
    return json.loads(raw)


def main() -> None:
    catalog = json.loads((ROOT / "app/src/main/res/raw/country_codes.json").read_text())
    catalog_codes = {country["code"] for country in catalog}
    source = load_geojson("ne_50m_admin_0_map_units.geojson")
    polygons_by_code: dict[str, list] = defaultdict(list)

    for feature in source["features"]:
        properties = feature.get("properties", {})
        code = properties.get("ISO_A2_EH") or properties.get("ISO_A2")
        if code in ("", "-99"):
            code = properties.get("ISO_A2")
        # Natural Earth uses XK for Kosovo; the app's catalog uses KV.
        if code == "XK":
            code = "KV"
        if code not in catalog_codes:
            continue

        geometry = feature.get("geometry") or {}
        if geometry.get("type") == "Polygon":
            polygons_by_code[code].append(geometry["coordinates"])
        elif geometry.get("type") == "MultiPolygon":
            polygons_by_code[code].extend(geometry["coordinates"])

    # Gibraltar is too small to appear in the 1:50m map-units layer. The land
    # polygons are sufficient for UI snapshots; don't fabricate boundary data.
    output = {
        "type": "FeatureCollection",
        "features": [
            {
                "type": "Feature",
                "properties": {"ISO_A2": code},
                "geometry": {"type": "MultiPolygon", "coordinates": polygons},
            }
            for code, polygons in sorted(polygons_by_code.items())
            if polygons
        ],
    }
    missing = sorted(catalog_codes - polygons_by_code.keys())
    if missing != ["GI"]:
        raise SystemExit(f"Unexpected Natural Earth/catalog coverage gap: {missing}")

    (RESOURCE_DIR / "offline_borders.geojson").write_text(
        json.dumps(output, separators=(",", ":")) + "\n"
    )
    land = load_geojson("ne_110m_land.geojson")
    (RESOURCE_DIR / "offline_land.geojson").write_text(
        json.dumps(land, separators=(",", ":")) + "\n"
    )
    print(
        f"Wrote {len(output['features'])} country geometries; "
        f"{len(missing)} catalog code(s) absent at 1:50m: {', '.join(missing)}"
    )


if __name__ == "__main__":
    main()
