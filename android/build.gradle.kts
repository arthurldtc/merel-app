// SPDX-License-Identifier: AGPL-3.0-only

import com.android.build.api.artifact.SingleArtifact

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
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
    buildFeatures {
        compose = true
    }
    flavorDimensions += "distribution"
    productFlavors {
        create("play") { dimension = "distribution" }
        create("fdroid") { dimension = "distribution" }
        create("offline") { dimension = "distribution" }
    }
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

androidComponents {
    onVariants { variant ->
        val checkManifest = tasks.register<CheckManifestPrivacy>(
            "check${variant.name.replaceFirstChar { it.uppercase() }}ManifestPrivacy",
        ) {
            mergedManifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
            internetAllowed.set(variant.flavorName != "offline")
        }
        tasks.named("check") { dependsOn(checkManifest) }
    }
}

dependencies {
    implementation(project(":core:domain"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.toolingPreview)
    implementation(libs.activity.compose)
    debugImplementation(libs.compose.ui.tooling)
}
