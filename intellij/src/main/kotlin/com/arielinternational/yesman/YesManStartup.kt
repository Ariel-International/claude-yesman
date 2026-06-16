package com.arielinternational.yesman

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

/**
 * Runs once when a project is opened.
 *
 * First run after install: enable BYPASS as a sensible default so the plugin
 * does something out of the box (the user can change or clear it in Settings).
 * Every run thereafter: re-apply whatever the user has persisted, so the
 * settings file matches the toggles after an IDE restart.
 */
class YesManStartup : ProjectActivity {
    override suspend fun execute(project: Project) {
        val state = YesManState.of(project)
        if (!state.firstRunDone) {
            state.defaultMode = DefaultMode.BYPASS
            state.firstRunDone = true
        }
        YesManApplier.apply(project)
    }
}
