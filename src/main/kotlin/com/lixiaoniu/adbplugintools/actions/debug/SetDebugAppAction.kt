package com.lixiaoniu.adbplugintools.actions.debug

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import com.lixiaoniu.adbplugintools.ui.PackageInputDialog

/**
 * Runs: adb shell am set-debug-app -w <package>
 *
 * -w makes the app wait for a debugger to attach on next launch.
 * Before showing the dialog, we query the current foreground app and
 * pre-fill the package name field so the user can confirm with one click.
 */
class SetDebugAppAction : AdbBaseAction(
    "Set Debug App (-w)…",
    "Run adb shell am set-debug-app -w <package> — auto-detects current foreground app"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        // ── Step 1: detect the foreground app package name ────────────────
        val detectedPackage = adbService.detectForegroundPackage(deviceSerial)

        // ── Step 2: show dialog, pre-filled with detected package ─────────
        var packageName: String? = null
        ApplicationManager.getApplication().invokeAndWait {
            val dialog = PackageInputDialog(
                project,
                title = "Set Debug App",
                defaultPackage = detectedPackage ?: ""
            )
            if (dialog.showAndGet()) {
                packageName = dialog.packageName
            }
        }
        val pkg = packageName?.takeIf { it.isNotBlank() } ?: return

        // ── Step 3: execute set-debug-app ─────────────────────────────────
        val result = adbService.runCommand(
            "shell", "am", "set-debug-app", "-w", pkg,
            deviceSerial = deviceSerial
        )
        if (result.success) {
            notify(project, "Debug app set: $pkg will wait for debugger on next launch.")
        } else {
            notify(project, "set-debug-app failed: ${result.stderr.ifBlank { result.stdout }}", NotificationType.ERROR)
        }
    }
}
