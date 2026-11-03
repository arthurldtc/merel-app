// SPDX-License-Identifier: AGPL-3.0-only

import com.android.build.api.artifact.SingleArtifact

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("merel.detekt")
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
    lint {
        warningsAsErrors = true
    }
    sourceSets {
        named("main") {
            kotlin.directories += "../design/generated/compose"
            res.directories += "../design/generated/android-res"
        }
    }
    flavorDimensions += "distribution"
    productFlavors {
        create("play") { dimension = "distribution" }
        create("fdroid") { dimension = "distribution" }
        // A separate app on F-Droid, installable next to the fdroid flavor.
        create("offline") {
            dimension = "distribution"
            applicationIdSuffix = ".offline"
        }
    }
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

val designTokens = rootProject.layout.projectDirectory.file("design/tokens.json")
val generatedDesignTokens = rootProject.layout.projectDirectory.dir("design/generated")

tasks.register<GenerateDesignTokens>("generateDesignTokens") {
    description = "Regenerates the Compose token values and window colors from design/tokens.json."
    tokensFile.set(designTokens)
    outputDirectory.set(generatedDesignTokens)
}

val checkDesignTokens = tasks.register<CheckDesignTokens>("checkDesignTokens") {
    description = "Fails if the generated token values differ from design/tokens.json."
    tokensFile.set(designTokens)
    generatedDirectory.set(generatedDesignTokens)
}

tasks.named("check") { dependsOn(checkDesignTokens) }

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
