package com.lixiaoniu.adbplugintools.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.lixiaoniu.adbplugintools.services.LogcatTimeRange
import java.awt.BorderLayout
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.swing.JButton
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JFileChooser
import javax.swing.JPanel

class LogcatExportDialog(project: Project, deviceSerial: String) : DialogWrapper(project) {
    data class Options(val range: LogcatTimeRange, val startTime: String?, val outputFile: File)

    private val rangeField = JComboBox(LogcatTimeRange.values())
    private val selectedRange: LogcatTimeRange
        get() = rangeField.selectedItem as LogcatTimeRange
    private val timeField = JBTextField(24).apply {
        emptyText.text = "12-08 10:00:00.000"
    }
    private val timeRow = FormBuilder.createFormBuilder()
        .addLabeledComponent("起始时间：", timeField)
        .panel
    private val directoryField = JBTextField(System.getProperty("user.home"), 36)
    private val rangeHint = JBLabel("格式：MM-dd HH:mm:ss.SSS，按设备本地时间填写")
    private val fileName = run {
        val serial = deviceSerial.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        "logcat_${serial}_${timestamp}_${UUID.randomUUID().toString().take(8)}.log"
    }

    val options: Options
        get() = Options(
            selectedRange,
            if (selectedRange == LogcatTimeRange.MANUAL) timeField.text else null,
            File(directoryField.text.trim(), fileName)
        )

    init {
        title = "导出 Logcat 日志"
        setOKButtonText("导出")
        rangeField.addActionListener {
            val range = selectedRange
            timeRow.isVisible = range == LogcatTimeRange.MANUAL
            rangeHint.text = when {
                range == LogcatTimeRange.MANUAL -> "格式：MM-dd HH:mm:ss.SSS，按设备本地时间填写"
                range.lookbackMinutes != null ->
                    "从设备当前时间向前推 ${range.lookbackMinutes} 分钟，导出该时间点之后的日志"
                else -> "导出设备当前保留的全部缓存日志"
            }
            timeRow.parent?.revalidate()
            timeRow.parent?.repaint()
        }
        init()
    }

    override fun createCenterPanel(): JComponent {
        val directoryPanel = JPanel(BorderLayout(8, 0)).apply {
            add(directoryField, BorderLayout.CENTER)
            add(JButton("选择…").apply {
                addActionListener {
                    val chooser = JFileChooser(directoryField.text.trim()).apply {
                        dialogTitle = "选择日志保存目录"
                        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                        isAcceptAllFileFilterUsed = false
                    }
                    if (chooser.showOpenDialog(directoryField) == JFileChooser.APPROVE_OPTION) {
                        directoryField.text = chooser.selectedFile.absolutePath
                    }
                }
            }, BorderLayout.EAST)
        }
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("日志范围：", rangeField)
            .addComponent(timeRow)
            .addComponent(rangeHint)
            .addLabeledComponent("保存目录：", directoryPanel)
            .addLabeledComponent("文件名：", JBLabel(fileName))
            .addComponent(JBLabel("仅导出设备仍保留的日志，已被覆盖的历史日志无法恢复。"))
            .panel
    }

    override fun doValidate(): ValidationInfo? {
        if (selectedRange == LogcatTimeRange.MANUAL) {
            LogcatTimeValidator.validate(timeField.text)?.let {
                return ValidationInfo(it, timeField)
            }
        }
        if (directoryField.text.isBlank()) return ValidationInfo("请选择保存目录", directoryField)
        val directory = File(directoryField.text.trim())
        if (!directory.isAbsolute || !directory.isDirectory) {
            return ValidationInfo("保存目录必须是已存在的绝对路径", directoryField)
        }
        if (!directory.canWrite()) return ValidationInfo("保存目录不可写", directoryField)
        return null
    }

    override fun getPreferredFocusedComponent(): JComponent =
        if (selectedRange == LogcatTimeRange.MANUAL) timeField else rangeField
}
