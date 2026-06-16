package com.arielinternational.yesman

import com.intellij.openapi.project.Project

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
    }
}
