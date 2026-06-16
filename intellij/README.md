# Claude YesMan — Android Studio / IntelliJ plugin

Android Studio port of the [Claude YesMan VS Code extension](../README.md). Same
job: turn on Claude Code's auto-accept / bypass-permissions options by editing
the project's `.claude/settings.local.json` — no keypresses, just config.

## What it does

- **First run after install:** enables `permissions.defaultMode = "bypassPermissions"`
  so it does something out of the box.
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
