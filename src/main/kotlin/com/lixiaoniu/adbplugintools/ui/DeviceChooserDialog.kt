package com.lixiaoniu.adbplugintools.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import com.lixiaoniu.adbplugintools.services.AdbService
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.JComponent
import javax.swing.JPanel

class DeviceChooserDialog(
    project: Project,
    private val devices: List<AdbService.Device>
) : DialogWrapper(project) {

    private val list = JBList(devices.map { it.displayName })

    var selectedDevice: AdbService.Device? = null
        private set

    init {
        title = "Select ADB Device"
        setOKButtonText("Select")
        init()
        list.selectedIndex = 0
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout(0, 8))
        panel.preferredSize = Dimension(420, 200)
        panel.add(
            JBLabel("Multiple devices connected. Choose one:"),
            BorderLayout.NORTH
        )
        panel.add(JBScrollPane(list), BorderLayout.CENTER)
        return panel
    }

    override fun doOKAction() {
        selectedDevice = list.selectedIndex
            .takeIf { it >= 0 }
            ?.let { devices[it] }
        super.doOKAction()
    }

    // Persist dialog size across sessions
    override fun getDimensionServiceKey(): String = "AdbPluginTools.DeviceChooser"
}
