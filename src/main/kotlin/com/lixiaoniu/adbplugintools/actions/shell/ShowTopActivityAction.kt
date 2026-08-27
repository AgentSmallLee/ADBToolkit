package com.lixiaoniu.adbplugintools.actions.shell

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import com.lixiaoniu.adbplugintools.toolwindow.AdbToolWindowFactory

class ShowTopActivityAction : AdbBaseAction(
    "Show Top Activity",
    "Display the currently focused Activity"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        val result = adbService.runCommand(
            "shell", "dumpsys", "activity", "activities",
            deviceSerial = deviceSerial
        )
        if (!result.success) {
            notify(project, "Command failed: ${result.stderr}", NotificationType.ERROR)
            return
        }

        // Extract mCurrentFocus or mResumedActivity line
        val focusLine = result.stdout.lines()
            .firstOrNull { it.contains("mCurrentFocus") || it.contains("mFocusedApp") }
            ?.trim()
            ?: "Could not determine top activity"

        val panel = AdbToolWindowFactory.getOutputPanel(project)
        if (panel != null) {
            panel.showText("=== Top Activity on $deviceSerial ===\n\n$focusLine")
        } else {
            notify(project, focusLine)
        }
    }
}
