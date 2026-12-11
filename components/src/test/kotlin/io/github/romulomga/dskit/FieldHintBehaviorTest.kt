package io.github.romulomga.dskit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A dica de um campo (placeholder e rótulo em repouso): uma linha com "…" até [DSFontScale.Large], livre daí para
 * cima; o TalkBack lê o texto inteiro. O texto só tem largura de verdade com o desenho nativo.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FieldHintBehaviorTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun show(fontScale: Float, field: @Composable () -> Unit) {
        composeRule.setContent {
            val density = LocalDensity.current

            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                DSTheme { field() }
            }
        }
    }

    private fun focusTheField() {
        composeRule.onNode(hasSetTextAction()).performClick()
        composeRule.waitForIdle()
    }

    /** As linhas do `Text` com [text] (não o campo editável, que também responde ao texto). */
    private fun linesOf(text: String): Int {
        val layouts = mutableListOf<TextLayoutResult>()
        val node = SemanticsMatcher.expectValue(SemanticsProperties.Text, listOf(AnnotatedString(text))) and
            !SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)

        composeRule.onNode(node, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

        return layouts.single().lineCount
    }

    private fun heightOf(tag: String): Float = composeRule.onNodeWithTag(tag).fetchSemanticsNode().size.height.toFloat()

    @Composable
    private fun LongHintField(placeholder: String, tag: String = "field") {
        DSTextField(
            value = "",
            onValueChange = {},
            label = "Search",
            placeholder = placeholder,
            leadingIcon = DSIcons.Search,
            clearable = true,
            modifier = Modifier.width(FieldWidth).testTag(tag)
        )
    }

    @Composable
    private fun RestingLabelField(label: String) {
        DSTextField(value = "", onValueChange = {}, label = label, leadingIcon = DSIcons.Search, modifier = Modifier.width(FieldWidth))
    }

    @Test
    fun aLongPlaceholderStaysOnOneLineAtTheDefaultFont() {
        show(1f) { LongHintField(LongPlaceholder) }
        focusTheField()

        assertEquals(1, linesOf(LongPlaceholder))
    }

    @Test
    fun aLongPlaceholderKeepsTheHeightOfAShortOneAtTheDefaultFont() {
        show(1f) {
            // O título em cima do campo deixa os dois placeholders à vista sem foco.
            CompositionLocalProvider(LocalDSTextFieldLabelStyle provides DSTextFieldLabelStyle.Above) {
                Column {
                    LongHintField("Search", tag = "short")

                    LongHintField(LongPlaceholder, tag = "long")
                }
            }
        }

        assertEquals(heightOf("short"), heightOf("long"), 0.5f)
    }

    @Test
    fun aLongPlaceholderStaysOnOneLineJustBelowTheLargeFont() {
        show(1.3f) { LongHintField(LongPlaceholder) }
        focusTheField()

        assertEquals(1, linesOf(LongPlaceholder))
    }

    @Test
    fun aLongPlaceholderWrapsAtTheLargeFontAndTheFieldGrows() {
        show(2f) {
            // O título em cima do campo deixa os dois placeholders à vista sem foco.
            CompositionLocalProvider(LocalDSTextFieldLabelStyle provides DSTextFieldLabelStyle.Above) {
                Column {
                    LongHintField("Search", tag = "short")

                    LongHintField(LongPlaceholder, tag = "long")
                }
            }
        }

        assertTrue(linesOf(LongPlaceholder) >= 2)
        assertTrue(heightOf("long") > heightOf("short"))
    }

    @Test
    fun aLongRestingLabelStaysOnOneLineAtTheDefaultFont() {
        show(1f) { RestingLabelField(LongPlaceholder) }

        assertEquals(1, linesOf(LongPlaceholder))
    }

    @Test
    fun aLongRestingLabelWrapsAtTheLargeFont() {
        show(2f) { RestingLabelField(LongPlaceholder) }

        assertTrue(linesOf(LongPlaceholder) >= 2)
    }

    @Test
    fun theCutHintStillExposesTheWholeText() {
        show(1f) { LongHintField(LongPlaceholder) }
        focusTheField()

        val node = SemanticsMatcher.expectValue(SemanticsProperties.Text, listOf(AnnotatedString(LongPlaceholder)))

        composeRule.onNode(node, useUnmergedTree = true).assertExists()
    }

    @Test
    fun theDecimalFieldPlaceholderFollowsTheSameRule() {
        show(1f) {
            DSDecimalField(
                value = null,
                onValueChange = {},
                label = "Weight",
                placeholder = LongPlaceholder,
                modifier = Modifier.width(FieldWidth)
            )
        }
        focusTheField()

        assertEquals(1, linesOf(LongPlaceholder))
    }

    @Test
    fun theAutocompletePlaceholderAndRestingLabelFollowTheSameRule() {
        show(1f) {
            DSAutocompleteField(
                query = "",
                onQueryChange = {},
                suggestions = emptyList<DSOption<String>>(),
                onSuggestionSelect = {},
                label = LongLabel,
                placeholder = LongPlaceholder,
                modifier = Modifier.width(FieldWidth)
            )
        }

        assertEquals(1, linesOf(LongLabel))

        focusTheField()

        assertEquals(1, linesOf(LongPlaceholder))
    }

    @Test
    fun theAutocompletePlaceholderWrapsAtTheLargeFont() {
        show(2f) {
            DSAutocompleteField(
                query = "",
                onQueryChange = {},
                suggestions = emptyList<DSOption<String>>(),
                onSuggestionSelect = {},
                label = "City",
                placeholder = LongPlaceholder,
                modifier = Modifier.width(FieldWidth)
            )
        }
        focusTheField()

        assertTrue(linesOf(LongPlaceholder) >= 2)
    }
}

private val FieldWidth = 220.dp
private const val LongPlaceholder = "Type the code, the description or the address of the listing"
private const val LongLabel = "Type the name of the neighborhood, city or condominium"
