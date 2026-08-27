package com.lixiaoniu.adbplugintools.actions.app

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

class InstallApkAction : AdbBaseAction(
    "Install APK…",
    "Choose an APK file and install it on the selected device"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        var apkFile: File? = null
        ApplicationManager.getApplication().invokeAndWait {
            val chooser = JFileChooser().apply {
                dialogTitle = "Select APK File"
                fileFilter = FileNameExtensionFilter("APK Files (*.apk)", "apk")
                isMultiSelectionEnabled = false
            }
            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                apkFile = chooser.selectedFile
            }
        }
        val file = apkFile ?: return

        notify(project, "Installing ${file.name} on $deviceSerial…")

        val result = adbService.runCommand(
            "install", "-r", file.absolutePath,
            deviceSerial = deviceSerial,
            timeoutSeconds = 120
        )
        if (result.success && result.stdout.contains("Success", ignoreCase = true)) {
            notify(project, "Successfully installed ${file.name}")
        } else {
            val msg = result.stdout.ifBlank { result.stderr }
            notify(project, "Install failed: $msg", NotificationType.ERROR)
        }
    }
}
