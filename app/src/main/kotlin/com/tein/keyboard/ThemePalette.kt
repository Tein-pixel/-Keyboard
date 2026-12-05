package com.tein.keyboard

import android.graphics.Color

data class ThemePalette(
    val name: String,
    val background: Int,
    val key: Int,
    val keyAlt: Int,
    val text: Int,
    val accent: Int,
    val outline: Int,
    val glass: Boolean = false
)

object ThemePalettes {
    val names = listOf(
        "Classic Light", "Classic Dark", "iOS Light", "iOS Dark",
        "Liquid Glass", "Liquid Glass Light", "Frosted Glass", "AMOLED",
        "Ocean", "Midnight", "Lavender", "Mint", "Sunset", "Neon",
        "Material", "Monochrome", "Transparent"
    )

    private fun c(value: String) = Color.parseColor(value)

    private val palettes = listOf(
        ThemePalette("Classic Light", c("#DDE1E8"), c("#FFFFFF"), c("#C7CDD8"), c("#202531"), c("#4778D8"), c("#FFFFFF")),
        ThemePalette("Classic Dark", c("#20232B"), c("#414651"), c("#30343E"), c("#F4F5F8"), c("#91B4FF"), c("#667080")),
        ThemePalette("iOS Light", c("#D4D8E0"), c("#FAFAFC"), c("#B9BFCA"), c("#20232A"), c("#3979E6"), c("#FFFFFF")),
        ThemePalette("iOS Dark", c("#24262C"), c("#484A52"), c("#33353D"), c("#FFFFFF"), c("#82AFFF"), c("#747984")),
        ThemePalette("Liquid Glass", c("#B91C2638"), c("#A6FFFFFF"), c("#72DDE8FF"), c("#FFFFFF"), c("#9FCBFF"), c("#BFFFFFFF"), true),
        ThemePalette("Liquid Glass Light", c("#B9E8EDF5"), c("#CFFFFFFF"), c("#A8FFFFFF"), c("#18202E"), c("#477DE0"), c("#F8FFFFFF"), true),
        ThemePalette("Frosted Glass", c("#B91B263A"), c("#9AFFFFFF"), c("#5EFFFFFF"), c("#FFFFFF"), c("#A5CCFF"), c("#AFFFFFFF"), true),
        ThemePalette("AMOLED", c("#000000"), c("#161616"), c("#252525"), c("#FFFFFF"), c("#8AB4FF"), c("#454545")),
        ThemePalette("Ocean", c("#102D43"), c("#1E506D"), c("#173D58"), c("#F2FBFF"), c("#58D6E8"), c("#477C91")),
        ThemePalette("Midnight", c("#17152B"), c("#322E50"), c("#24213E"), c("#F7F2FF"), c("#B29CFF"), c("#6B6093")),
        ThemePalette("Lavender", c("#E5DDF1"), c("#F8F2FF"), c("#CBBCE0"), c("#332942"), c("#9469D6"), c("#FFFFFF")),
        ThemePalette("Mint", c("#D8E8E2"), c("#F4FFF9"), c("#B8D8CB"), c("#1C332B"), c("#319B78"), c("#FFFFFF")),
        ThemePalette("Sunset", c("#382A39"), c("#65404E"), c("#4A3448"), c("#FFF6F0"), c("#FFAE83"), c("#A66B78")),
        ThemePalette("Neon", c("#10151D"), c("#1C2833"), c("#263441"), c("#F5FCFF"), c("#55F2D0"), c("#4BDFC6")),
        ThemePalette("Material", c("#DDE2EE"), c("#F7F8FC"), c("#C9D1E1"), c("#202538"), c("#536FCB"), c("#FFFFFF")),
        ThemePalette("Monochrome", c("#BFC0C2"), c("#F2F2F2"), c("#A3A5A8"), c("#111111"), c("#444444"), c("#FFFFFF")),
        ThemePalette("Transparent", c("#403A4658"), c("#70FFFFFF"), c("#40FFFFFF"), c("#FFFFFF"), c("#9ACBFF"), c("#90FFFFFF"), true)
    )

    fun get(name: String): ThemePalette =
        palettes.firstOrNull { it.name == name } ?: palettes.first()
}
