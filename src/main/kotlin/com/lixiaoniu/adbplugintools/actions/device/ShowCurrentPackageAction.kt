package com.lixiaoniu.adbplugintools.actions.device

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * Detects the current foreground app's package name and shows it in a dialog.
 * The user can copy it to clipboard with one click.
 */
class ShowCurrentPackageAction : AdbBaseAction(
    "Show Current App Package",
    "Detect and display the foreground app's package name"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        val pkg = adbService.detectForegroundPackage(deviceSerial)

        if (pkg == null) {
            notify(project, "Could not detect foreground app package name.", NotificationType.WARNING)
            return
        }

        ApplicationManager.getApplication().invokeLater {
            val dialog = object : DialogWrapper(project) {
                private val field = JBTextField(pkg, 36).apply { isEditable = false }

                init {
                    title = "Current App Package Name"
                    setOKButtonText("Copy")
                    setCancelButtonText("Close")
                    init()
                }

                override fun createCenterPanel(): JComponent {
                    val panel = JPanel(BorderLayout(0, 8))
                    panel.preferredSize = Dimension(420, 70)
                    panel.add(JBLabel("Package name:"), BorderLayout.NORTH)
                    panel.add(field, BorderLayout.CENTER)
                    return panel
                }

                override fun doOKAction() {
                    CopyPasteManager.getInstance().setContents(StringSelection(pkg))
                    super.doOKAction()
                }
            }

            if (dialog.showAndGet()) {
                notify(project, "Copied: $pkg")
            }
        }
    }
}
