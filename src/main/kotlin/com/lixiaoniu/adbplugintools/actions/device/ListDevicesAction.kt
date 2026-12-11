package com.lixiaoniu.adbplugintools.actions.device

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.lixiaoniu.adbplugintools.services.AdbService
import com.lixiaoniu.adbplugintools.toolwindow.AdbToolWindowFactory
import kotlinx.coroutines.runBlocking

/**
 * Lists all connected ADB devices and displays them in the ADB Output tool window.
 * This action does NOT require a pre-selected device, so it does not extend AdbBaseAction.
 */
class ListDevicesAction : AnAction("List Connected Devices", "Run adb devices and show the device list", null) {

    private val log = Logger.getInstance(ListDevicesAction::class.java)

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val adbService = AdbService.getInstance()

        ProgressManager.getInstance().run(
            object : Task.Backgroundable(project, "ADB: listing devices…", false) {
                override fun run(indicator: ProgressIndicator) {
                    try {
                        val panel = AdbToolWindowFactory.getOutputPanel(project) ?: return

                        runBlocking {
                            val devices = adbService.listDevices()
                            val sb = StringBuilder()
                            sb.appendLine("=== Connected ADB Devices ===")
                            if (devices.isEmpty()) {
                                sb.appendLine("No devices connected.")
                            } else {
                                devices.forEach { d ->
                                    sb.appendLine("  ${d.displayName}  [${d.state}]")
                                }
                            }
                            sb.appendLine()
                            // Also show raw `adb devices` output
                            val raw = adbService.runCommand("devices", "-l")
                            sb.appendLine("Raw output:")
                            sb.append(raw.stdout)
                            panel.showText(sb.toString())
                        }
                    } catch (e: Exception) {
                        log.error("List devices failed", e)
                        ApplicationManager.getApplication().invokeLater {
                            NotificationGroupManager.getInstance()
                                .getNotificationGroup("ADB Plugin Tools")
                                .createNotification(
                                    "ADB Toolkit",
                                    "Failed to list devices: ${e.message}",
                                    NotificationType.ERROR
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
