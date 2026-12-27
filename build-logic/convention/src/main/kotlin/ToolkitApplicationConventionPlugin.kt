// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

private const val TARGET_SDK = 37

class ToolkitApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("pvot.android.application")
            val version = SemanticVersion.parse(libs.version("app"))
            extensions.configure<ApplicationExtension> {
                defaultConfig {
                    targetSdk = TARGET_SDK
                    versionName = version.name
                    versionCode = version.code
                }
            }
        }
}
