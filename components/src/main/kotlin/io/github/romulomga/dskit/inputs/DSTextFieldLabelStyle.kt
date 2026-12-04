package io.github.romulomga.dskit

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.offset

/**
 * Onde fica o rótulo do [DSTextField] e do [DSDropdownField]: [Floating] é o do Material 3, dentro do campo e subindo
 * para a borda ao focar; [Above] é o título fora, em cima do campo, como o `DSTextField(title:)` do iOS, e a dica
 * ([DSTextField] `placeholder`) fica dentro do campo vazio.
 */
public enum class DSTextFieldLabelStyle { Floating, Above }

/**
 * O estilo de rótulo do app inteiro, como o [LocalDSTopAppBarStyle]: o tema do app liga
 * `CompositionLocalProvider(LocalDSTextFieldLabelStyle provides DSTextFieldLabelStyle.Above)`, e todo campo passa a ter
 * o título fora. O campo que passa `labelStyle` vence (uma busca fica [DSTextFieldLabelStyle.Floating]). Padrão:
 * [DSTextFieldLabelStyle.Floating], o Material.
 */
public val LocalDSTextFieldLabelStyle: ProvidableCompositionLocal<DSTextFieldLabelStyle> =
    staticCompositionLocalOf { DSTextFieldLabelStyle.Floating }

/**
 * O título em cima do [field]. O [modifier] de quem chama fica neste nó, o filho direto de quem posiciona: o `weight` de
 * uma linha, a altura mínima, o `focusRequester` e o `onFocusChanged` (o campo é o único alvo de foco dentro) continuam
 * valendo. A altura mínima que sobra vai para o campo. O título é texto de verdade, fora da árvore do TalkBack: o campo
 * leva o rótulo como descrição.
 */
@Composable
internal fun LabelAbove(label: String, modifier: Modifier, field: @Composable () -> Unit) {
    val gap = DSSpacing.xs

    Layout(
        modifier = modifier,
        content = {
            Text(
                text = label,
                modifier = Modifier.clearAndSetSemantics {},
                style = DSTheme.typography.labelLarge,
                color = DSTheme.colors.onSurface
            )

            field()
        }
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val title = measurables[0].measure(loose)
        val top = title.height + gap.roundToPx()
        val input = measurables[1].measure(constraints.offset(vertical = -top))
        val width = maxOf(input.width, title.width).coerceIn(constraints.minWidth, constraints.maxWidth)

        layout(width, (top + input.height).coerceIn(constraints.minHeight, constraints.maxHeight)) {
            title.placeRelative(0, 0)
            input.placeRelative(0, top)
        }
    }
}
