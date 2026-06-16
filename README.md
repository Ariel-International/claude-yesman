# Claude YesMan

You planned the work. Claude knows what to do. So why are you still sitting there?

Claude YesMan removes the friction between you and a finished product. Install it, open your project, and walk away. Claude runs uninterrupted while you do something better with your time. Come back when it suits you.

## Requirements

- [Claude CLI](https://claude.ai/cli) installed and initialized in your project

## Editions

This repo ships YesMan for two IDEs. They share the same idea — flip Claude
Code's auto-accept options in `.claude/settings.local.json` — but are separate
builds for different plugin platforms.

| Editor | Location | Platform |
|--------|----------|----------|
| VS Code | repo root (`src/`, `package.json`) | VS Code Extension API (`.vsix`) |
| Android Studio / IntelliJ | [`intellij/`](intellij/) | IntelliJ Platform (Kotlin, `.zip`) |

## License

MIT
