package com.lixiaoniu.adbplugintools.actions.app

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService

/**
 * Detects the current foreground app's package name and runs
 * `adb uninstall <package>` after user confirmation.
 */
class UninstallCurrentAppAction : AdbBaseAction(
    "Uninstall Current App",
    "Detect foreground app → adb uninstall <package>"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        val pkg = adbService.detectForegroundPackage(deviceSerial)
        if (pkg == null) {
            notify(project, "Could not detect foreground app. Is a device app in focus?", NotificationType.WARNING)
            return
        }

        var confirmed = false
        ApplicationManager.getApplication().invokeAndWait {
            val choice = Messages.showOkCancelDialog(
                project,
                "Uninstall  $pkg  from $deviceSerial?",
                "Uninstall Current App",
                "Uninstall",
                "Cancel",
                Messages.getWarningIcon()
            )
            confirmed = (choice == Messages.OK)
        }
        if (!confirmed) return

        val result = adbService.runCommand("uninstall", pkg, deviceSerial = deviceSerial)
        if (result.stdout.contains("Success", ignoreCase = true)) {
            notify(project, "Uninstalled $pkg from $deviceSerial.")
        } else {
            val msg = result.stdout.ifBlank { result.stderr }
            notify(project, "Uninstall failed: $msg", NotificationType.ERROR)
        }
    }
}
