package com.lixiaoniu.adbplugintools.actions.shell

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.lixiaoniu.adbplugintools.services.AdbService
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

/**
 * Kills and restarts the ADB server. Does not require a connected device.
 */
class RestartAdbServerAction : AnAction("Restart ADB Server", "Run adb kill-server then adb start-server", null) {

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val adbService = AdbService.getInstance()

        ProgressManager.getInstance().run(
            object : Task.Backgroundable(project, "ADB: restarting server…", false) {
                override fun run(indicator: ProgressIndicator) {
                    runBlocking {
                        indicator.text = "Killing ADB server…"
                        adbService.runCommand("kill-server")
                        delay(500)
                        indicator.text = "Starting ADB server…"
                        val startResult = adbService.runCommand("start-server")
                        ApplicationManager.getApplication().invokeLater {
                            NotificationGroupManager.getInstance()
                                .getNotificationGroup("ADB Plugin Tools")
                                .createNotification(
                                    "ADB Toolkit",
                                    if (startResult.success || startResult.stderr.isBlank())
                                        "ADB server restarted successfully."
                                    else
                                        "Restart may have issues: ${startResult.stderr}",
                                    NotificationType.INFORMATION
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
