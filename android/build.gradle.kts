// SPDX-License-Identifier: AGPL-3.0-only

plugins {
    id("com.android.application")
}

android {
    namespace = "eu.merel.health"
    compileSdk = MerelBuild.COMPILE_SDK
    defaultConfig {
        applicationId = "eu.merel.health"
        minSdk = MerelBuild.MIN_SDK
        targetSdk = MerelBuild.TARGET_SDK
    }
    compileOptions {
        sourceCompatibility = MerelBuild.JAVA_VERSION
        targetCompatibility = MerelBuild.JAVA_VERSION
    }
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    implementation(project(":core:domain"))
}
