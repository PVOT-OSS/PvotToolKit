// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.pvot.android.library)
    alias(libs.plugins.toolkit.hilt)
}

android { namespace = "org.prauga.toolkit.core.device" }

dependencies {
    api(project(":core:model"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.timber)
    androidTestImplementation(libs.androidx.junit)
}
