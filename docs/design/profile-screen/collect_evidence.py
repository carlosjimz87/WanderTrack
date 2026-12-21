#!/usr/bin/env python3
"""Collect Profile layoutlib renders at 1 px/dp, bounds and side-by-side comparison.

Usage: python3 docs/design/profile-screen/collect_evidence.py build/evidence/profile
Requires Pillow for the image contact sheet (QA only, not an app dependency).
"""
import argparse
import json
from pathlib import Path
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
NAMES = {
    'Profile design light': 'light', 'Profile design dark': 'dark',
    'Profile compact': 'compact', 'Profile wide': 'wide',
    'Profile no stamps yet': 'empty', 'Profile long name large text': 'large-text',
    'Profile account actions dark large text': 'actions-dark-large-text',
    'Profile account actions_': 'actions',
    'Profile stamp states large text': 'stamps-large-text',
    'Profile stamp states_': 'stamps',
}


def walk(nodes):
    for node in nodes:
        yield node
        yield from walk(node.get('children', []))


def collect(tree_path, name):
    tree = json.loads(tree_path.read_text())
    density = tree['densityDpi'] / 160
    image = Image.open(tree_path.with_suffix('.png'))
    image.resize((round(image.width / density), round(image.height / density)),
                 Image.Resampling.LANCZOS).save(OUT / f'{name}.png')
    records = []
    for node in walk(tree['components']):
        if node['name'] in {'ProfileAvatar', 'IconButton', 'OutlinedButton', 'ProfileCountrySummary',
                             'StatItem', 'LinearProgressIndicator', 'AchievementItem', 'ProfileButtons', 'Text', 'Icon'}:
            records.append({
                'component': node['name'],
                'boundsDp': {k: round(v / density, 3) for k, v in node['bounds'].items()},
                'semantics': node.get('semantics', {}),
            })
    # Horizontal text overflow is unexpected even when content lies below/above the scroll viewport.
    text_overflows = [n for n in records if n['component'] == 'Text' and
                      (n['boundsDp']['left'] < 0 or n['boundsDp']['right'] > round(image.width / density))]
    assert not text_overflows, (name, text_overflows)
    semantics = [n.get('semantics', {}) for n in walk(tree['components']) if n.get('semantics')]
    return {
        'previewId': tree['previewId'], 'widthDp': round(image.width / density),
        'heightDp': round(image.height / density), 'densityDpi': tree['densityDpi'],
        'fontScale': tree['fontScale'], 'uiMode': tree['uiMode'],
        'horizontalTextOverflows': len(text_overflows), 'components': records, 'semantics': semantics,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('render_root', type=Path)
    args = parser.parse_args()
    results = {}
    for tree_path in (args.render_root / 'after').rglob('*.json'):
        name = next((name for match, name in NAMES.items() if match in tree_path.name), None)
        if name:
            results[name] = collect(tree_path, name)
    assert set(results) == set(NAMES.values()), 'Missing a requested preview'
    before = next((args.render_root / 'before').rglob('*.json'), None)
    if before:
        results['before'] = collect(before, 'before')
    ink = {}
    for name in ['reference.jpg', 'light.png']:
        image = Image.open(OUT / name).convert('L')
        ink[name] = {}
        for label, region in {'name': (16, 184, 250, 232), 'stamps': (16, 602, 150, 650)}.items():
            bounds = image.crop(region).point(lambda value: 255 if value < 110 else 0).getbbox()
            if bounds:
                ink[name][label] = [bounds[0] + region[0], bounds[1] + region[1],
                                    bounds[2] + region[0], bounds[3] + region[1]]
    (OUT / 'text-ink-bounds.json').write_text(json.dumps(ink, indent=2) + '\n')
    (OUT / 'bounds.json').write_text(json.dumps(results, ensure_ascii=False, indent=2) + '\n')
    names = ['reference.jpg', 'before.png', 'light.png', 'dark.png']
    images = [Image.open(OUT / name).convert('RGB') for name in names]
    canvas = Image.new('RGB', (sum(i.width for i in images) + 36, 830), 'white')
    draw = ImageDraw.Draw(canvas)
    x = 0
    for title, image in zip(['Reference 357px', 'Before 360dp', 'After 360dp', 'Dark 360dp'], images):
        draw.text((x + 4, 8), title, fill='#161B2B')
        canvas.paste(image, (x, 30))
        x += image.width + 12
    canvas.save(OUT / 'comparison.png')
    print(f'{len(results)} previews collected; no horizontal text overflow in component bounds.')


if __name__ == '__main__':
    main()
