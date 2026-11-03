// SPDX-License-Identifier: AGPL-3.0-only

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("merel.detekt")
}

java {
    sourceCompatibility = MerelBuild.JAVA_VERSION
    targetCompatibility = MerelBuild.JAVA_VERSION
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
        jvmTarget.set(MerelBuild.JVM_TARGET)
    }
}

dependencies {
    implementation(project(":core:protocol"))
}
