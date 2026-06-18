package com.arielinternational.yesman

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.ListPopup
import com.intellij.openapi.ui.popup.PopupStep
import com.intellij.openapi.ui.popup.util.BaseListPopupStep
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidget.MultipleTextValuesPresentation
import com.intellij.util.Consumer
import java.awt.event.MouseEvent

/**
 * Status-bar widget giving the IntelliJ/Android Studio port the same one-click
 * mode control the VS Code edition has. Shows the current [DefaultMode] as text;
 * clicking opens a popup to pick a mode, which is committed through the same
 * [YesManApplier.apply] path the Settings page uses — so there's still exactly
 * one place that writes `.claude/settings.local.json`.
 */
class YesManStatusBarWidget(private val project: Project) :
    StatusBarWidget, MultipleTextValuesPresentation {

    private var statusBar: StatusBar? = null

    override fun ID(): String = WIDGET_ID

    override fun install(statusBar: StatusBar) {
        this.statusBar = statusBar
    }

    override fun dispose() {
        statusBar = null
    }

    override fun getPresentation(): StatusBarWidget.WidgetPresentation = this

    // ── presentation ─────────────────────────────────────────────────────────

    override fun getSelectedValue(): String {
        val mode = YesManState.of(project).defaultMode
        return "YesMan: ${mode.shortLabel}"
    }

    override fun getTooltipText(): String =
        "Claude YesMan — ${YesManState.of(project).defaultMode.label}\nClick to change mode"

    override fun getPopupStep(): ListPopup {
        val current = YesManState.of(project).defaultMode
        val step = object : BaseListPopupStep<DefaultMode>("Claude YesMan mode", DefaultMode.entries) {
            override fun getTextFor(value: DefaultMode): String =
                (if (value == current) "✓ " else "  ") + value.label

            override fun onChosen(selectedValue: DefaultMode, finalChoice: Boolean): PopupStep<*>? {
                if (finalChoice && selectedValue != current) {
                    val state = YesManState.of(project)
                    state.defaultMode = selectedValue
                    YesManApplier.apply(project) // repaints the bar for us
                }
                return FINAL_CHOICE
            }
        }
        return JBPopupFactory.getInstance().createListPopup(step)
    }

    override fun getClickConsumer(): Consumer<MouseEvent>? = null

    companion object {
        const val WIDGET_ID = "ClaudeYesManWidget"
    }
}

/** Short text for the status bar — full labels are too long for the bar. */
private val DefaultMode.shortLabel: String
    get() = when (this) {
        DefaultMode.OFF -> "Off"
        DefaultMode.ACCEPT_EDITS -> "Edits"
        DefaultMode.BYPASS -> "Bypass"
    }
