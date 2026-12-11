package com.smalllee.adbtoolkit.actions.capture

import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key
import com.smalllee.adbtoolkit.actions.base.AdbBaseAction
import com.smalllee.adbtoolkit.services.AdbService
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

class StartScreenRecordAction : AdbBaseAction(
    "Start Screen Recording…",
    "Record screen via adb shell screenrecord; stop via notification"
) {
    companion object {
        private val RECORD_JOB_KEY = Key.create<Job>("AdbPluginTools.ScreenRecordJob")
        private val DEVICE_FILE_KEY = Key.create<Pair<String, String>>("AdbPluginTools.ScreenRecordInfo")
        private const val REMOTE_PATH = "/sdcard/adb_screenrecord.mp4"
    }

    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        // Cancel any running recording first
        project.getUserData(RECORD_JOB_KEY)?.cancel()

        var localFile: File? = null
        ApplicationManager.getApplication().invokeAndWait {
            val chooser = JFileChooser().apply {
                dialogTitle = "Save Screen Recording As…"
                selectedFile = File("screenrecord_${System.currentTimeMillis()}.mp4")
                fileFilter = FileNameExtensionFilter("MP4 Video (*.mp4)", "mp4")
            }
            if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                localFile = chooser.selectedFile
            }
        }
        val saveFile = localFile ?: return

        project.putUserData(DEVICE_FILE_KEY, Pair(deviceSerial, saveFile.absolutePath))

        val job = adbService.getCoroutineScope().launch {
            adbService.runCommand(
                "shell", "screenrecord", REMOTE_PATH,
                deviceSerial = deviceSerial,
                timeoutSeconds = 180
            )
        }
        project.putUserData(RECORD_JOB_KEY, job)

        // Wait briefly, then verify screenrecord actually started by checking the file was created
        kotlinx.coroutines.delay(1500)
        val checkResult = adbService.runCommand(
            "shell", "ls", REMOTE_PATH,
            deviceSerial = deviceSerial
        )
        if (!checkResult.success) {
            job.cancel()
            notify(project, "Failed to start screen recording. Device may not support screenrecord, or /sdcard/ is not writable.", NotificationType.ERROR)
            return
        }

        ApplicationManager.getApplication().invokeLater {
            NotificationGroupManager.getInstance()
                .getNotificationGroup("ADB Plugin Tools")
                .createNotification("SmallLee ADB Toolkit", "Screen recording started on $deviceSerial", NotificationType.INFORMATION)
                .addAction(NotificationAction.createSimple("Stop Recording") {
                    stopRecording(project, adbService)
                })
                .notify(project)
        }
    }

    private fun stopRecording(project: Project, adbService: AdbService) {
        val info = project.getUserData(DEVICE_FILE_KEY) ?: return
        val (deviceSerial, localPath) = info

        adbService.getCoroutineScope().launch {
            // 1. Send SIGINT to screenrecord so it finalizes the MP4.
            //    Use ps-based approach for broad Android compatibility —
            //    pkill and pidof are not available on all devices.
            killScreenrecord(adbService, deviceSerial)

            // 2. Wait for screenrecord to flush and close the file
            kotlinx.coroutines.delay(3000)

            // 3. Cancel the adb-side job now that the device process has exited
            project.getUserData(RECORD_JOB_KEY)?.cancel()

            // 4. Verify the file exists before pulling
            val checkResult = adbService.runCommand(
                "shell", "ls", REMOTE_PATH,
                deviceSerial = deviceSerial
            )
            if (!checkResult.success) {
                ApplicationManager.getApplication().invokeLater {
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup("ADB Plugin Tools")
                        .createNotification("SmallLee ADB Toolkit", "Recording file not found on device ($REMOTE_PATH). The recording may have failed.", NotificationType.ERROR)
                        .notify(project)
                }
                return@launch
            }

            // 5. Pull the file
            val pullResult = adbService.runCommand(
                "pull", REMOTE_PATH, localPath,
                deviceSerial = deviceSerial
            )
            if (pullResult.success || File(localPath).exists()) {
                adbService.runCommand("shell", "rm", REMOTE_PATH, deviceSerial = deviceSerial)
                ApplicationManager.getApplication().invokeLater {
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup("ADB Plugin Tools")
                        .createNotification("SmallLee ADB Toolkit", "Screen recording saved to $localPath", NotificationType.INFORMATION)
                        .notify(project)
                }
            } else {
                ApplicationManager.getApplication().invokeLater {
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup("ADB Plugin Tools")
                        .createNotification("SmallLee ADB Toolkit", "Failed to pull recording: ${pullResult.stderr}", NotificationType.ERROR)
                        .notify(project)
                }
            }
        }
    }

    /**
     * Sends SIGINT to the screenrecord process on the device using multiple compatible methods:
     * 1. pkill (available on Android 8+)
     * 2. ps -A + kill (broad compatibility, works when pkill is absent)
     * 3. ps (older Android fallback)
     */
    private suspend fun killScreenrecord(adbService: AdbService, deviceSerial: String) {
        // Method 1: pkill (may not exist on all devices)
        val pkill = adbService.runCommand("shell", "pkill", "-2", "screenrecord", deviceSerial = deviceSerial)
        if (pkill.success) return

        // Method 2: ps -A (Android 8+), extract PID and kill -2
        val psA = adbService.runCommand(
            "shell", "sh", "-c",
            "PID=\$(ps -A 2>/dev/null | awk '/[s]creenrecord/{print \$2; exit}'); [ -n \"\$PID\" ] && kill -2 \$PID",
            deviceSerial = deviceSerial
        )
        if (psA.success) return

        // Method 3: plain ps (older Android)
        adbService.runCommand(
            "shell", "sh", "-c",
            "PID=\$(ps 2>/dev/null | awk '/[s]creenrecord/{print \$2; exit}'); [ -n \"\$PID\" ] && kill -2 \$PID",
            deviceSerial = deviceSerial
        )
    }
}
