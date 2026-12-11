package com.smalllee.adbtoolkit.actions.base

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
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.smalllee.adbtoolkit.services.AdbService
import com.smalllee.adbtoolkit.ui.DeviceChooserDialog
import kotlinx.coroutines.runBlocking

/**
 * Base class for all ADB actions.
 *
 * Handles device resolution:
 *  - 0 devices → warning dialog
 *  - 1 device  → fast path, skips chooser
 *  - N devices → shows DeviceChooserDialog
 *
 * Subclasses only need to implement [performWithDevice].
 */
abstract class AdbBaseAction(
    text: String,
    description: String
) : AnAction(text, description, null) {

    private val log = Logger.getInstance(AdbBaseAction::class.java)

    /**
     * Called on a background thread once a device serial has been resolved.
     */
    abstract suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    )

    final override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val adbService = AdbService.getInstance()

        ProgressManager.getInstance().run(
            object : Task.Backgroundable(project, "SmallLee ADB Toolkit: resolving devices…", false) {
                override fun run(indicator: ProgressIndicator) {
                    try {
                        runBlocking {
                            val devices = adbService.listDevices()
                            when {
                                devices.isEmpty() -> ApplicationManager.getApplication().invokeLater {
                                    Messages.showWarningDialog(
                                        project,
                                        "No ADB devices connected.\nPlease connect a device or start an emulator.",
                                        "SmallLee ADB Toolkit"
                                    )
                                }

                                devices.size == 1 -> performWithDevice(
                                    event, project, devices[0].serial, adbService
                                )

                                else -> {
                                    var chosenSerial: String? = null
                                    ApplicationManager.getApplication().invokeAndWait {
                                        val dialog = DeviceChooserDialog(project, devices)
                                        if (dialog.showAndGet()) {
                                            chosenSerial = dialog.selectedDevice?.serial
                                        }
                                    }
                                    chosenSerial?.let { serial ->
                                        performWithDevice(event, project, serial, adbService)
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        log.error("ADB action failed", e)
                        val msg = when {
                            e is java.io.IOException && e.message?.contains("No such file") == true ->
                                "Cannot find adb binary.\n\n" +
                                "Please ensure Android SDK is configured in:\n" +
                                "File → Settings → Languages & Frameworks → Android SDK"
                            else -> "ADB command failed: ${e.message}"
                        }
                        notify(project, msg, NotificationType.ERROR)
                    }
                }
            }
        )
    }

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabled = event.project != null
    }

    // Required for 2024+ IntelliJ Platform: keep update() off the EDT
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    // ─── Notification helper ──────────────────────────────────────────────────

    protected fun notify(
        project: Project,
        message: String,
        type: NotificationType = NotificationType.INFORMATION
    ) {
        ApplicationManager.getApplication().invokeLater {
            NotificationGroupManager.getInstance()
                .getNotificationGroup("ADB Plugin Tools")
                .createNotification("SmallLee ADB Toolkit", message, type)
                .notify(project)
        }
    }
}
