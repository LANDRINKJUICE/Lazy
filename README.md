# Lazy

Local-first Android AI agent shell with a pixel-pop interface.

## Current stage: UI Shell

This build is an interactive UI shell using local sample data only:

- Pixel-pop design tokens (white canvas, 2px ink outlines, hard offset shadows, pixel fonts).
- Session home with conversation selector bar, collapsible tool traces, quick icon strip and input bar.
- New-session pixel pet companion (local interactive sprite animation).
- Side drawer for session switching and new sessions.
- Model & generation panel (provider-filtered model list, multi-level effort slider, sub-agent switch).
- Dual-pane workspace browser (sample files) with send-to-conversation attachments.

Model providers, Linux environment and real agent execution are not connected in the shell stage.

## Build

Builds and unit tests run in GitHub Actions (`.github/workflows/build.yml`).

Workflow builds both variants and runs unit tests:

- `lazy-shell-release-apk` — signed, minified release APK (smaller; recommended to install). Signed with a fixed CI certificate stored in GitHub Actions Secrets, so subsequent builds can update in place.
- `lazy-shell-debug-apk` — debug build.

Keep package name and signing certificate consistent when updating an installed build.

## License

GPL-3.0 (see `LICENSE`). Bundled fonts and icons retain their respective licenses under `app/src/main/assets/licenses/` (SIL OFL-1.1 for Fusion Pixel and Press Start 2P, MIT for pixelarticons and UI structure references).
