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

class DumpUiAction : AdbBaseAction(
    "Dump UI Hierarchy…",
    "Run uiautomator dump and save the XML to a local file"
) {
    companion object {
        private const val REMOTE_PATH = "/sdcard/window_dump.xml"
    }

    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        var outputFile: File? = null
        ApplicationManager.getApplication().invokeAndWait {
            val chooser = JFileChooser().apply {
                dialogTitle = "Save UI Dump As…"
                selectedFile = File("window_dump_${System.currentTimeMillis()}.xml")
                fileFilter = FileNameExtensionFilter("XML Files (*.xml)", "xml")
            }
            if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                outputFile = chooser.selectedFile
            }
        }
        val file = outputFile ?: return

        notify(project, "Dumping UI hierarchy from $deviceSerial…")

        // 1. Run uiautomator dump on the device
        val dumpResult = adbService.runCommand(
            "shell", "uiautomator", "dump", REMOTE_PATH,
            deviceSerial = deviceSerial
        )
        if (!dumpResult.success || dumpResult.stdout.contains("ERROR", ignoreCase = true)) {
            val msg = dumpResult.stdout.ifBlank { dumpResult.stderr }
            notify(project, "UI dump failed: $msg", NotificationType.ERROR)
            return
        }

        // 2. Pull the XML to the local path
        val pullResult = adbService.runCommand(
            "pull", REMOTE_PATH, file.absolutePath,
            deviceSerial = deviceSerial
        )
        if (pullResult.success || file.exists()) {
            adbService.runCommand("shell", "rm", REMOTE_PATH, deviceSerial = deviceSerial)
            notify(project, "UI hierarchy saved to ${file.absolutePath}")
        } else {
            notify(project, "Failed to pull dump: ${pullResult.stderr}", NotificationType.ERROR)
        }
    }
}
