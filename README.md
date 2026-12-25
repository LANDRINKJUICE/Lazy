# Lazy

Local-first Android AI agent built from scratch — a clean, monochrome-neutral shell for delegating tasks and watching an agent work.

## Current stage: Focused UI Shell (Session Home first)

The UI shell is being rebuilt cleanly from scratch, starting with **one polished session home screen** before expanding further UI piece by piece.

### Design language & component principles

A single, consistent visual specification drives layout, spacing, materials and motion:

- **Anatomy**: [shadcn/ui](https://github.com/shadcn-ui/ui) component structure and semantics (`MIT`).
- **Scale & neutrals**: [Tailwind CSS](https://tailwindcss.com/) spacing/size scale and `neutral` pure grayscale palette (chroma-zero, no blue/purple tint; default black/white adaptive accent).
- **Numbers, materials & motion**: [Microsoft Fluent 2 / Fluent UI tokens](https://github.com/microsoft/fluentui) motion curves, durations, corner radii and material layering (solid surfaces for persistent content, subtle glass blur reserved for floating panels/menus, dim scrim behind modal sheets).
- **Typography & icons**: System default sans-serif font for UI and system monospace font for commands/code (no bundled custom font files); [Lucide](https://lucide.dev/) stroke icons (`ISC`).
- **Components & gestures**: components are composed from upstream interaction primitives and animation APIs rather than custom hand-written gesture handlers; component micro-animations (press feedback, switch thumb travel, expand/collapse, sheet/dialog enter-exit) follow the shared Fluent motion spec.

### Session home layout (first milestone)

- **Top bar**: left menu button (`panel-left`) + left-aligned session title, mirrored right overflow button (`⋮`). Tapping `⋮` morphs the button itself into an anchored acrylic-glass floating card (official Compose `SharedTransitionLayout` + `sharedBounds` container transform with spring physics — button and card are one continuous object, the `⋮` icon fades away on open and returns on close, never a full-screen page).
- **Conversation stream**: user bubbles on the right, frameless assistant text, compact collapsible tool-command lines (command title visible by default, details expand in place) and a collapsed thinking row.
- **Quick action bar above composer**: a horizontally scrollable (`LazyRow`) row of uniform icon + label pills (`文件`, `模型`, `语音` by default). Built on a pluggable `QuickAction` registry with a single `StateFlow` source of truth. Users add or remove pills in a non-full-screen "自定义快捷栏" floating card (`+`/`−` in the feature pool) and long-press drag to reorder (both inside that card and directly on the bar); changes apply immediately with animated item transitions (`sh.calvin.reorderable` `3.1.0`, Apache-2.0) and persist locally.
- **Composer**: a slim outlined field with a `+` attachment button on the left (folder / system photo picker) and a default send (`↑`) button on the right. The `+` / right button positions never jump between states.
- **Non-blocking orthogonal states**:
  - The `语音` pill toggles voice dictation (transcribed text streams directly into the composer draft); voice capture and agent execution never compete for the same stop button.
  - The right composer button is driven only by agent execution state: send (`↑`) when idle, stop (`■`) while the agent is running.
  - Tapping `模型` opens an acrylic-glass bottom sheet with provider chips, model search/list, reasoning effort and sub-agent toggle; dismissing it leaves the underlying conversation untouched.

## Build

Builds and unit tests run in GitHub Actions (`.github/workflows/build.yml`); local development intentionally performs static checks only and does not run Gradle builds locally.

- `lazy-shell-release-apk` — signed, R8-minified release APK with a persistent signing certificate (in-place updates supported).
- `lazy-shell-debug-apk` — debug build.

## License

GPL-3.0 (`LICENSE`). Bundled icon notice under `app/src/main/assets/licenses/` (Lucide icons ISC). Third-party Kotlin libraries: Reorderable (Apache-2.0) and Haze (Apache-2.0). Typography uses system default fonts.
