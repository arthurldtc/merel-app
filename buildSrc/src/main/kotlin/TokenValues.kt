// SPDX-License-Identifier: AGPL-3.0-only

import org.gradle.api.GradleException
import java.math.BigDecimal
import kotlin.math.roundToInt

/** Converts single token values of `tokens.json` into Kotlin or Android resource literals. */
internal object TokenValues {
    /** Corner order of a CSS border-radius value. */
    val CORNERS: List<String> = listOf("topLeft", "topRight", "bottomRight", "bottomLeft")

    private const val OPAQUE_ALPHA = 0xFF
    private const val PERCENT = 100
    private const val AXIS_COUNT = 2
    private const val CUBIC_BEZIER_POINTS = 4

    private val HEX_COLOR = Regex("#([0-9A-Fa-f]{6})")
    private val RGBA_COLOR = Regex("""rgba\(\s*(\d+),\s*(\d+),\s*(\d+),\s*([0-9.]+)\s*\)""")
    private val PIXELS = Regex("""([0-9.]+)px""")
    private val MILLISECONDS = Regex("""(\d+)ms""")
    private val EM = Regex("""([0-9.]+)em""")
    private val CUBIC_BEZIER = Regex("""cubic-bezier\(([^)]*)\)""")
    private val IDENTIFIER = Regex("[a-z][A-Za-z0-9]*")

    fun identifier(tokenName: String): String {
        val parts = tokenName.split("-")
        val name = parts.first() + parts.drop(1).joinToString("") { it.replaceFirstChar(Char::uppercase) }
        if (!IDENTIFIER.matches(name)) fail("token name \"$tokenName\" does not make a Kotlin identifier")
        return name
    }

    fun colorLiteral(value: String): String {
        HEX_COLOR.matchEntire(value)?.let { return "Color(0xFF${it.groupValues[1].uppercase()})" }
        val rgba = RGBA_COLOR.matchEntire(value) ?: fail("unsupported color value \"$value\"")
        val (red, green, blue) = rgba.destructured
        val alpha = (rgba.groupValues.last().toDouble() * OPAQUE_ALPHA).roundToInt()
        return "Color(0x%02X%02X%02X%02X)".format(alpha, red.toInt(), green.toInt(), blue.toInt())
    }

    fun androidColor(value: String): String {
        val hex = HEX_COLOR.matchEntire(value) ?: fail("unsupported window color value \"$value\"")
        return "#${hex.groupValues[1].uppercase()}"
    }

    fun pixels(value: String): String = number(PIXELS, value)

    fun milliseconds(value: String): String = number(MILLISECONDS, value)

    fun floatLiteral(value: String): String =
        (value.toBigDecimalOrNull() ?: fail("unsupported number \"$value\"")).stripTrailingZeros().toPlainString() + "f"

    fun easing(value: String): String {
        val points = CUBIC_BEZIER.matchEntire(value)?.groupValues?.get(1)?.split(",")?.map { it.trim() }
        if (points?.size != CUBIC_BEZIER_POINTS) fail("unsupported easing value \"$value\"")
        return "CubicBezierEasing(${points.joinToString(", ") { floatLiteral(it) }})"
    }

    fun textStyle(style: Map<*, *>, family: String): String {
        val letterSpacing = (style["letterSpacing"] as? String)
            ?.let { "\n        letterSpacing = ${number(EM, it)}.em," }
            .orEmpty()
        return """
            |    val ${identifier(style.string("name"))}: TextStyle = TextStyle(
            |        fontFamily = ${identifier(family)},
            |        fontWeight = FontWeight.W${style.int("fontWeight")},
            |        fontSize = ${pixels(style.string("fontSize"))}.sp,
            |        lineHeight = ${pixels(style.string("lineHeight"))}.sp,$letterSpacing
            |    )
        """.trimMargin()
    }

    fun pebbleRadii(value: String): String {
        val axes = value.split("/").map { axis -> axis.trim().split(Regex("\\s+")).map { percentFraction(it, value) } }
        if (axes.size != AXIS_COUNT || axes.any { it.size != CORNERS.size }) fail("unsupported shape value \"$value\"")
        val (x, y) = axes
        val arguments = CORNERS.indices.joinToString("") { i ->
            "        ${CORNERS[i]}X = ${x[i]}f,\n        ${CORNERS[i]}Y = ${y[i]}f,\n"
        }
        return "PebbleRadii(\n$arguments    )"
    }

    private fun percentFraction(value: String, whole: String): String {
        val percent = value.removeSuffix("%").takeIf { it != value }?.toBigDecimalOrNull()
            ?: fail("unsupported shape value \"$whole\"")
        return percent.divide(BigDecimal(PERCENT)).stripTrailingZeros().toPlainString()
    }

    private fun number(pattern: Regex, value: String): String =
        pattern.matchEntire(value)?.groupValues?.get(1)?.toBigDecimalOrNull()?.stripTrailingZeros()?.toPlainString()
            ?: fail("unsupported value \"$value\"")
}

internal fun Any?.asMap(what: String): Map<*, *> = this as? Map<*, *> ?: fail("$what is not an object")

internal fun Map<*, *>.map(key: String): Map<*, *> = this[key].asMap(key)

internal fun Map<*, *>.objects(key: String): List<Map<*, *>> =
    (this[key] as? List<*> ?: fail("$key is not a list")).map { it.asMap("an item of $key") }

internal fun Map<*, *>.string(key: String): String = this[key] as? String ?: fail("$key is not a string")

internal fun Map<*, *>.int(key: String): Int = (this[key] as? Number)?.toInt() ?: fail("$key is not a number")

internal fun fail(message: String): Nothing = throw GradleException("design/tokens.json: $message")
