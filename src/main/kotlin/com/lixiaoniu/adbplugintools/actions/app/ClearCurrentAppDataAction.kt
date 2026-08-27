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
 * `adb shell pm clear <package>` after user confirmation.
 */
class ClearCurrentAppDataAction : AdbBaseAction(
    "Clear Current App Data",
    "Detect foreground app → adb shell pm clear <package>"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        // ── 1. Detect foreground package ──────────────────────────────────
        val pkg = adbService.detectForegroundPackage(deviceSerial)
        if (pkg == null) {
            notify(project, "Could not detect foreground app. Is a device app in focus?", NotificationType.WARNING)
            return
        }

        // ── 2. Confirm with user ──────────────────────────────────────────
        var confirmed = false
        ApplicationManager.getApplication().invokeAndWait {
            val choice = Messages.showOkCancelDialog(
                project,
                "Clear all data for  $pkg  on $deviceSerial?\nThis cannot be undone.",
                "Clear Current App Data",
                "Clear",
                "Cancel",
                Messages.getWarningIcon()
            )
            confirmed = (choice == Messages.OK)
        }
        if (!confirmed) return

        // ── 3. Run pm clear ───────────────────────────────────────────────
        val result = adbService.runCommand(
            "shell", "pm", "clear", pkg,
            deviceSerial = deviceSerial
        )
        if (result.stdout.contains("Success", ignoreCase = true)) {
            notify(project, "App data cleared for $pkg.")
        } else {
            val msg = result.stdout.ifBlank { result.stderr }
            notify(project, "Clear data failed: $msg", NotificationType.ERROR)
        }
    }
}
