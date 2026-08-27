package com.lixiaoniu.adbplugintools.actions.capture

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

class TakeScreenshotAction : AdbBaseAction(
    "Take Screenshot…",
    "Capture screen via adb exec-out screencap and save locally"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        var outputFile: File? = null
        ApplicationManager.getApplication().invokeAndWait {
            val chooser = JFileChooser().apply {
                dialogTitle = "Save Screenshot As…"
                selectedFile = File("screenshot_${System.currentTimeMillis()}.png")
                fileFilter = FileNameExtensionFilter("PNG Images (*.png)", "png")
            }
            if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                outputFile = chooser.selectedFile
            }
        }
        val file = outputFile ?: return

        notify(project, "Capturing screenshot from $deviceSerial…")

        // exec-out screencap -p writes raw PNG bytes to stdout — use binary variant
        val (exitCode, bytes) = adbService.runCommandBinary(
            "exec-out", "screencap", "-p",
            deviceSerial = deviceSerial
        )
        if (exitCode == 0 && bytes.isNotEmpty()) {
            file.writeBytes(bytes)
            notify(project, "Screenshot saved to ${file.absolutePath}")
        } else {
            notify(project, "Screenshot failed: empty output or non-zero exit ($exitCode)", NotificationType.ERROR)
        }
    }
}
