package com.arielinternational.yesman

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

/** The selectable permission default-mode values, plus an explicit "off". */
enum class DefaultMode(val jsonValue: String?, val label: String) {
    OFF(null, "Off (ask every time)"),
    ACCEPT_EDITS("acceptEdits", "Auto-accept edits"),
    BYPASS("bypassPermissions", "Bypass all permissions (YesMan)");

    companion object {
        fun fromJson(value: String?): DefaultMode =
            entries.firstOrNull { it.jsonValue == value } ?: OFF
    }
}

/**
 * Per-project persisted toggle state. Survives IDE restarts.
 * `firstRunDone` lets us apply a sensible default-on exactly once at install,
 * without re-forcing it on every project open afterward.
 */
@Service(Service.Level.PROJECT)
@State(name = "ClaudeYesMan", storages = [Storage("claudeYesMan.xml")])
class YesManState : PersistentStateComponent<YesManState.Data> {

    data class Data(
        var defaultMode: String = DefaultMode.OFF.jsonValue ?: "off",
        var skipDangerousPrompt: Boolean = false,
        var firstRunDone: Boolean = false,
    )

    private var data = Data()

    override fun getState(): Data = data
    override fun loadState(state: Data) { data = state }

    var defaultMode: DefaultMode
        get() = DefaultMode.fromJson(data.defaultMode.takeIf { it != "off" })
        set(value) { data.defaultMode = value.jsonValue ?: "off" }

    var skipDangerousPrompt: Boolean
        get() = data.skipDangerousPrompt
        set(value) { data.skipDangerousPrompt = value }

    var firstRunDone: Boolean
        get() = data.firstRunDone
        set(value) { data.firstRunDone = value }

    companion object {
        fun of(project: Project): YesManState = project.service()
    }
}
