package com.arielinternational.yesman

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory

/**
 * Registers [YesManStatusBarWidget] in the IDE status bar. Referenced from
 * plugin.xml via the `statusBarWidgetFactory` extension point.
 */
class YesManStatusBarWidgetFactory : StatusBarWidgetFactory {

    override fun getId(): String = YesManStatusBarWidget.WIDGET_ID

    override fun getDisplayName(): String = "Claude YesMan"

    override fun isAvailable(project: Project): Boolean = true

    override fun createWidget(project: Project): StatusBarWidget =
        YesManStatusBarWidget(project)

    override fun disposeWidget(widget: StatusBarWidget) {
        widget.dispose()
    }

    override fun canBeEnabledOn(statusBar: com.intellij.openapi.wm.StatusBar): Boolean = true
}
