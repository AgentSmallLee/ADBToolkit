package com.lixiaoniu.adbplugintools.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent

/**
 * Reusable dialog for actions that need a package name and an optional
 * secondary field (e.g. permission name).
 */
class PackageInputDialog(
    project: Project,
    title: String,
    defaultPackage: String = "",
    private val showSecondaryField: Boolean = false,
    private val secondaryFieldLabel: String = "Value:"
) : DialogWrapper(project) {

    private val packageField = JBTextField(defaultPackage, 30)
    private val secondaryField = JBTextField(30)

    val packageName: String get() = packageField.text.trim()
    val secondaryValue: String get() = secondaryField.text.trim()

    init {
        this.title = title
        setOKButtonText("Run")
        init()
    }

    override fun createCenterPanel(): JComponent {
        val builder = FormBuilder.createFormBuilder()
            .addLabeledComponent("Package name:", packageField, true)

        if (showSecondaryField) {
            builder.addLabeledComponent(secondaryFieldLabel, secondaryField, true)
        }

        return builder.panel
    }

    override fun doValidate(): ValidationInfo? {
        if (packageName.isBlank()) {
            return ValidationInfo("Package name is required", packageField)
        }
        if (showSecondaryField && secondaryValue.isBlank()) {
            return ValidationInfo("$secondaryFieldLabel is required", secondaryField)
        }
        return null
    }

    override fun getPreferredFocusedComponent() = packageField

    override fun getDimensionServiceKey(): String = "AdbPluginTools.PackageInput"
}
