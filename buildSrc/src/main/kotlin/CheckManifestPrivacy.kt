// SPDX-License-Identifier: AGPL-3.0-only

import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.w3c.dom.Element

/**
 * Fails the build when a merged manifest lets app data into Android system backup or
 * device transfer, or grants the internet permission to a variant that must not have it.
 */
abstract class CheckManifestPrivacy : DefaultTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Input
    abstract val internetAllowed: Property<Boolean>

    @TaskAction
    fun check() {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        }
        val manifest = factory.newDocumentBuilder().parse(mergedManifest.get().asFile).documentElement
        val application = manifest.getElementsByTagName("application").item(0) as? Element
            ?: throw GradleException("The merged manifest has no <application> element.")

        val problems = REQUIRED_APPLICATION_ATTRIBUTES.mapNotNull { (name, expected) ->
            val actual = application.getAttributeNS(ANDROID_NAMESPACE, name)
            if (actual == expected) null else "android:$name must be \"$expected\", found \"$actual\""
        }.toMutableList()

        if (!internetAllowed.get()) {
            val permissions = manifest.getElementsByTagName("uses-permission")
            val hasInternet = (0 until permissions.length)
                .map { permissions.item(it) as Element }
                .any { it.getAttributeNS(ANDROID_NAMESPACE, "name") == INTERNET_PERMISSION }
            if (hasInternet) problems += "this variant must not request $INTERNET_PERMISSION"
        }

        if (problems.isNotEmpty()) {
            throw GradleException(
                "Privacy check failed for ${mergedManifest.get().asFile}:\n" +
                    problems.joinToString("\n") { "- $it" },
            )
        }
    }

    private companion object {
        const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
        const val INTERNET_PERMISSION = "android.permission.INTERNET"

        val REQUIRED_APPLICATION_ATTRIBUTES = mapOf(
            "allowBackup" to "false",
            "dataExtractionRules" to "@xml/data_extraction_rules",
            "fullBackupContent" to "@xml/full_backup_content",
        )
    }
}
