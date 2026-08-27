package com.lixiaoniu.adbplugintools.actions.debug

import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService

/**
 * Runs: adb shell am clear-debug-app
 *
 * Clears the globally-set debug app so the device stops waiting for
 * a debugger on every launch of that package.
 */
class ClearDebugAppAction : AdbBaseAction(
    "Clear Debug App",
    "Run adb shell am clear-debug-app — stop waiting for debugger on launch"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        val result = adbService.runCommand(
            "shell", "am", "clear-debug-app",
            deviceSerial = deviceSerial
        )
        if (result.success) {
            notify(project, "Debug app cleared on $deviceSerial.")
        } else {
            notify(project, "clear-debug-app failed: ${result.stderr.ifBlank { result.stdout }}", NotificationType.ERROR)
        }
    }
}
