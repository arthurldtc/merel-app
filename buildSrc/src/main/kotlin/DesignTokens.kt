// SPDX-License-Identifier: AGPL-3.0-only

import groovy.json.JsonSlurper
import java.io.File
import java.math.BigDecimal
import kotlin.math.roundToInt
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

/**
 * Turns `tokens.json` into Kotlin sources for Compose and into the few Android resources the
 * window theme needs before Compose draws. Every value it does not recognise stops the build,
 * so a token can never be silently dropped or approximated.
 */
internal object DesignTokenRenderer {
    private const val COMPOSE_DIRECTORY = "compose/eu/merel/ui/theme"
    private const val PACKAGE = "eu.merel.ui.theme"

    /** Colors the window theme shows before the first frame, so launch never flashes another color. */
    private val WINDOW_COLORS = listOf("bg")

    /** Android resource directory for each theme of tokens.json. */
    private val RESOURCE_DIRECTORIES = mapOf("light" to "values", "dark" to "values-night")
    private const val OPAQUE_ALPHA = 0xFF
    private const val CORNER_COUNT = 4
    private const val PERCENT = 100

    private val HEX_COLOR = Regex("#([0-9A-Fa-f]{6})")
    private val RGBA_COLOR = Regex("""rgba\(\s*(\d+),\s*(\d+),\s*(\d+),\s*([0-9.]+)\s*\)""")
    private val REFERENCE = Regex("""\{([a-z0-9-]+)}""")
    private val PIXELS = Regex("""([0-9.]+)px""")
    private val MILLISECONDS = Regex("""(\d+)ms""")
    private val EM = Regex("""([0-9.]+)em""")
    private val CUBIC_BEZIER = Regex("""cubic-bezier\(([^)]*)\)""")
    private val IDENTIFIER = Regex("[a-z][A-Za-z0-9]*")

    /** Corner order of a CSS border-radius value. */
    private val CORNERS = listOf("topLeft", "topRight", "bottomRight", "bottomLeft")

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
        val values = color.list("tokens").map { it.asMap("color token") }.associate { it.string("name") to it.map("value") }
        return color.list("themes").map { it.asMap("theme").string("id") }.associate { theme ->
            val directory = RESOURCE_DIRECTORIES[theme] ?: fail("no Android resource directory for theme $theme")
            val colors = WINDOW_COLORS.joinToString("\n") { name ->
                "    <color name=\"merel_${name.replace('-', '_')}\">" +
                    "${androidColor(resolveColor(name, theme, values, emptySet()))}</color>"
            }
            "android-res/$directory/merel_window_colors.xml" to
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<!-- Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit. -->\n" +
                "<resources>\n$colors\n</resources>\n"
        }
    }

    private fun androidColor(value: String): String {
        HEX_COLOR.matchEntire(value)?.let { return "#${it.groupValues[1].uppercase()}" }
        fail("unsupported window color value \"$value\"")
    }

    private fun renderColors(color: Map<*, *>): String {
        val themes = color.list("themes").map { it.asMap("theme").string("id") }
        val tokens = color.list("tokens").map { it.asMap("color token") }
        val values = tokens.associate { it.string("name") to it.map("value") }
        val fields = tokens.joinToString("\n") { token ->
            "${kdoc(token.string("usage"), "    ")}    val ${identifier(token.string("name"))}: Color,"
        }
        val instances = themes.joinToString("\n") { theme ->
            val arguments = tokens.joinToString("\n") { token ->
                val name = token.string("name")
                "    ${identifier(name)} = ${colorLiteral(resolveColor(name, theme, values, emptySet()))},"
            }
            "\ninternal val ${identifier(theme).replaceFirstChar { it.uppercase() }}MerelColors: MerelColors = " +
                "MerelColors(\n$arguments\n)\n"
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

    private fun colorLiteral(value: String): String {
        HEX_COLOR.matchEntire(value)?.let { return "Color(0xFF${it.groupValues[1].uppercase()})" }
        val rgba = RGBA_COLOR.matchEntire(value) ?: fail("unsupported color value \"$value\"")
        val (red, green, blue) = rgba.groupValues.subList(1, 4).map { it.toInt() }
        val alpha = (rgba.groupValues[4].toDouble() * OPAQUE_ALPHA).roundToInt()
        return "Color(0x%02X%02X%02X%02X)".format(alpha, red, green, blue)
    }

    private fun renderDimens(root: Map<*, *>): String {
        val fields = listOf("spacing", "radius", "size").flatMap { root.map(it).list("tokens") }
            .joinToString("\n\n") { item ->
                val token = item.asMap("dimension token")
                "${kdoc(token.string("usage"), "    ")}    val ${identifier(token.string("name"))}: Dp = " +
                    "${number(PIXELS, token.string("value"))}.dp"
            }
        return file(
            imports = listOf("androidx.compose.ui.unit.Dp", "androidx.compose.ui.unit.dp"),
            body = "/** Spacing, radius and size tokens, in dp. */\ninternal object MerelDimens {\n$fields\n}\n",
        )
    }

    private fun renderTypography(type: Map<*, *>): String {
        val families = type.map("families").keys.map { it.toString() }
        val styles = type.list("groups").flatMap { item ->
            val group = item.asMap("type group")
            val family = group.string("family")
            if (family !in families) fail("unknown font family $family")
            group.list("styles").map { it.asMap("type style") to family }
        }
        val fields = styles.joinToString("\n") { (style, _) ->
            "${kdoc(style.string("usage"), "    ")}    val ${identifier(style.string("name"))}: TextStyle,"
        }
        val arguments = styles.joinToString("\n") { (style, family) ->
            val letterSpacing = (style["letterSpacing"] as? String)
                ?.let { "\n        letterSpacing = ${number(EM, it)}.em," }
                .orEmpty()
            """
            |    ${identifier(style.string("name"))} = TextStyle(
            |        fontFamily = ${identifier(family)},
            |        fontWeight = FontWeight(${style.int("fontWeight")}),
            |        fontSize = ${number(PIXELS, style.string("fontSize"))}.sp,
            |        lineHeight = ${number(PIXELS, style.string("lineHeight"))}.sp,$letterSpacing
            |    ),
            """.trimMargin()
        }
        val parameters = families.joinToString(", ") { "${identifier(it)}: FontFamily" }
        return file(
            imports = listOf(
                "androidx.compose.runtime.Immutable",
                "androidx.compose.ui.text.TextStyle",
                "androidx.compose.ui.text.font.FontFamily",
                "androidx.compose.ui.text.font.FontWeight",
                "androidx.compose.ui.unit.em",
                "androidx.compose.ui.unit.sp",
            ),
            body = "/** Every text style of the design system. Sizes are in sp so they follow the user's text size. */\n" +
                "@Immutable\ninternal data class MerelTypography(\n$fields\n)\n\n" +
                "/** Builds the text styles from the font families named in tokens.json. */\n" +
                "internal fun merelTypography($parameters): MerelTypography = MerelTypography(\n$arguments\n)\n",
        )
    }

    private fun renderMotion(root: Map<*, *>): String {
        val durations = root.map("duration").list("tokens").map { it.asMap("duration token") }.map { token ->
            "${kdoc(token.string("usage") + " In milliseconds.", "    ")}    val ${identifier(token.string("name"))}: Int = " +
                number(MILLISECONDS, token.string("value"))
        }
        val easings = root.map("easing").list("tokens").map { it.asMap("easing token") }.map { token ->
            val value = token.string("value")
            val points = CUBIC_BEZIER.matchEntire(value)?.groupValues?.get(1)?.split(",")?.map { it.trim() }
                ?.takeIf { it.size == CORNER_COUNT }
                ?: fail("unsupported easing value \"$value\"")
            "${kdoc(token.string("usage"), "    ")}    val ${identifier(token.string("name"))}: Easing = " +
                "CubicBezierEasing(${points.joinToString(", ") { floatLiteral(it) }})"
        }
        return file(
            imports = listOf("androidx.compose.animation.core.CubicBezierEasing", "androidx.compose.animation.core.Easing"),
            body = "/** Durations and easing curves of the design system. */\ninternal object MerelMotion {\n" +
                (durations + easings).joinToString("\n\n") + "\n}\n",
        )
    }

    private fun renderOpacity(opacity: Map<*, *>): String {
        val fields = opacity.list("tokens").map { it.asMap("opacity token") }.joinToString("\n\n") { token ->
            "${kdoc(token.string("usage"), "    ")}    val ${identifier(token.string("name"))}: Float = " +
                floatLiteral(token.string("value"))
        }
        return file(imports = emptyList(), body = "/** Opacity tokens of the design system. */\ninternal object MerelOpacity {\n$fields\n}\n")
    }

    private fun renderPebbles(shape: Map<*, *>): String {
        val fields = shape.list("tokens").map { it.asMap("shape token") }.joinToString("\n\n") { token ->
            val value = token.string("value")
            val axes = value.split("/").map { axis -> axis.trim().split(Regex("\\s+")).map { percentFraction(it, value) } }
            if (axes.size != 2 || axes.any { it.size != CORNER_COUNT }) fail("unsupported shape value \"$value\"")
            val (x, y) = axes
            "${kdoc(token.string("usage"), "    ")}    val ${identifier(token.string("name"))}: PebbleRadii = PebbleRadii(\n" +
                CORNERS.indices.joinToString("") { i ->
                    "        ${CORNERS[i]}X = ${x[i]}f,\n        ${CORNERS[i]}Y = ${y[i]}f,\n"
                } + "    )"
        }
        val radiiFields = CORNERS.joinToString("\n") { "    val ${it}X: Float,\n    val ${it}Y: Float," }
        return file(
            imports = listOf("androidx.compose.runtime.Immutable"),
            body = "/**\n * Elliptical corner radii of a pebble, as in a CSS border-radius: each corner has a horizontal\n" +
                " * radius (X) as a fraction of the width and a vertical radius (Y) as a fraction of the height.\n */\n" +
                "@Immutable\ninternal data class PebbleRadii(\n$radiiFields\n)\n\n" +
                "/** Pebble shape tokens. */\ninternal object MerelPebbles {\n$fields\n}\n",
        )
    }

    private fun percentFraction(value: String, whole: String): String {
        val percent = value.removeSuffix("%").takeIf { it != value }?.toBigDecimalOrNull()
            ?: fail("unsupported shape value \"$whole\"")
        return percent.divide(BigDecimal(PERCENT)).stripTrailingZeros().toPlainString()
    }

    private fun file(imports: List<String>, body: String): String = buildString {
        append("// SPDX-License-Identifier: AGPL-3.0-only\n")
        append("// Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit.\n\n")
        append("package $PACKAGE\n\n")
        if (imports.isNotEmpty()) append(imports.sorted().joinToString("\n", postfix = "\n\n") { "import $it" })
        append(body)
    }

    private fun kdoc(text: String, indent: String): String =
        "$indent/** ${text.replace("*/", "* /")} */\n"

    private fun identifier(tokenName: String): String {
        val parts = tokenName.split("-")
        val name = parts.first() + parts.drop(1).joinToString("") { it.replaceFirstChar(Char::uppercase) }
        if (!IDENTIFIER.matches(name)) fail("token name \"$tokenName\" does not make a Kotlin identifier")
        return name
    }

    private fun number(pattern: Regex, value: String): String =
        pattern.matchEntire(value)?.groupValues?.get(1)?.toBigDecimalOrNull()?.stripTrailingZeros()?.toPlainString()
            ?: fail("unsupported value \"$value\"")

    private fun floatLiteral(value: String): String =
        (value.toBigDecimalOrNull() ?: fail("unsupported number \"$value\"")).stripTrailingZeros().toPlainString() + "f"

    private fun Any?.asMap(what: String): Map<*, *> = this as? Map<*, *> ?: fail("$what is not an object")

    private fun Map<*, *>.map(key: String): Map<*, *> = this[key].asMap(key)

    private fun Map<*, *>.list(key: String): List<*> = this[key] as? List<*> ?: fail("$key is not a list")

    private fun Map<*, *>.string(key: String): String = this[key] as? String ?: fail("$key is not a string")

    private fun Map<*, *>.int(key: String): Int = (this[key] as? Number)?.toInt() ?: fail("$key is not a number")

    private fun fail(message: String): Nothing = throw GradleException("design/tokens.json: $message")
}
