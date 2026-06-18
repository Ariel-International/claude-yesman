package com.arielinternational.yesman

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.MutableProperty
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.panel
import javax.swing.JComponent

/**
 * Settings page: Settings/Preferences -> Tools -> Claude YesMan.
 *
 * One control per option. `defaultMode` is a radio group because the modes are
 * mutually exclusive (all write the same JSON key); the dangerous-prompt flag is
 * an independent checkbox.
 *
 * Uses the Kotlin UI DSL's native `radioButton`/`checkBox` builders rather than
 * raw Swing components passed to `cell(...)`. Raw cells are accepted by the DSL
 * but lay out inconsistently across platform versions — which is why the page
 * showed up empty. The native builders also wire selection state for us.
 */
class YesManConfigurable(private val project: Project) : Configurable {

    private val state = YesManState.of(project)

    // Working copy edited by the UI; committed to state only on apply().
    private var pendingMode: DefaultMode = state.defaultMode
    private var pendingSkipDangerous: Boolean = state.skipDangerousPrompt

    // The DSL panel. Its bindings only flush to the backing properties when the
    // panel's own apply()/reset()/isModified() run — so we retain it and delegate
    // to it. Building the panel without delegating (the previous bug) meant the
    // radio group never wrote pendingMode back, so defaultMode was never saved.
    private var dialogPanel: DialogPanel? = null

    override fun getDisplayName(): String = "Claude YesMan"

    override fun createComponent(): JComponent {
        val p = panel {
            buttonsGroup("Permission default mode (.claude/settings.local.json)") {
                DefaultMode.entries.forEach { mode ->
                    row {
                        radioButton(mode.label, mode)
                    }
                }
            }.bind(
                MutableProperty({ pendingMode }, { pendingMode = it }),
                DefaultMode::class.java,
            )

            group("Other options") {
                row {
                    checkBox("Skip the dangerous-mode permission prompt")
                        .bindSelected({ pendingSkipDangerous }, { pendingSkipDangerous = it })
                }
            }
        }
        dialogPanel = p
        return p
    }

    override fun isModified(): Boolean =
        // Ask the panel directly — it tracks unflushed UI edits against the
        // backing properties. (Don't flush here: isModified is a pure query the
        // IDE polls to enable the Apply button.)
        dialogPanel?.isModified() ?: false

    override fun apply() {
        dialogPanel?.apply()  // flush UI selections into pendingMode / pendingSkipDangerous
        state.defaultMode = pendingMode
        state.skipDangerousPrompt = pendingSkipDangerous
        YesManApplier.apply(project)
    }

    override fun reset() {
        pendingMode = state.defaultMode
        pendingSkipDangerous = state.skipDangerousPrompt
        dialogPanel?.reset()
    }

    override fun disposeUIResources() {
        dialogPanel = null
    }
}
