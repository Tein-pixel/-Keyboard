package com.tein.keyboard

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

data class ThemePalette(
    val name: String,
    val background: Int,
    val key: Int,
    val keyAlt: Int,
    val text: Int,
    val accent: Int,
    val outline: Int,
    val glass: Boolean = false,
    val raised: Boolean = false
)

object ThemePalettes {
    private fun c(value: String) = Color.parseColor(value)
    private fun p(
        name: String,
        background: String,
        key: String,
        keyAlt: String,
        text: String,
        accent: String,
        outline: String,
        glass: Boolean = false,
        raised: Boolean = false
    ) = ThemePalette(name, c(background), c(key), c(keyAlt), c(text), c(accent), c(outline), glass, raised)

    private val palettes = listOf(
        p("Classic Light", "#DDE1E8", "#FFFFFF", "#C7CDD8", "#202531", "#4778D8", "#FFFFFF"),
        p("Classic Dark", "#20232B", "#414651", "#30343E", "#F4F5F8", "#91B4FF", "#667080"),
        p("iOS Light", "#D4D8E0", "#FAFAFC", "#B9BFCA", "#20232A", "#3979E6", "#FFFFFF"),
        p("iOS Dark", "#24262C", "#484A52", "#33353D", "#FFFFFF", "#82AFFF", "#747984"),
        p("Liquid Glass", "#B91C2638", "#A6FFFFFF", "#72DDE8FF", "#FFFFFF", "#9FCBFF", "#BFFFFFFF", true),
        p("Liquid Glass Light", "#B9E8EDF5", "#CFFFFFFF", "#A8FFFFFF", "#18202E", "#477DE0", "#F8FFFFFF", true),
        p("Liquid Glass Blue", "#B91B3558", "#9DDBEEFF", "#64A9D7FF", "#F8FCFF", "#83CEFF", "#C5E8FF", true),
        p("Frosted Glass", "#B91B263A", "#9AFFFFFF", "#5EFFFFFF", "#FFFFFF", "#A5CCFF", "#AFFFFFFF", true),
        p("Frosted Light", "#B9E6EAF2", "#CFFFFFFF", "#B8D6E0F0", "#172338", "#527FCB", "#F8FFFFFF", true),
        p("Clear Glass", "#50475B70", "#48FFFFFF", "#32FFFFFF", "#FFFFFF", "#B5E3FF", "#98FFFFFF", true),
        p("AMOLED", "#000000", "#161616", "#252525", "#FFFFFF", "#8AB4FF", "#454545"),
        p("Graphite", "#24272D", "#41454D", "#30343B", "#F3F4F6", "#B5C4D8", "#69717D"),
        p("Graphite Blue", "#182331", "#2C4056", "#233448", "#EEF6FF", "#75B9F2", "#49647E"),
        p("Carbon", "#101318", "#20252D", "#303741", "#E8EDF3", "#9AAFC8", "#4D5868"),
        p("Steel", "#AEB7C2", "#E5E9ED", "#929EAA", "#1B2632", "#477CA8", "#F8FAFC", false, true),
        p("Silver", "#D8DDE2", "#F8FAFC", "#B7C0C9", "#28323D", "#587E9F", "#FFFFFF", false, true),
        p("Metallic", "#30343A", "#777F88", "#565E67", "#FFFFFF", "#D8E5F1", "#AEB8C3", false, true),
        p("Ocean", "#102D43", "#1E506D", "#173D58", "#F2FBFF", "#58D6E8", "#477C91"),
        p("Deep Ocean", "#071D2B", "#123A52", "#0D2C42", "#E4F8FF", "#48C7E8", "#27566E"),
        p("Arctic", "#D8EAF4", "#F6FCFF", "#B9D4E4", "#19364B", "#398DBD", "#FFFFFF"),
        p("Glacier", "#C8E6EF", "#ECFAFD", "#A9D1E0", "#173947", "#2E98B6", "#F5FFFF"),
        p("Cyan", "#0E3039", "#19535F", "#143F49", "#E8FCFF", "#4DE1F4", "#397D89"),
        p("Teal", "#123A38", "#23645F", "#194C49", "#E8FFFC", "#61D5C4", "#438F86"),
        p("Mint", "#D8E8E2", "#F4FFF9", "#B8D8CB", "#1C332B", "#319B78", "#FFFFFF"),
        p("Sage", "#D7DFD2", "#F3F7EE", "#B7C8B2", "#26362A", "#638B67", "#FFFFFF"),
        p("Forest", "#142D25", "#27513E", "#1D3E30", "#EFFBF2", "#81C995", "#456D55"),
        p("Emerald", "#0E3C33", "#17634F", "#124C40", "#E8FFF5", "#53E0A5", "#367D6A"),
        p("Lime", "#29351A", "#4A6129", "#394A20", "#F5FFE9", "#B8E86B", "#718B48"),
        p("Citrus", "#E5E8C9", "#F8F9E8", "#C6D18F", "#30391D", "#879C35", "#FFFFFF"),
        p("Solar", "#342C19", "#5C4A24", "#453719", "#FFF8E6", "#FFC85A", "#967B42"),
        p("Amber", "#3B2A14", "#68481E", "#513716", "#FFF5DF", "#FFBF59", "#A67B3E"),
        p("Gold", "#3C321B", "#75602D", "#57461F", "#FFFBEA", "#F0D27A", "#A18B4D"),
        p("Peach", "#F1DCCF", "#FFF3EA", "#DDB9A6", "#4A3025", "#D98A69", "#FFFFFF"),
        p("Coral", "#4B2828", "#794341", "#5D3333", "#FFF1EC", "#FF9988", "#A96661"),
        p("Sunset", "#382A39", "#65404E", "#4A3448", "#FFF6F0", "#FFAE83", "#A66B78"),
        p("Rose", "#E9D5DC", "#FDF2F5", "#D5B6C2", "#422A35", "#C96E91", "#FFFFFF"),
        p("Blush", "#F0DFE5", "#FFF7FA", "#DABFCB", "#49323D", "#C981A0", "#FFFFFF"),
        p("Sakura", "#F5DCE9", "#FFF3F8", "#E6BBD2", "#4B2A3B", "#D77EAC", "#FFFFFF"),
        p("Cherry", "#3C202B", "#683044", "#4F2636", "#FFF0F5", "#F07BA7", "#9B536D"),
        p("Wine", "#321D2B", "#563044", "#402536", "#FFF1F7", "#D77AA7", "#89516D"),
        p("Lavender", "#E5DDF1", "#F8F2FF", "#CBBCE0", "#332942", "#9469D6", "#FFFFFF"),
        p("Violet", "#281C3C", "#4A3270", "#382650", "#F8F0FF", "#C49BFF", "#7859A3"),
        p("Royal Purple", "#281B4A", "#46317A", "#35245D", "#F8F3FF", "#B69AFF", "#705BA6"),
        p("Plum", "#332338", "#5B3C61", "#452D4B", "#FFF3FF", "#D79BDD", "#875F8B"),
        p("Midnight", "#17152B", "#322E50", "#24213E", "#F7F2FF", "#B29CFF", "#6B6093"),
        p("Galaxy", "#171629", "#2D2A4B", "#201F39", "#F4F0FF", "#9F9BFF", "#5F5D91"),
        p("Neon", "#10151D", "#1C2833", "#263441", "#F5FCFF", "#55F2D0", "#4BDFC6"),
        p("Cyberpunk", "#180F27", "#34204A", "#251735", "#FFF2FF", "#FF4FD8", "#85539C"),
        p("Synthwave", "#20102F", "#40205B", "#2F1745", "#FBEAFF", "#FF75CB", "#8753A7"),
        p("Terminal", "#101812", "#1B2B20", "#24392A", "#D5F5D9", "#86D995", "#497957"),
        p("Matrix", "#06180C", "#0D2D17", "#153C21", "#C9FFD3", "#47F477", "#287B43"),
        p("Material You Light", "#E4E3EC", "#F8F7FF", "#D3D0E2", "#242337", "#6750A4", "#FFFFFF"),
        p("Material You Dark", "#211F2A", "#383544", "#2D2A38", "#F1EFFA", "#D0BCFF", "#5F596F"),
        p("Paper", "#E8E2D6", "#F8F4EA", "#D6CDBD", "#353129", "#80705A", "#FFFFFF"),
        p("Sand", "#DCCDB5", "#F2E8D6", "#C8B494", "#42392B", "#9B7951", "#FFFFFF"),
        p("Mocha", "#30251F", "#574238", "#41322A", "#FFF4E9", "#C99C75", "#876957"),
        p("Retro", "#D9D0B9", "#F4EAD2", "#C0AE88", "#37362A", "#9B784D", "#FFFFFF"),
        p("Clay", "#D9C4B4", "#F0DED0", "#C7A995", "#3F302A", "#A76E53", "#FFFFFF"),
        p("Transparent", "#403A4658", "#70FFFFFF", "#40FFFFFF", "#FFFFFF", "#9ACBFF", "#90FFFFFF", true),
        p("Transparent Light", "#50E8EDF5", "#A8FFFFFF", "#72D9E1ED", "#1B2533", "#477DE0", "#BFFFFFFF", true)
    )

    val names: List<String> = palettes.map { it.name }

    fun get(name: String): ThemePalette =
        palettes.firstOrNull { it.name == name } ?: palettes.first()

    fun resolve(context: Context, selectedName: String, mode: String): ThemePalette {
        val isNight = when (mode) {
            "Light" -> false
            "Dark" -> true
            else -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        }
        val counterpart = when (selectedName) {
            "Classic Light", "Classic Dark" -> if (isNight) "Classic Dark" else "Classic Light"
            "iOS Light", "iOS Dark" -> if (isNight) "iOS Dark" else "iOS Light"
            "Material You Light", "Material You Dark" -> if (isNight) "Material You Dark" else "Material You Light"
            "Liquid Glass", "Liquid Glass Light" -> if (isNight) "Liquid Glass" else "Liquid Glass Light"
            "Transparent", "Transparent Light" -> if (isNight) "Transparent" else "Transparent Light"
            else -> selectedName
        }
        return get(counterpart)
    }
}
