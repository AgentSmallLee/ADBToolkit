package com.lixiaoniu.adbplugintools.actions.debug

import com.intellij.ide.actions.RevealFileAction
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.lixiaoniu.adbplugintools.actions.base.AdbBaseAction
import com.lixiaoniu.adbplugintools.services.AdbService
import com.lixiaoniu.adbplugintools.ui.LogcatExportDialog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path

class ExportLogcatAction : AdbBaseAction(
    "Export Logcat…",
    "导出全部缓存或指定时间之后的 Logcat 日志"
) {
    override suspend fun performWithDevice(
        event: AnActionEvent,
        project: Project,
        deviceSerial: String,
        adbService: AdbService
    ) {
        var options: LogcatExportDialog.Options? = null
        ApplicationManager.getApplication().invokeAndWait {
            val dialog = LogcatExportDialog(project, deviceSerial)
            if (dialog.showAndGet()) options = dialog.options
        }
        val selected = options ?: return

        ProgressManager.getInstance().run(
            object : Task.Backgroundable(project, "导出 Logcat：$deviceSerial", true) {
                override fun run(indicator: ProgressIndicator) {
                    var tempFile: Path? = null
                    try {
                        indicator.isIndeterminate = true
                        indicator.text = "正在导出到 ${selected.outputFile.absolutePath}"
                        indicator.checkCanceled()
                        val temp = Files.createTempFile(
                            selected.outputFile.parentFile.toPath(), ".logcat_", ".tmp"
                        )
                        tempFile = temp
                        var startTime = selected.startTime
                        val result = runBlocking {
                            if (selected.range.lookbackMinutes != null) {
                                indicator.text = "正在读取设备当前时间"
                                val clockResult = adbService.runCommandToFile(
                                    "shell", "date", "+%s%z",
                                    outputFile = temp.toFile(),
                                    deviceSerial = deviceSerial,
                                    timeoutSeconds = 10,
                                    checkCanceled = { indicator.checkCanceled() }
                                )
                                check(clockResult.success) {
                                    "读取设备时间失败：${clockResult.stderr.ifBlank { "退出码 ${clockResult.exitCode}" }}"
                                }
                                indicator.checkCanceled()
                                startTime = selected.range.startTimeFromDeviceClock(temp.toFile().readText())
                            }
                            indicator.text = "正在导出到 ${selected.outputFile.absolutePath}"
                            indicator.text2 = startTime?.let { "起始时间：$it（设备时间）" } ?: "全部缓存"
                            val args = buildList {
                                addAll(listOf("logcat", "-d", "-v", "threadtime"))
                                startTime?.let { addAll(listOf("-T", it)) }
                            }
                            adbService.runCommandToFile(
                                *args.toTypedArray(),
                                outputFile = temp.toFile(),
                                deviceSerial = deviceSerial,
                                checkCanceled = { indicator.checkCanceled() }
                            )
                        }
                        indicator.checkCanceled()
                        if (!result.success) {
                            notify(
                                project,
                                "Logcat 导出失败：${result.stderr.ifBlank { "退出码 ${result.exitCode}" }}",
                                NotificationType.ERROR
                            )
                            return
                        }
                        // 空缓存可能仍输出 buffer 标题，因此检查是否存在 threadtime 日志行。
                        val hasLogs = temp.toFile().bufferedReader().useLines { lines ->
                            lines.any {
                                indicator.checkCanceled()
                                LOG_LINE.containsMatchIn(it)
                            }
                        }
                        if (!hasLogs) {
                            notify(project, "未找到符合条件的日志，未生成日志文件。", NotificationType.WARNING)
                            return
                        }
                        indicator.checkCanceled()
                        // 不覆盖现有文件；只有成功完成的导出才生成最终文件。
                        Files.move(temp, selected.outputFile.toPath())
                        ApplicationManager.getApplication().invokeLater {
                            NotificationGroupManager.getInstance()
                                .getNotificationGroup("ADB Plugin Tools")
                                .createNotification(
                                    "ADB Toolkit",
                                    "Logcat 日志已保存到 ${selected.outputFile.absolutePath}" +
                                        (startTime?.let { "\n起始时间：$it（设备时间）" } ?: ""),
                                    NotificationType.INFORMATION
                                )
                                .addAction(NotificationAction.createSimple("打开所在目录") {
                                    RevealFileAction.openFile(selected.outputFile)
                                })
                                .notify(project)
                        }
                    } catch (_: ProcessCanceledException) {
                        notify(project, "已取消 Logcat 导出")
                    } catch (_: CancellationException) {
                        notify(project, "已取消 Logcat 导出")
                    } catch (e: Exception) {
                        notify(project, "Logcat 导出失败：${e.message}", NotificationType.ERROR)
                    } finally {
                        tempFile?.let { Files.deleteIfExists(it) }
                    }
                }
            }
        )
    }

    companion object {
        private val LOG_LINE = Regex("""^[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]+ +""")
    }
}
