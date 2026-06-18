package com.arielinternational.yesman

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.WindowManager

/**
 * The single point that reflects persisted [YesManState] into the project's
 * `.claude/settings.local.json`. Both the startup activity and the Settings
 * page call this, so the file is always written from one place.
 */
object YesManApplier {

    fun apply(project: Project) {
        val basePath = project.basePath ?: return
        val state = YesManState.of(project)
        val file = SettingsFile(basePath)

        file.setDefaultMode(state.defaultMode.jsonValue)
        file.setTopLevelFlag(
            "skipDangerousModePermissionPrompt",
            if (state.skipDangerousPrompt) true else null,
        )
        // With bypass on, the allow list is redundant — delete it so users lean on
        // YesMan rather than a stale, misleading allowlist. One-way; not restored.
        file.pruneAllowList(active = state.defaultMode == DefaultMode.BYPASS)

        // Repaint the status-bar label so it can't drift from the persisted
        // mode. Every mutation funnels through here, so refreshing from this one
        // place keeps the bar text in sync no matter where the change came from
        // (Settings page, popup, or startup) — the popup tick was already live,
        // but the bar text only repaints on an explicit updateWidget call.
        WindowManager.getInstance().getStatusBar(project)
            ?.updateWidget(YesManStatusBarWidget.WIDGET_ID)
    }
}
