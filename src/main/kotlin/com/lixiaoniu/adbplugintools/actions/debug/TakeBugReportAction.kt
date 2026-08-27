package com.lixiaoniu.adbplugintools.actions.debug

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import java.io.File
import javax.swing.JFileChooser

class TakeBugReportAction : AdbBaseAction(
    "Take Bug Report…",
    "Run adb bugreport and save to a file"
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
                dialogTitle = "Save Bug Report As…"
                selectedFile = File("bugreport_${System.currentTimeMillis()}.zip")
            }
            if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                outputFile = chooser.selectedFile
            }
        }
        val file = outputFile ?: return

        notify(project, "Generating bug report on $deviceSerial… this may take a moment.")

        val result = adbService.runCommand(
            "bugreport", file.absolutePath,
            deviceSerial = deviceSerial,
            timeoutSeconds = 300
        )
        if (result.success || file.exists()) {
            notify(project, "Bug report saved to ${file.absolutePath}")
        } else {
            notify(project, "Bug report failed: ${result.stderr}", NotificationType.ERROR)
        }
    }
}
