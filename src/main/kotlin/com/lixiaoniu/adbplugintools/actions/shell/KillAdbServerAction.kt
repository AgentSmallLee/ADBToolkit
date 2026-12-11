package com.lixiaoniu.adbplugintools.actions.shell

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.notification.NotificationGroupManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.lixiaoniu.adbplugintools.services.AdbService
import kotlinx.coroutines.runBlocking

/**
 * Kills the ADB server. Does not require a connected device.
 */
class KillAdbServerAction : AnAction("Kill ADB Server", "Run adb kill-server", null) {

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val adbService = AdbService.getInstance()

        ProgressManager.getInstance().run(
            object : Task.Backgroundable(project, "ADB: killing server…", false) {
                override fun run(indicator: ProgressIndicator) {
                    runBlocking {
                        val result = adbService.runCommand("kill-server")
                        ApplicationManager.getApplication().invokeLater {
                            NotificationGroupManager.getInstance()
                                .getNotificationGroup("ADB Plugin Tools")
                                .createNotification(
                                    "ADB Toolkit",
                                    if (result.success || result.stderr.isBlank())
                                        "ADB server killed."
                                    else
                                        "Kill-server: ${result.stderr}",
                                    if (result.success) NotificationType.INFORMATION else NotificationType.WARNING
                                )
                                .notify(project)
                        }
                    }
                }
            }
        )
    }

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabled = event.project != null
    }

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}
