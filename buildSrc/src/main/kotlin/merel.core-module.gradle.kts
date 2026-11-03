// SPDX-License-Identifier: AGPL-3.0-only

// A module of the shared core: a Kotlin Multiplatform library with an Android target,
// in explicit API mode, where every compiler warning is an error.

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("merel.detekt")
}

kotlin {
    explicitApi()
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
    android {
        namespace = "eu.merel.core.${project.name}"
        compileSdk = MerelBuild.COMPILE_SDK
        minSdk = MerelBuild.MIN_SDK
        compilerOptions {
            jvmTarget.set(MerelBuild.JVM_TARGET)
        }
        // Runs commonTest on the development machine's JVM.
        withHostTest {}
        lint {
            warningsAsErrors = true
        }
    }
}
