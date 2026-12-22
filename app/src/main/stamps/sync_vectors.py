#!/usr/bin/env python3
"""Convert the path-only SVG placeholders into Android VectorDrawables (stdlib only).

Run from any directory; --check verifies sources and checked-in render resources agree.
Figma exports using other SVG features should be imported with Android Studio's Vector Asset
importer, keeping the drawable filename and 72x72 viewport. See README.md beside this script.
"""
import argparse
from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parent
ANDROID = 'http://schemas.android.com/apk/res/android'
ET.register_namespace('android', ANDROID)
ATTRS = {'d': 'pathData', 'fill': 'fillColor', 'stroke': 'strokeColor',
         'stroke-width': 'strokeWidth', 'stroke-linecap': 'strokeLineCap',
         'stroke-linejoin': 'strokeLineJoin'}


def convert(source):
    svg = ET.parse(source).getroot()
    if svg.attrib.get('viewBox') != '0 0 72 72':
        raise ValueError(f'{source}: expected 72x72 viewport')
    vector = ET.Element('vector', {f'{{{ANDROID}}}{k}': v for k, v in
        [('width', '72dp'), ('height', '72dp'), ('viewportWidth', '72'), ('viewportHeight', '72')]})
    for node in svg:
        if node.tag != '{http://www.w3.org/2000/svg}path' or set(node.attrib) - ATTRS.keys():
            raise ValueError(f'{source}: use Android Studio Vector Asset import for this SVG feature')
        attrs = {f'{{{ANDROID}}}{ATTRS[k]}': ('#00000000' if v == 'none' else v)
                 for k, v in node.attrib.items()}
        ET.SubElement(vector, 'path', attrs)
    ET.indent(vector, space='    ')
    return '<?xml version="1.0" encoding="utf-8"?>\n' + ET.tostring(vector, encoding='unicode') + '\n'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true')
    args = parser.parse_args()
    sources = sorted(ROOT.glob('stamp_*.svg'))
    for source in sources:
        result = convert(source)
        target = ROOT.parent / 'res' / 'drawable' / source.with_suffix('.xml').name
        if args.check:
            if not target.exists() or target.read_text() != result:
                raise SystemExit(f'Out-of-date vector: {target}; run {__file__}')
        else:
            target.write_text(result)
    print(f'{len(sources)} SVG sources validated; vectors {"checked" if args.check else "generated"}.')


if __name__ == '__main__':
    main()
