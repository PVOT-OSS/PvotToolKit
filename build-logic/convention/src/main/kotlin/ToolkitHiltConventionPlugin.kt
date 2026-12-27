// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

import org.gradle.api.NamedDomainObjectCollection
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

/** Hilt with KSP run one module at a time, and Lint after it. */
class ToolkitHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("pvot.hilt")

            val kspLock =
                gradle.sharedServices.registerIfAbsent("kspSerial", KspSerialService::class.java) {
                    maxParallelUsages.set(1)
                }
            val kspTasks = tasks.named { it.startsWith("ksp") && it.endsWith("Kotlin") }
            kspTasks.configureEach { usesService(kspLock) }
            orderLintAfter(kspTasks, tasks.named { it.startsWith("hiltJavaCompile") })
        }
}

/** Lint reads every variant's generated sources, so it waits for KSP and Hilt to write them. */
private fun Project.orderLintAfter(vararg generators: NamedDomainObjectCollection<Task>) {
    tasks
        .named { it.startsWith("lint") }
        .configureEach { generators.forEach { mustRunAfter(it.names) } }
}

/** KSP2 tasks running at once in one daemon resolve the classpath wrongly and drop Hilt output. */
internal abstract class KspSerialService : BuildService<BuildServiceParameters.None>
