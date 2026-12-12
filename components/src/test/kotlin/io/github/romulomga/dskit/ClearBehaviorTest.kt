package io.github.romulomga.dskit

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** O botão de limpar do `DSTextField` e o `onClear`: só o "x" avisa quem chamou (o `onClear` do DSKit iOS 1.0.54). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ClearBehaviorTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theClearButtonEmptiesTheTextAndThenCallsOnClearOnce() {
        val calls = mutableListOf<String>()

        composeRule.setContent {
            DSTheme {
                var text by remember { mutableStateOf("Ipanema") }

                DSTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        calls += "value:$it"
                    },
                    label = "Search",
                    clearable = true,
                    onClear = { calls += "clear" }
                )
            }
        }

        composeRule.onNodeWithContentDescription("Clear").performClick()

        composeRule.runOnIdle { assertEquals(listOf("value:", "clear"), calls) }
    }

    @Test
    fun typingTheTextAwayNeverCallsOnClear() {
        val calls = mutableListOf<String>()

        composeRule.setContent {
            DSTheme {
                var text by remember { mutableStateOf("Ipanema") }

                DSTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        calls += "value:$it"
                    },
                    label = "Search",
                    clearable = true,
                    onClear = { calls += "clear" }
                )
            }
        }

        composeRule.onNodeWithText("Ipanema").performTextClearance()

        composeRule.runOnIdle { assertEquals(listOf("value:"), calls) }
    }

    @Test
    fun withoutOnClearTheButtonStillEmptiesTheText() {
        var text = "Ipanema"

        composeRule.setContent {
            DSTheme {
                var value by remember { mutableStateOf(text) }

                DSTextField(
                    value = value,
                    onValueChange = {
                        value = it
                        text = it
                    },
                    label = "Search",
                    clearable = true
                )
            }
        }

        composeRule.onNodeWithContentDescription("Clear").performClick()

        composeRule.runOnIdle { assertEquals("", text) }
    }
}
