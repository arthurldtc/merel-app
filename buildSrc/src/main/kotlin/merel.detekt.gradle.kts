// SPDX-License-Identifier: AGPL-3.0-only

// Static analysis and formatting with detekt and its ktlint rules, configured in
// config/detekt/detekt.yml on top of detekt's defaults. Part of `check`. Generated code
// (design/generated/) is analysed so types resolve, but its findings are excluded in the config.

import dev.detekt.gradle.Detekt

plugins {
    id("dev.detekt")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    basePath.set(rootProject.layout.projectDirectory)
    source.setFrom("src", "build.gradle.kts")
}

// `check` only runs the plain `detekt` task. Rules that need type resolution (forbidden
// calls such as println, unsafe casts) only run in the type-resolved tasks, so these join
// it: main code for the JVM and Android targets of a library, debug variants of the app.
val typeResolvedTasks = Regex("detekt(Main|MainAndroid|MainJvm|[A-Z][a-z]+Debug)")
tasks.named("check") {
    dependsOn(tasks.withType<Detekt>().matching { typeResolvedTasks.matches(it.name) })
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    detektPlugins(libs.findLibrary("detekt-ktlintWrapper").get())
}
