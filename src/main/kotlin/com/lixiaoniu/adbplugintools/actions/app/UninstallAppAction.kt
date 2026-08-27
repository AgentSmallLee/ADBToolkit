package com.lixiaoniu.adbplugintools.actions.app

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import com.lixiaoniu.adbplugintools.ui.PackageInputDialog

class UninstallAppAction : AdbBaseAction(
    "Uninstall App…",
    "Enter a package name and uninstall it from the selected device"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        var packageName: String? = null
        ApplicationManager.getApplication().invokeAndWait {
            val dialog = PackageInputDialog(project, "Uninstall Application")
            if (dialog.showAndGet()) {
                packageName = dialog.packageName
            }
        }
        val pkg = packageName?.takeIf { it.isNotBlank() } ?: return

        val result = adbService.runCommand("uninstall", pkg, deviceSerial = deviceSerial)
        if (result.stdout.contains("Success", ignoreCase = true)) {
            notify(project, "Uninstalled $pkg from $deviceSerial")
        } else {
            val msg = result.stdout.ifBlank { result.stderr }
            notify(project, "Uninstall failed: $msg", NotificationType.ERROR)
        }
    }
}
