// SPDX-License-Identifier: AGPL-3.0-only

plugins {
    id("merel.core-module")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:data"))
            implementation(project(":core:security"))
            implementation(project(":core:backup"))
            implementation(project(":core:protocol"))
        }
    }
}
