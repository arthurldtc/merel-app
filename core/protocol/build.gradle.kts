// SPDX-License-Identifier: AGPL-3.0-only

plugins {
    id("merel.core-module")
}

kotlin {
    // The server consumes this module on the JVM.
    jvm {
        compilerOptions {
            jvmTarget.set(MerelBuild.JVM_TARGET)
        }
    }
}
