// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

pluginManagement {
    includeBuild("build-logic")
    includeBuild("PvotLib/build-logic") { name = "pvot-build-logic" }
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://pvot-oss.github.io/PvotCloud/maven") {
            content { includeGroup("org.prauga.cloud") }
        }
    }
}

rootProject.name = "Toolkit"

include(":app")

include(":core:common")

include(":core:model")

include(":core:network")

include(":core:datastore")

include(":core:battery")

include(":core:battery-monitor")

include(":core:device")

include(":core:data")

include(":core:designsystem")

include(":feature:discover")

include(":feature:tune")

include(":feature:monitor")

include(":feature:builds")

include(":feature:news")

include(":feature:devices")

include(":feature:device-info")

include(":feature:more")

include(":feature:licenses")

include(":design-system")

project(":design-system").projectDir = file("PvotLib/design-system")

include(":core-ui")

project(":core-ui").projectDir = file("PvotLib/core-ui")
