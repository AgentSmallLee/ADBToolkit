package com.lixiaoniu.adbplugintools.toolwindow

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.util.Key
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import java.awt.Font
import javax.swing.JPanel
import java.awt.BorderLayout
import javax.swing.ScrollPaneConstants

class AdbOutputPanel : JPanel(BorderLayout()) {

    private val outputArea = JBTextArea().apply {
        isEditable = false
        lineWrap = true
        wrapStyleWord = true
        font = Font(Font.MONOSPACED, Font.PLAIN, 12)
    }

    init {
        val scrollPane = JBScrollPane(
            outputArea,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
        )
        add(scrollPane, BorderLayout.CENTER)
    }

    fun appendLine(text: String) {
        ApplicationManager.getApplication().invokeLater {
            outputArea.append("$text\n")
            // Auto-scroll to bottom
            outputArea.caretPosition = outputArea.document.length
        }
    }

    fun showText(text: String) {
        ApplicationManager.getApplication().invokeLater {
            outputArea.text = text
            outputArea.caretPosition = 0
        }
    }

    fun clear() {
        ApplicationManager.getApplication().invokeLater {
            outputArea.text = ""
        }
    }

    companion object {
        val KEY: Key<AdbOutputPanel> = Key.create("AdbPluginTools.OutputPanel")
    }
}
