package com.lixiaoniu.adbplugintools.actions.device

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.*

class RebootDeviceAction : AdbBaseAction(
    "Reboot Device…",
    "Reboot the selected device (normal / recovery / bootloader)"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        var mode: String? = null
        ApplicationManager.getApplication().invokeAndWait {
            mode = showModeDialog(project)
        }
        val rebootMode = mode ?: return

        val args = when (rebootMode) {
            "recovery"   -> arrayOf("reboot", "recovery")
            "bootloader" -> arrayOf("reboot", "bootloader")
            else         -> arrayOf("reboot")
        }

        val result = adbService.runCommand(*args, deviceSerial = deviceSerial)
        if (result.success || result.stdout.isBlank() && result.stderr.isBlank()) {
            notify(project, "Reboot ($rebootMode) command sent to $deviceSerial")
        } else {
            notify(project, "Reboot failed: ${result.stderr}", NotificationType.ERROR)
        }
    }

    private fun showModeDialog(project: Project): String? {
        val dialog = object : DialogWrapper(project) {
            private val group = ButtonGroup()
            val normalBtn     = JRadioButton("Normal", true)
            val recoveryBtn   = JRadioButton("Recovery")
            val bootloaderBtn = JRadioButton("Bootloader")

            init {
                title = "Reboot Device"
                setOKButtonText("Reboot")
                group.add(normalBtn)
                group.add(recoveryBtn)
                group.add(bootloaderBtn)
                init()
            }

            override fun createCenterPanel(): JComponent {
                val panel = JPanel(BorderLayout(0, 8))
                panel.preferredSize = Dimension(260, 120)
                panel.add(JBLabel("Select reboot mode:"), BorderLayout.NORTH)
                val radioPanel = JPanel()
                radioPanel.layout = BoxLayout(radioPanel, BoxLayout.Y_AXIS)
                radioPanel.add(normalBtn)
                radioPanel.add(recoveryBtn)
                radioPanel.add(bootloaderBtn)
                panel.add(radioPanel, BorderLayout.CENTER)
                return panel
            }

            fun selectedMode(): String = when {
                recoveryBtn.isSelected   -> "recovery"
                bootloaderBtn.isSelected -> "bootloader"
                else                     -> "normal"
            }
        }
        return if (dialog.showAndGet()) dialog.selectedMode() else null
    }
}
