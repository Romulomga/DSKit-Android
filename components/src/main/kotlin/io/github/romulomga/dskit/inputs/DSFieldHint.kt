package io.github.romulomga.dskit

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow

/**
 * As linhas da dica de um campo (o placeholder e o rótulo em repouso, dentro do campo vazio): uma, com "…", até
 * [DSFontScale.Large], para o campo manter a altura dos outros; livres daí para cima, onde cortar esconderia quase
 * tudo. O corte é só visual: o TalkBack lê o texto inteiro. Igual ao DSKit iOS 1.0.53.
 */
@Composable
internal fun fieldHintMaxLines(): Int = if (LocalDensity.current.fontScale < DSFontScale.Large) 1 else Int.MAX_VALUE

/** O placeholder de um campo, nas linhas de [fieldHintMaxLines]. */
@Composable
internal fun DSFieldPlaceholder(text: String) {
    Text(text, maxLines = fieldHintMaxLines(), overflow = TextOverflow.Ellipsis)
}
