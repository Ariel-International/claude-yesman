package com.arielinternational.yesman

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.panel
import javax.swing.ButtonGroup
import javax.swing.JComponent
import javax.swing.JCheckBox
import javax.swing.JRadioButton

/**
 * Settings page: Settings/Preferences -> Tools -> Claude YesMan.
 *
 * One control per option. `defaultMode` is a radio group because acceptEdits
 * and bypassPermissions are mutually exclusive (both write the same JSON key);
 * the dangerous-prompt flag is an independent checkbox.
 */
class YesManConfigurable(private val project: Project) : Configurable {

    private val state = YesManState.of(project)

    private val radios: Map<DefaultMode, JRadioButton> =
        DefaultMode.entries.associateWith { JRadioButton(it.label) }
    private val skipDangerousCheck = JCheckBox("Skip the dangerous-mode permission prompt")

    override fun getDisplayName(): String = "Claude YesMan"

    override fun createComponent(): JComponent {
        val group = ButtonGroup()
        radios.values.forEach(group::add)
        reset()
        return panel {
            group("Permission default mode (.claude/settings.local.json)") {
                DefaultMode.entries.forEach { mode ->
                    row { cell(radios.getValue(mode)) }
                }
            }
            group("Other options") {
                row { cell(skipDangerousCheck) }
            }
        }
    }

    override fun isModified(): Boolean =
        selectedMode() != state.defaultMode || skipDangerousCheck.isSelected != state.skipDangerousPrompt

    override fun apply() {
        state.defaultMode = selectedMode()
        state.skipDangerousPrompt = skipDangerousCheck.isSelected
        YesManApplier.apply(project)
    }

    override fun reset() {
        radios.getValue(state.defaultMode).isSelected = true
        skipDangerousCheck.isSelected = state.skipDangerousPrompt
    }

    private fun selectedMode(): DefaultMode =
        radios.entries.first { it.value.isSelected }.key
}
