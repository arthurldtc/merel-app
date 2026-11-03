// SPDX-License-Identifier: AGPL-3.0-only

// The root project only analyses the build logic itself: buildSrc and the root scripts.

plugins {
    base
    id("merel.detekt")
}

detekt {
    source.setFrom(
        "buildSrc/src",
        "buildSrc/build.gradle.kts",
        "buildSrc/settings.gradle.kts",
        "build.gradle.kts",
        "settings.gradle.kts",
    )
}
