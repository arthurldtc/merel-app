// SPDX-License-Identifier: AGPL-3.0-only

import org.gradle.api.JavaVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/** Build settings shared by every module. */
object MerelBuild {
    /** Android 9, the minimum required by Health Connect (decision D8). */
    const val MIN_SDK: Int = 28

    /** Android 17, the highest API level supported by the Android Gradle plugin in use. */
    const val COMPILE_SDK: Int = 37

    /** Android API level the app is tested against. */
    const val TARGET_SDK: Int = 37

    private const val BYTECODE_VERSION: Int = 17

    /** Bytecode level of every Kotlin compilation for Android and the JVM. */
    val JVM_TARGET: JvmTarget = JvmTarget.fromTarget(BYTECODE_VERSION.toString())

    /** Bytecode level of every Java compilation, kept equal to [JVM_TARGET]. */
    val JAVA_VERSION: JavaVersion = JavaVersion.toVersion(BYTECODE_VERSION)
}
