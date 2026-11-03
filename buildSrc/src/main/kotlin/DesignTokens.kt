// SPDX-License-Identifier: AGPL-3.0-only

import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

/** Writes every file generated from `design/tokens.json`, and removes generated files it no longer produces. */
abstract class GenerateDesignTokens : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val tokensFile: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val expected = DesignTokenRenderer.render(tokensFile.get().asFile)
        val root = outputDirectory.get().asFile
        root.relativeFiles().filterKeys { it !in expected }.values.forEach { it.delete() }
        expected.forEach { (path, content) ->
            val file = root.resolve(path)
            file.parentFile.mkdirs()
            file.writeText(content)
        }
    }
}

/** Fails the build when the committed generated files differ from what `tokens.json` produces. */
abstract class CheckDesignTokens : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val tokensFile: RegularFileProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val generatedDirectory: DirectoryProperty

    @TaskAction
    fun check() {
        val expected = DesignTokenRenderer.render(tokensFile.get().asFile)
        val actual = generatedDirectory.get().asFile.relativeFiles().mapValues { it.value.readText() }
        val problems = (expected.keys + actual.keys).sorted().mapNotNull { name ->
            when {
                name !in actual -> "$name is missing"
                name !in expected -> "$name is not produced by tokens.json"
                actual[name] != expected[name] -> "$name differs from tokens.json"
                else -> null
            }
        }
        if (problems.isNotEmpty()) {
            throw GradleException(
                "Generated design tokens are out of sync with design/tokens.json:\n" +
                    problems.joinToString("\n") { "- $it" } +
                    "\nRun ./gradlew generateDesignTokens and commit the result.",
            )
        }
    }
}

/** Every file under this directory, keyed by its path relative to it, with `/` separators. */
private fun File.relativeFiles(): Map<String, File> =
    walkTopDown().filter { it.isFile }.associateBy { it.relativeTo(this).invariantSeparatorsPath }

/** Light and dark values of every color token, keyed by token name. */
private fun colorValues(color: Map<*, *>): Map<String, Map<*, *>> =
    color.objects("tokens").associate { it.string("name") to it.map("value") }

/**
 * Turns `tokens.json` into Kotlin sources for Compose and into the few Android resources the
 * window theme needs before Compose draws. Every value it does not recognise stops the build,
 * so a token can never be silently dropped or approximated.
 */
internal object DesignTokenRenderer {
    private const val COMPOSE_DIRECTORY = "compose/eu/merel/ui/theme"
    private const val PACKAGE = "eu.merel.ui.theme"
    private const val INDENT = "    "
    private const val GENERATED_NOTICE =
        "Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit."

    /** Colors the window theme shows before the first frame, so launch never flashes another color. */
    private val WINDOW_COLORS = listOf("bg")

    /** Android resource directory for each theme of tokens.json. */
    private val RESOURCE_DIRECTORIES = mapOf("light" to "values", "dark" to "values-night")

    private val REFERENCE = Regex("""\{([a-z0-9-]+)}""")

    fun render(tokensFile: File): Map<String, String> {
        val root = JsonSlurper().parse(tokensFile).asMap("tokens.json")
        val compose = mapOf(
            "MerelColors.kt" to renderColors(root.map("color")),
            "MerelDimens.kt" to renderDimens(root),
            "MerelTypography.kt" to renderTypography(root.map("type")),
            "MerelMotion.kt" to renderMotion(root),
            "MerelOpacity.kt" to renderOpacity(root.map("opacity")),
            "MerelPebbles.kt" to renderPebbles(root.map("shape")),
        ).mapKeys { "$COMPOSE_DIRECTORY/${it.key}" }
        return compose + renderWindowColors(root.map("color"))
    }

    private fun renderWindowColors(color: Map<*, *>): Map<String, String> {
        val values = colorValues(color)
        return color.objects("themes").map { it.string("id") }.associate { theme ->
            val directory = RESOURCE_DIRECTORIES[theme] ?: fail("no Android resource directory for theme $theme")
            val colors = WINDOW_COLORS.joinToString("\n") { name ->
                val value = TokenValues.androidColor(resolveColor(name, theme, values, emptySet()))
                "$INDENT<color name=\"merel_${name.replace('-', '_')}\">$value</color>"
            }
            "android-res/$directory/merel_window_colors.xml" to
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<!-- $GENERATED_NOTICE -->\n" +
                "<resources>\n$colors\n</resources>\n"
        }
    }

    private fun renderColors(color: Map<*, *>): String {
        val tokens = color.objects("tokens")
        val values = colorValues(color)
        val fields = tokens.joinToString("\n") { token ->
            "${kdoc(token.string("usage"))}${INDENT}val ${TokenValues.identifier(token.string("name"))}: Color,"
        }
        val instances = color.objects("themes").map { it.string("id") }.joinToString("\n") { theme ->
            val arguments = tokens.joinToString("\n") { token ->
                val name = token.string("name")
                val value = TokenValues.colorLiteral(resolveColor(name, theme, values, emptySet()))
                "$INDENT${TokenValues.identifier(name)} = $value,"
            }
            val instance = TokenValues.identifier(theme).replaceFirstChar { it.uppercase() } + "MerelColors"
            "\ninternal val $instance: MerelColors = MerelColors(\n$arguments\n)\n"
        }
        return file(
            imports = listOf("androidx.compose.runtime.Immutable", "androidx.compose.ui.graphics.Color"),
            body = "/** Every color token of the design system, for one theme. */\n" +
                "@Immutable\ninternal data class MerelColors(\n$fields\n)\n$instances",
        )
    }

    private fun resolveColor(name: String, theme: String, values: Map<String, Map<*, *>>, seen: Set<String>): String {
        if (name in seen) fail("color reference cycle through $name")
        val value = values[name]?.string(theme) ?: fail("unknown color $name for theme $theme")
        val reference = REFERENCE.matchEntire(value) ?: return value
        return resolveColor(reference.groupValues[1], theme, values, seen + name)
    }

    private fun renderDimens(root: Map<*, *>): String {
        val fields = listOf("spacing", "radius", "size").flatMap { root.map(it).objects("tokens") }
            .joinToString("\n\n") { token ->
                val name = TokenValues.identifier(token.string("name"))
                "${kdoc(token.string("usage"))}${INDENT}val $name: Dp = ${TokenValues.pixels(token.string("value"))}.dp"
            }
        return file(
            imports = listOf("androidx.compose.ui.unit.Dp", "androidx.compose.ui.unit.dp"),
            body = "/** Spacing, radius and size tokens, in dp. */\ninternal object MerelDimens {\n$fields\n}\n",
        )
    }

    private fun renderTypography(type: Map<*, *>): String {
        val families = type.map("families").keys.map { it.toString() }
        val styles = type.objects("groups").flatMap { group ->
            val family = group.string("family")
            if (family !in families) fail("unknown font family $family")
            group.objects("styles").map { it to family }
        }
        val fields = styles.joinToString("\n") { (style, _) ->
            "${kdoc(style.string("usage"))}${INDENT}val ${TokenValues.identifier(style.string("name"))}: TextStyle,"
        }
        val arguments = styles.joinToString("\n") { (style, family) -> TokenValues.textStyle(style, family) }
        val parameters = families.joinToString(", ") { "${TokenValues.identifier(it)}: FontFamily" }
        return file(
            imports = listOf(
                "androidx.compose.runtime.Immutable",
                "androidx.compose.ui.text.TextStyle",
                "androidx.compose.ui.text.font.FontFamily",
                "androidx.compose.ui.text.font.FontWeight",
                "androidx.compose.ui.unit.em",
                "androidx.compose.ui.unit.sp",
            ),
            body = "/** Every text style of the design system. " +
                "Sizes are in sp so they follow the user's text size. */\n" +
                "@Immutable\ninternal data class MerelTypography(\n$fields\n)\n\n" +
                "/** Builds the text styles from the font families named in tokens.json. */\n" +
                "internal fun merelTypography($parameters): MerelTypography = MerelTypography(\n$arguments\n)\n",
        )
    }

    private fun renderMotion(root: Map<*, *>): String {
        val durations = root.map("duration").objects("tokens").map { token ->
            val name = TokenValues.identifier(token.string("name"))
            "${kdoc(token.string("usage") + " In milliseconds.")}${INDENT}val $name: Int = " +
                TokenValues.milliseconds(token.string("value"))
        }
        val easings = root.map("easing").objects("tokens").map { token ->
            val name = TokenValues.identifier(token.string("name"))
            "${kdoc(token.string("usage"))}${INDENT}val $name: Easing = ${TokenValues.easing(token.string("value"))}"
        }
        return file(
            imports = listOf(
                "androidx.compose.animation.core.CubicBezierEasing",
                "androidx.compose.animation.core.Easing",
            ),
            body = "/** Durations and easing curves of the design system. */\ninternal object MerelMotion {\n" +
                (durations + easings).joinToString("\n\n") + "\n}\n",
        )
    }

    private fun renderOpacity(opacity: Map<*, *>): String {
        val fields = opacity.objects("tokens").joinToString("\n\n") { token ->
            val name = TokenValues.identifier(token.string("name"))
            val value = TokenValues.floatLiteral(token.string("value"))
            "${kdoc(token.string("usage"))}${INDENT}val $name: Float = $value"
        }
        return file(
            imports = emptyList(),
            body = "/** Opacity tokens of the design system. */\ninternal object MerelOpacity {\n$fields\n}\n",
        )
    }

    private fun renderPebbles(shape: Map<*, *>): String {
        val fields = shape.objects("tokens").joinToString("\n\n") { token ->
            val name = TokenValues.identifier(token.string("name"))
            "${kdoc(token.string("usage"))}${INDENT}val $name: PebbleRadii = " +
                TokenValues.pebbleRadii(token.string("value"))
        }
        val radiiFields = TokenValues.CORNERS.joinToString("\n") { corner ->
            "${INDENT}val ${corner}X: Float,\n${INDENT}val ${corner}Y: Float,"
        }
        return file(
            imports = listOf("androidx.compose.runtime.Immutable"),
            body = "/**\n * Elliptical corner radii of a pebble, as in a CSS border-radius: " +
                "each corner has a horizontal\n * radius (X) as a fraction of the width " +
                "and a vertical radius (Y) as a fraction of the height.\n */\n" +
                "@Immutable\ninternal data class PebbleRadii(\n$radiiFields\n)\n\n" +
                "/** Pebble shape tokens. */\ninternal object MerelPebbles {\n$fields\n}\n",
        )
    }

    private fun file(imports: List<String>, body: String): String = buildString {
        append("// SPDX-License-Identifier: AGPL-3.0-only\n// $GENERATED_NOTICE\n\n")
        append("package $PACKAGE\n\n")
        if (imports.isNotEmpty()) append(imports.sorted().joinToString("\n", postfix = "\n\n") { "import $it" })
        append(body)
    }

    private fun kdoc(text: String): String = "$INDENT/** ${text.replace("*/", "* /")} */\n"
}
