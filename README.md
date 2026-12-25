# Lazy

Local-first Android AI agent shell with a clean, futuristic minimal UI.

## Current stage: UI Shell (v0.2 shell redesign)

Interactive UI shell driven by local sample data (no model API or Linux runtime connected yet):

- **Design tokens & components**: spacing, component heights, corner radius ratios and typography follow shadcn (original) anatomy and token ratios; colors are single-source role tokens with light (cool white) and dark (deep space) palettes plus configurable accent palette.
- **Upstream-backed primitives**: `Compose Unstyled` (Switch, Slider, TabGroup, Disclosure) for gesture/state/accessibility behavior; `Haze` for progressive blur; Lucide stroke icons; system sans body text with `IBM Plex Mono` for commands/parameters/numbers.
- **Conversation home**: Haze progressive-blur floating top bar with session selector, collapsible thinking and tool traces (default collapsed, titles show real commands), icon quick strip, input group with attachments and model panel.
- **Model panel**: provider-filtered model list with search, multi-level effort slider using native wire values (`off` … `max`), and sub-agent switch.
- **Appearance settings**: light/dark/system mode, Monet wallpaper accent toggle and pure-black option, curated color swatches plus custom HSV picker, UI scale and corner radius sliders, body/command font controls, progressive blur strength, global back gesture and predictive back toggles, reduced motion. Changes apply app-wide immediately and persist locally.
- **Dual-pane workspace**: three-part MT-style dual-pane file browser (sample data) with cross-pane copy and send-to-conversation attachments.
- **Session drawer & pet**: side drawer with real destinations; a small penguin sprite companion on empty new sessions (scarf follows theme accent).

## Build

Builds and unit tests run in GitHub Actions (`.github/workflows/build.yml`).

- `lazy-shell-release-apk` — signed, R8-minified release APK (recommended; fixed CI signing certificate via GitHub Secrets for in-place updates).
- `lazy-shell-debug-apk` — debug build.

## License

GPL-3.0 (`LICENSE`). Bundled third-party asset notices under `app/src/main/assets/licenses/` (Lucide icons ISC, IBM Plex Mono SIL OFL-1.1). Runtime component and blur libraries retain their respective licenses (Compose Unstyled MIT, Haze Apache-2.0, shadcn/ui MIT anatomy reference).
