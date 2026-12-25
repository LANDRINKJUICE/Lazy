# Lazy

Local-first Android AI agent shell — clean minimalist black & white / neutral palette.

## Current stage: UI Shell

Interactive shell driven by local sample data (model APIs and Linux runtime are not connected yet).

### Architecture & design system

A single upstream design and interaction system is applied consistently — macro layout blocks are composed by Lazy, while internal component spacing, typography, icon gaps, and gestures are left to upstream components:

- **Material 3 (`1.5.0`, via Compose BOM `2026.12.00`)**: official `Scaffold`, `TopAppBar`, `ListItem`, `ModalNavigationDrawer` / `NavigationDrawerItem`, `ModalBottomSheet`, `DropdownMenu`, `AlertDialog`, `Switch`, `Slider`, `SingleChoiceSegmentedButtonRow` / `SegmentedButton`, `FilterChip`, `InputChip`, `Button` / `IconButton`, `Card` / `Surface`, dividers, and default M3 `Typography` scale.
- **Navigation (`miuix-nav` `0.9.5-rc01`, Apache-2.0 upstream navigation engine used by KernelSU Manager)**: library-built-in `NavTransitions.MiuixDefault` transitions and finger-following predictive/swipe-back (`swipeDismiss`), `@Serializable` routes saved via `rememberNavBackStack`, no hand-written transition curves. Material 3 native `ModalBottomSheet` and `AlertDialog` manage their own overlays in separate windows so opening/closing an overlay never animates the page beneath it. Side drawer uses Material 3 `ModalNavigationDrawer` with edge-swipe disabled so back-edge swipes belong solely to back navigation.
- **Neutral pure grayscale color tokens**: pure black (`#000000`) / graphite (`#0D0D0D`) dark palette and white/neutral light palette with transparent `surfaceTint` (no blue/purple tint). Default accent is adaptive neutral black/white; optional color swatches and HSV custom picker recolor primary roles.
- **Typography**: default M3 `Typography` for UI; `IBM Plex Mono` for commands, paths, parameters and numeric readouts. Stroke icons are from Lucide.

### Appearance settings

Reachable from the top-right menu, bottom quick strip palette icon, or side drawer:

- Light / dark / follow-system mode, Monet wallpaper color switch, pure black background toggle.
- Color swatch chips ("黑白" neutral + presets) and custom HSV color dialog.
- UI scale and corner radius sliders.
- Body font (sans / mono) and command mono-font switch.
- Progressive blur toggle and blur strength slider (`Haze` glass blur on the top bar, enabled by default).
- Reduced motion switch.
- Settings persist locally and apply immediately.

## Build

Builds and unit tests run in GitHub Actions (`.github/workflows/build.yml`).

- `lazy-shell-release-apk` — signed, R8-minified release APK (recommended; fixed signing certificate for in-place updates).
- `lazy-shell-debug-apk` — debug build.

## License

GPL-3.0 (`LICENSE`). Bundled asset notices under `app/src/main/assets/licenses/` (Lucide icons ISC, IBM Plex Mono SIL OFL-1.1). AndroidX Material3 / Navigation3 Apache-2.0; Haze Apache-2.0.
