package com.lixiaoniu.adbplugintools.services

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.projectRoots.ProjectJdkTable
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.util.concurrent.TimeUnit

@Service(Service.Level.APP)
class AdbService(private val cs: CoroutineScope) {

    private val log = Logger.getInstance(AdbService::class.java)

    // ─── Data types ──────────────────────────────────────────────────────────

    data class Device(
        val serial: String,
        val state: String,
        val model: String = ""
    ) {
        val displayName: String
            get() = if (model.isNotBlank()) "$model [$serial]" else serial

        val isReady: Boolean get() = state == "device"
    }

    data class AdbResult(
        val exitCode: Int,
        val stdout: String,
        val stderr: String
    ) {
        val success: Boolean get() = exitCode == 0
        val output: String get() = if (stdout.isNotBlank()) stdout else stderr
    }

    // ─── Companion / factory ─────────────────────────────────────────────────

    companion object {
        @JvmStatic
        fun getInstance(): AdbService = service()
    }

    // ─── ADB binary resolution ────────────────────────────────────────────────

    fun resolveAdbPath(): String {
        // 1. From Android Studio's own SDK configuration (works even when
        //    AS is launched from Dock/Spotlight without shell env vars)
        try {
            val sdks = ProjectJdkTable.getInstance().allJdks
            for (sdk in sdks) {
                val home = sdk.homePath ?: continue
                val adb = File(home, "platform-tools/adb")
                if (adb.exists() && adb.canExecute()) {
                    log.info("Found adb via IDE SDK table: ${adb.absolutePath}")
                    return adb.absolutePath
                }
            }
        } catch (e: Exception) {
            log.warn("Failed to query IDE SDK table for adb", e)
        }

        // 2. $ANDROID_HOME / $ANDROID_SDK_ROOT
        val androidHome = System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")
        if (androidHome != null) {
            val adb = File(androidHome, "platform-tools/adb")
            if (adb.exists() && adb.canExecute()) return adb.absolutePath
        }

        // 3. Common macOS/Linux install locations
        val candidates = listOf(
            "${System.getProperty("user.home")}/Library/Android/sdk/platform-tools/adb",
            "/usr/local/bin/adb",
            "/opt/homebrew/bin/adb",
            "/usr/bin/adb"
        )
        for (path in candidates) {
            val f = File(path)
            if (f.exists() && f.canExecute()) return f.absolutePath
        }

        // 4. Fallback — let the OS resolve via PATH
        log.warn("Could not find adb binary, falling back to bare 'adb' command")
        return "adb"
    }

    // ─── Device listing ───────────────────────────────────────────────────────

    suspend fun listDevices(): List<Device> = withContext(Dispatchers.IO) {
        val result = runCommand("devices")
        if (!result.success) return@withContext emptyList()

        val devices = result.stdout.lines()
            .drop(1) // skip "List of devices attached"
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.trim().split("\\s+".toRegex(), 2)
                if (parts.size < 2) return@mapNotNull null
                Device(serial = parts[0], state = parts[1].trim())
            }
            .filter { it.isReady }

        // Enrich each device with model name in parallel
        devices.map { device ->
            async {
                val modelResult = runCommand(
                    "shell", "getprop", "ro.product.model",
                    deviceSerial = device.serial
                )
                device.copy(model = modelResult.stdout.trim())
            }
        }.awaitAll()
    }

    // ─── Command execution ────────────────────────────────────────────────────

    suspend fun runCommand(
        vararg args: String,
        deviceSerial: String? = null,
        timeoutSeconds: Long = 30
    ): AdbResult = withContext(Dispatchers.IO) {
        val adb = resolveAdbPath()
        val cmd = buildList {
            add(adb)
            if (deviceSerial != null) {
                add("-s")
                add(deviceSerial)
            }
            addAll(args)
        }

        val proc = ProcessBuilder(cmd)
            .redirectErrorStream(false)
            .start()

        // Consume stdout and stderr concurrently to avoid pipe buffer deadlock
        val stdoutJob = async { proc.inputStream.bufferedReader().readText() }
        val stderrJob = async { proc.errorStream.bufferedReader().readText() }

        val finished = proc.waitFor(timeoutSeconds, TimeUnit.SECONDS)
        if (!finished) proc.destroyForcibly()

        AdbResult(
            exitCode = if (finished) proc.exitValue() else -1,
            stdout = stdoutJob.await(),
            stderr = stderrJob.await()
        )
    }

    /**
     * 将 stdout 直接写入文件，stderr 单独读取；检查取消状态并在退出时回收进程。
     * 调用方负责临时文件的创建、清理和最终重命名。
     */
    suspend fun runCommandToFile(
        vararg args: String,
        outputFile: File,
        deviceSerial: String,
        timeoutSeconds: Long = 120,
        checkCanceled: () -> Unit = {}
    ): AdbResult {
        val cmd = buildList {
            add(resolveAdbPath())
            add("-s")
            add(deviceSerial)
            addAll(args)
        }
        val result = AdbFileCommand.run(cmd, outputFile, timeoutSeconds, checkCanceled)
        return AdbResult(result.exitCode, "", result.stderr)
    }

    // ─── Binary command execution (for screencap) ────────────────────────────

    suspend fun runCommandBinary(
        vararg args: String,
        deviceSerial: String? = null,
        timeoutSeconds: Long = 30
    ): Pair<Int, ByteArray> = withContext(Dispatchers.IO) {
        val adb = resolveAdbPath()
        val cmd = buildList {
            add(adb)
            if (deviceSerial != null) {
                add("-s")
                add(deviceSerial)
            }
            addAll(args)
        }

        val proc = ProcessBuilder(cmd)
            .redirectErrorStream(false)
            .start()

        val stdoutJob = async { proc.inputStream.readBytes() }
        val stderrJob = async { proc.errorStream.bufferedReader().readText() }

        val finished = proc.waitFor(timeoutSeconds, TimeUnit.SECONDS)
        if (!finished) proc.destroyForcibly()

        Pair(if (finished) proc.exitValue() else -1, stdoutJob.await())
    }

    // ─── Streaming (for logcat) ───────────────────────────────────────────────

    fun streamCommand(vararg args: String, deviceSerial: String): Flow<String> = flow {
        val adb = resolveAdbPath()
        val cmd = buildList {
            add(adb)
            add("-s")
            add(deviceSerial)
            addAll(args)
        }
        val proc = ProcessBuilder(cmd)
            .redirectErrorStream(true)
            .start()
        try {
            proc.inputStream.bufferedReader().useLines { lines ->
                lines.forEach { emit(it) }
            }
        } finally {
            proc.destroyForcibly()
        }
    }.flowOn(Dispatchers.IO)

    // ─── Foreground app detection ─────────────────────────────────────────────

    /**
     * Returns the package name of the current foreground app, or null if detection fails.
     *
     * Parses `mCurrentFocus` / `mFocusedApp` from dumpsys:
     *   mCurrentFocus=Window{abc u0 com.example.app/MainActivity}
     */
    suspend fun detectForegroundPackage(deviceSerial: String): String? {
        val result = runCommand(
            "shell", "dumpsys", "activity", "activities",
            deviceSerial = deviceSerial
        )
        if (!result.success) return null
        val line = result.stdout.lines().firstOrNull { line ->
            line.contains("mCurrentFocus") || line.contains("mFocusedApp")
        } ?: return null
        return Regex("""([\w.]+)/[\w.${'$'}]+""").find(line)?.groupValues?.get(1)
    }

    // Expose scope so actions can launch long-running jobs (e.g. logcat) under it
    fun getCoroutineScope(): CoroutineScope = cs
}
