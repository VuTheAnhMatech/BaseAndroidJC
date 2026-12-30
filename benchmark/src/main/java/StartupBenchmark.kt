package com.vutheanh.baseandroid.benchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

private const val TARGET = "com.vutheanh.baseandroid.dev.perf"

private fun MacrobenchmarkScope.launchShell() {
    startActivityAndWait()
    check(device.wait(Until.hasObject(By.res("startup_shell")), 15_000)) { "App shell not ready" }
}

class StartupProfile {
    @get:Rule val profile = BaselineProfileRule()

    @Test fun collectStartup() = profile.collect(packageName = TARGET, includeInStartupProfile = true) {
        pressHome()
        launchShell()
    }
}

class StartupBenchmark {
    @get:Rule val benchmark = MacrobenchmarkRule()

    @Test fun coldWithoutProfile() = startup(StartupMode.COLD, CompilationMode.None())

    @Test fun coldWithProfile() = startup(StartupMode.COLD, CompilationMode.Partial(BaselineProfileMode.Require))

    @Test fun warmWithoutProfile() = startup(StartupMode.WARM, CompilationMode.None())

    @Test fun warmWithProfile() = startup(StartupMode.WARM, CompilationMode.Partial(BaselineProfileMode.Require))

    private fun startup(mode: StartupMode, compilation: CompilationMode) = benchmark.measureRepeated(
        packageName = TARGET,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = compilation,
        startupMode = mode,
        iterations = 10,
        setupBlock = { pressHome() }
    ) {
        launchShell()
    }
}
