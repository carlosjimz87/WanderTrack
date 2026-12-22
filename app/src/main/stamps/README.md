# Profile stamp artwork

These **30 independent SVG placeholders** (29 existing achievements plus `stamp_generic`)
are the editable sources for `../res/drawable/stamp_*.xml`. Production uses Android's
built-in VectorDrawable renderer through Compose `painterResource`; no SVG runtime or
new dependency is needed. The SVGs are not packaged as unused raw assets.

Each source includes its own outer ring, dotted inner ring and central symbol on a
72 × 72 viewport. The source color is a mask: Compose applies the existing Atlas
`travelVisited` tint when earned and `textTertiary` when pending. Labels, earned state,
click targets and accessibility live outside the decorative image in `AchievementItem`.
`ProfileStamps.kt` maps each existing achievement description to its own resource.

To edit the basic placeholders (path-only SVG, no transforms):

```sh
python3 app/src/main/stamps/sync_vectors.py
python3 app/src/main/stamps/sync_vectors.py --check
```

To replace one with a Figma export, retain its SVG basename and the corresponding
VectorDrawable resource name. Export outlined paths in a 72 × 72 frame, including the
badge rings. For path-only SVG, run the converter above. For richer SVGs, use Android
Studio **New → Vector Asset → Local file (SVG)**, inspect the imported vector, and
keep the same resource name and viewport; the placeholder converter deliberately
rejects unsupported SVG features rather than silently dropping them. Adapt the
source/vector validation to the richer export as part of that replacement. No layout,
per-stamp composable, achievement rule or label needs changing.

The current domain has no stable achievement ID. The visual mapping uses its exact
existing English descriptions because multiple achievements reuse the same emoji.
It never derives earned state from counters. Unknown descriptions remain visible as
earned with `stamp_generic` and their unmodified original description. If the domain
introduces IDs later, migrate this adapter in that separate data-contract change.
