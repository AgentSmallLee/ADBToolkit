package com.lixiaoniu.adbplugintools.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

internal object AdbFileCommand {
    data class Result(val exitCode: Int, val stderr: String)

    suspend fun run(
        command: List<String>,
        outputFile: File,
        timeoutSeconds: Long,
        checkCanceled: () -> Unit
    ): Result = withContext(Dispatchers.IO) {
        require(timeoutSeconds > 0)
        checkCanceled()
        val proc = ProcessBuilder(command)
            .redirectOutput(outputFile)
            .redirectErrorStream(false)
            .start()
        try {
            val stderrJob = async {
                proc.errorStream.bufferedReader().use { it.readText() }
            }
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds)
            var finished: Boolean
            do {
                ensureActive()
                checkCanceled()
                finished = proc.waitFor(100, TimeUnit.MILLISECONDS)
            } while (!finished && System.nanoTime() < deadline)

            if (!finished) {
                proc.destroyForcibly()
                proc.waitFor()
            }
            val stderr = stderrJob.await()
            Result(
                exitCode = if (finished) proc.exitValue() else -1,
                stderr = if (finished) stderr else "导出超时（${timeoutSeconds} 秒）。${stderr}"
            )
        } finally {
            // 包括 IDE 取消和协程取消，均先终止进程再关闭管道。
            if (proc.isAlive) {
                proc.destroyForcibly()
                proc.waitFor()
            }
            proc.inputStream.close()
            proc.errorStream.close()
            proc.outputStream.close()
        }
    }
}
