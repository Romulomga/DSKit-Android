package io.github.romulomga.dskit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** O título fora do campo (`LocalDSTextFieldLabelStyle`): o `modifier` de quem chama continua valendo. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LabelAboveBehaviorTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theAppStylePutsTheTitleAboveAndAnExplicitFloatingStillWins() {
        composeRule.setContent {
            DSTheme {
                CompositionLocalProvider(LocalDSTextFieldLabelStyle provides DSTextFieldLabelStyle.Above) {
                    Column {
                        DSTextField(value = "", onValueChange = {}, label = "Name", modifier = Modifier.testTag("above"))

                        DSTextField(
                            value = "",
                            onValueChange = {},
                            label = "Search",
                            modifier = Modifier.testTag("floating"),
                            labelStyle = DSTextFieldLabelStyle.Floating
                        )
                    }
                }
            }
        }

        val above = composeRule.onNodeWithTag("above").fetchSemanticsNode().boundsInRoot
        val field = composeRule.onNodeWithContentDescription("Name").fetchSemanticsNode().boundsInRoot

        assertTrue("the field starts under the title", field.top > above.top)
        assertEquals(above.bottom, field.bottom, 1f)

        composeRule.onNodeWithText("Search").assertExists()
    }

    @Test
    fun aRowWeightAMinimumHeightAndAFocusRequesterOnTheModifierStillWork() {
        val focus = FocusRequester()
        var focused = false

        composeRule.setContent {
            DSTheme {
                CompositionLocalProvider(LocalDSTextFieldLabelStyle provides DSTextFieldLabelStyle.Above) {
                    Column {
                        Row(Modifier.width(400.dp)) {
                            DSTextField(value = "", onValueChange = {}, label = "Number", modifier = Modifier.weight(1f).testTag("left"))

                            DSDropdownField(
                                selection = null,
                                onSelectionChange = {},
                                options = listOf(DSOption("RJ", "RJ")),
                                label = "State",
                                modifier = Modifier.weight(1f).testTag("right")
                            )
                        }

                        DSTextField(
                            value = "",
                            onValueChange = {},
                            label = "Comment",
                            singleLine = false,
                            modifier = Modifier
                                .heightIn(min = 200.dp)
                                .focusRequester(focus)
                                .onFocusChanged { focused = it.isFocused }
                                .testTag("comment")
                        )
                    }
                }
            }
        }

        val left = composeRule.onNodeWithTag("left").fetchSemanticsNode().boundsInRoot
        val right = composeRule.onNodeWithTag("right").fetchSemanticsNode().boundsInRoot
        val comment = composeRule.onNodeWithTag("comment").fetchSemanticsNode().boundsInRoot
        val commentField = composeRule.onNodeWithContentDescription("Comment").fetchSemanticsNode().boundsInRoot

        assertEquals("the two weighted fields split the row", left.width, right.width, 1f)
        assertEquals("the minimum height counts the title too", 200f * composeRule.density.density, comment.height, 1f)
        assertTrue("the field takes what the title leaves", commentField.height < comment.height)

        composeRule.runOnIdle { focus.requestFocus() }

        composeRule.onNodeWithContentDescription("Comment").assertIsFocused()
        assertTrue("the focus listener on the modifier hears the field", focused)
    }
}
