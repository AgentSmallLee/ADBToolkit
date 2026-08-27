package com.lixiaoniu.adbplugintools.actions.app

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import java.io.File

/**
 * Detects the current foreground app's package name, locates its APK on the
 * device via `pm path`, pulls it to a temp file, then runs `adb install -r`.
 */
class InstallCurrentAppAction : AdbBaseAction(
    "Reinstall Current App",
    "Detect foreground app → pull APK from device → adb install -r"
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
                "Reinstall  $pkg  on $deviceSerial?",
                "Reinstall Current App",
                "Reinstall",
                "Cancel",
                Messages.getQuestionIcon()
            )
            confirmed = (choice == Messages.OK)
        }
        if (!confirmed) return

        notify(project, "Locating APK for $pkg…")

        // ── 3. Get APK path on device via `pm path` ───────────────────────
        // Output example: "package:/data/app/~~xyz/com.example-1/base.apk"
        val pathResult = adbService.runCommand(
            "shell", "pm", "path", pkg,
            deviceSerial = deviceSerial
        )
        val remotePath = pathResult.stdout.trim()
            .removePrefix("package:")
            .trim()
        if (remotePath.isBlank()) {
            notify(project, "Could not find APK path for $pkg: ${pathResult.stderr}", NotificationType.ERROR)
            return
        }

        // ── 4. Pull APK to temp file ──────────────────────────────────────
        val tempApk = File.createTempFile("adb_reinstall_", ".apk")
        try {
            notify(project, "Pulling APK from $remotePath…")
            val pullResult = adbService.runCommand(
                "pull", remotePath, tempApk.absolutePath,
                deviceSerial = deviceSerial
            )
            if (!pullResult.success && !tempApk.exists()) {
                notify(project, "Pull failed: ${pullResult.stderr}", NotificationType.ERROR)
                return
            }

            // ── 5. Install ────────────────────────────────────────────────
            notify(project, "Installing ${tempApk.name} on $deviceSerial…")
            val installResult = adbService.runCommand(
                "install", "-r", tempApk.absolutePath,
                deviceSerial = deviceSerial,
                timeoutSeconds = 120
            )
            if (installResult.stdout.contains("Success", ignoreCase = true)) {
                notify(project, "Reinstalled $pkg successfully.")
            } else {
                val msg = installResult.stdout.ifBlank { installResult.stderr }
                notify(project, "Install failed: $msg", NotificationType.ERROR)
            }
        } finally {
            tempApk.delete()
        }
    }
}
