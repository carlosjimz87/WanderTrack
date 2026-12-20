# Bundled fonts

Fonts in `app/src/main/res/font/` used by the welcome screen (`AuthScreen`) and the
sign-up screen (`SignUpScreenContent`). All are licensed under the SIL Open Font
License 1.1. Instrument Serif and Inter have no Reserved Font Name; IBM Plex Mono
reserves the name "Plex", so its file must stay unmodified (a modified version would
have to be renamed). The full licence texts are next to this file. Each font's `name`
table also contains the OFL licensing notice (name ID 13) and licence URL (name ID 14).

| File | Font | Source | Licence |
|---|---|---|---|
| `instrument_serif_regular.ttf`, `instrument_serif_italic.ttf` | Instrument Serif 1.000 (unmodified) | [google/fonts `ofl/instrumentserif`](https://github.com/google/fonts/tree/main/ofl/instrumentserif) | [OFL 1.1](InstrumentSerif-OFL.txt) |
| `inter_regular.ttf`, `inter_semibold.ttf`, `inter_bold.ttf` | Inter 4.001 (`git-66647c0bb`) | [google/fonts `ofl/inter`](https://github.com/google/fonts/tree/main/ofl/inter) | [OFL 1.1](Inter-OFL.txt) |
| `ibm_plex_mono_regular.ttf` | IBM Plex Mono Regular 2.3 (unmodified `IBMPlexMono-Regular.ttf`, google/fonts commit `ba5b6e57f9ba58c967fbe54dafb5eaa12fcc77c9`, SHA-256 `6a3412f058c7d8dfd9170c41e85ade48e5156ecb89356110ca57a0a27734af46`) | [google/fonts `ofl/ibmplexmono`](https://github.com/google/fonts/tree/main/ofl/ibmplexmono) | [OFL 1.1](IBMPlexMono-OFL.txt) |

The Inter files are modified versions: static instances of `Inter[opsz,wght].ttf` at
`opsz=16` and `wght=400/600/700` (minSdk 23 has no variable-font support), subset to
Latin and Latin Extended-A with all layout features and name records kept:

```sh
fonttools varLib.instancer 'Inter[opsz,wght].ttf' wght=400 opsz=16 --update-name-table -o tmp.ttf
pyftsubset tmp.ttf --unicodes="U+0000-00FF,U+0100-017F,U+0131,U+0152-0153,U+02BB-02BC,U+02C6,U+02DA,U+02DC,U+2000-206F,U+20AC,U+2122,U+2191,U+2193,U+2212,U+2215,U+FEFF,U+FFFD" \
  --layout-features='*' --name-IDs='*' --name-languages='*' --output-file=inter_regular.ttf
```
