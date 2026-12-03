package io.github.romulomga.dskit

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

/**
 * A escala de tipo do Material 3 (display, headline, title, body, label) com a família de fonte do app.
 * Tamanhos, pesos e entrelinhas são os do Material. Com a fonte da marca, a família muda e o espaço entre letras
 * do Material sai: ele é calibrado para a Roboto, e numa fonte mais larga (a Raleway) deixava cada palavra uns 6 %
 * mais larga que no iOS, onde a fonte da marca não leva espaço extra. Em `sp`, então escala com a fonte do sistema.
 */
public object DSTypography {
    /**
     * A escala do Material com [fontFamily] em todos os estilos e sem o espaço entre letras do Material; `null`
     * mantém a fonte do sistema (Roboto) com a escala do Material intacta.
     */
    public fun create(fontFamily: FontFamily? = null): Typography {
        val base = Typography()
        if (fontFamily == null) return base

        fun TextStyle.withFamily() = copy(fontFamily = fontFamily, letterSpacing = 0.sp)

        return Typography(
            displayLarge = base.displayLarge.withFamily(),
            displayMedium = base.displayMedium.withFamily(),
            displaySmall = base.displaySmall.withFamily(),
            headlineLarge = base.headlineLarge.withFamily(),
            headlineMedium = base.headlineMedium.withFamily(),
            headlineSmall = base.headlineSmall.withFamily(),
            titleLarge = base.titleLarge.withFamily(),
            titleMedium = base.titleMedium.withFamily(),
            titleSmall = base.titleSmall.withFamily(),
            bodyLarge = base.bodyLarge.withFamily(),
            bodyMedium = base.bodyMedium.withFamily(),
            bodySmall = base.bodySmall.withFamily(),
            labelLarge = base.labelLarge.withFamily(),
            labelMedium = base.labelMedium.withFamily(),
            labelSmall = base.labelSmall.withFamily()
        )
    }
}
