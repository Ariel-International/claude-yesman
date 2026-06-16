package com.arielinternational.yesman

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

/**
 * Runs once when a project is opened.
 *
 * First run after install: apply [Build.FIRST_RUN_MODE]. The public Marketplace
 * build ships this as OFF (inert until the user opts in via Settings); private
 * builds can set it to BYPASS to act out of the box.
 * Every run thereafter: re-apply whatever the user has persisted, so the
 * settings file matches the toggles after an IDE restart.
 */
class YesManStartup : ProjectActivity {
    override suspend fun execute(project: Project) {
        val state = YesManState.of(project)
        if (!state.firstRunDone) {
            state.defaultMode = Build.FIRST_RUN_MODE
            state.firstRunDone = true
        }
        YesManApplier.apply(project)
    }
}
