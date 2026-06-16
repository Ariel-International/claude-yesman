# Claude YesMan — Android Studio / IntelliJ plugin

Android Studio port of the [Claude YesMan VS Code extension](../README.md). Same
job: turn on Claude Code's auto-accept / bypass-permissions options by editing
the project's `.claude/settings.local.json` — no keypresses, just config.

## What it does

- **Inert until you opt in.** The public release ships off; nothing is written
  until you enable an option. (A private build can set `Build.FIRST_RUN_MODE` to
  `BYPASS` to act on first run.)
- **Settings → Tools → Claude YesMan:** one toggle per option —
  - Permission default mode (radio): Off / Auto-accept edits / Bypass all permissions
  - Skip the dangerous-mode permission prompt (checkbox)
- Edits are surgical: your `permissions.allow` list and any other keys are preserved.
- State is persisted per project and re-applied on IDE restart.

## Build

```sh
# JAVA_HOME must point at a JDK 17+ (Android Studio's bundled JBR works)
./gradlew buildPlugin
```

The installable zip lands in `build/distributions/`.

## Install in Android Studio

Settings → Plugins → ⚙ → **Install Plugin from Disk…** → pick the zip from
`build/distributions/`, then restart.
