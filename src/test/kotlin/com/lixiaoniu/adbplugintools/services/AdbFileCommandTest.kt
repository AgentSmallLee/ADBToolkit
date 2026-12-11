package com.lixiaoniu.adbplugintools.services

import junit.framework.TestCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

class AdbFileCommandTest : TestCase() {
    private lateinit var directory: Path

    override fun setUp() {
        directory = Files.createTempDirectory("adb-file-command-test")
    }

    override fun tearDown() {
        directory.toFile().deleteRecursively()
    }

    private fun runHelper(mode: String, vararg args: String): List<String> = listOf(
        Path.of(System.getProperty("java.home"), "bin", "java").toString(),
        "-cp", System.getProperty("java.class.path"),
        ProcessFixture::class.java.name, mode, *args
    )

    fun testWritesLargeOutputAndKeepsStderrSeparate() = runBlocking {
        val file = directory.resolve("logs with spaces.log").toFile()
        val result = AdbFileCommand.run(
            runHelper("output", "12-08 10:00:00.000"), file, 10
        ) {}
        assertEquals(0, result.exitCode)
        assertEquals("diagnostic", result.stderr)
        assertTrue(file.length() > 1_000_000)
        assertTrue(file.bufferedReader().use { it.readLine() } == "12-08 10:00:00.000")
        assertFalse(file.readText().contains("diagnostic"))
    }

    fun testReportsNonzeroExitAndStderr() = runBlocking {
        val result = AdbFileCommand.run(
            runHelper("failure"), directory.resolve("failed.log").toFile(), 10
        ) {}
        assertEquals(7, result.exitCode)
        assertEquals("device offline", result.stderr)
    }

    fun testDrainsLargeStderrWithoutPipeDeadlock() = runBlocking {
        val result = AdbFileCommand.run(
            runHelper("large-stderr"), directory.resolve("stderr.log").toFile(), 10
        ) {}
        assertEquals(0, result.exitCode)
        assertTrue(result.stderr.length > 1_000_000)
    }

    fun testTimeoutTerminatesProcess() = runBlocking {
        val pidFile = directory.resolve("timeout.pid")
        val result = AdbFileCommand.run(
            runHelper("wait", pidFile.toString()), directory.resolve("timeout.log").toFile(), 1
        ) {}
        assertEquals(-1, result.exitCode)
        assertTrue(result.stderr.contains("超时"))
        assertStopped(pidFile)
    }

    fun testUserCancellationTerminatesProcess() = runBlocking {
        val pidFile = directory.resolve("cancel.pid")
        val cancellation = RuntimeException("用户取消")
        try {
            AdbFileCommand.run(
                runHelper("wait", pidFile.toString()), directory.resolve("cancel.log").toFile(), 10
            ) {
                if (Files.exists(pidFile)) throw cancellation
            }
            fail("取消应中止导出")
        } catch (e: RuntimeException) {
            // 协程的堆栈恢复可能复制异常，校验取消语义而非对象引用。
            assertEquals(cancellation.javaClass, e.javaClass)
            assertEquals(cancellation.message, e.message)
            assertStopped(pidFile)
        }
    }

    fun testCoroutineCancellationTerminatesProcess() = runBlocking {
        val pidFile = directory.resolve("coroutine.pid")
        try {
            withTimeout(1000) {
                AdbFileCommand.run(
                    runHelper("wait", pidFile.toString()), directory.resolve("coroutine.log").toFile(), 10
                ) {}
            }
            fail("协程超时应中止导出")
        } catch (_: CancellationException) {
            assertStopped(pidFile)
        }
    }

    private fun assertStopped(pidFile: Path) {
        assertTrue("子进程应已启动", Files.exists(pidFile))
        val pid = Files.readString(pidFile).toLong()
        assertFalse("子进程应已回收", ProcessHandle.of(pid).map { it.isAlive }.orElse(false))
    }
}

object ProcessFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        when (args[0]) {
            "output" -> {
                println(args[1])
                repeat(200_000) { println("log line $it") }
                System.err.print("diagnostic")
            }
            "failure" -> {
                System.err.print("device offline")
                kotlin.system.exitProcess(7)
            }
            "large-stderr" -> {
                repeat(100_000) { System.err.println("diagnostic line $it") }
                println("log")
            }
            "wait" -> {
                val pidFile = Path.of(args[1])
                val pendingPidFile = pidFile.resolveSibling("${pidFile.fileName}.tmp")
                Files.writeString(pendingPidFile, ProcessHandle.current().pid().toString())
                Files.move(pendingPidFile, pidFile, StandardCopyOption.ATOMIC_MOVE)
                Thread.sleep(30_000)
            }
        }
    }
}
