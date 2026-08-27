package com.lixiaoniu.adbplugintools.toolwindow

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.ui.content.ContentFactory

class AdbToolWindowFactory : ToolWindowFactory, DumbAware {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = AdbOutputPanel()
        val content = ContentFactory.getInstance()
            .createContent(panel, "Output", false)
        toolWindow.contentManager.addContent(content)
        project.putUserData(AdbOutputPanel.KEY, panel)
    }

    override fun shouldBeAvailable(project: Project): Boolean = true

    companion object {
        /**
         * Activate the tool window on EDT (required), then return the panel.
         * Safe to call from any thread.
         */
        fun getOutputPanel(project: Project): AdbOutputPanel? {
            // activate() triggers createToolWindowContent() which stores the panel in UserData.
            // Must use invokeAndWait so the panel is available when we read it below.
            ApplicationManager.getApplication().invokeAndWait {
                ToolWindowManager.getInstance(project)
                    .getToolWindow("ADB Output")
                    ?.activate(null)
            }
            return project.getUserData(AdbOutputPanel.KEY)
        }
    }
}
