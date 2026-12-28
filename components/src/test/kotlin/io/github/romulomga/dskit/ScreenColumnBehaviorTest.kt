package io.github.romulomga.dskit

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Onde para o campo que a tela procura, como o primeiro erro depois de um Salvar recusado. A [DSScreenColumn] rola por
 * baixo das barras, e um campo encostado na borda dela fica atrás de uma.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xhdpi")
class ScreenColumnBehaviorTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val first = FocusRequester()

    private val last = FocusRequester()

    private var bars = PaddingValues()

    @Test
    fun aFieldAboveStopsUnderTheTopBar() {
        showForm()
        composeRule.onNodeWithTag(LAST).performScrollTo()

        composeRule.runOnIdle { first.requestFocus() }
        composeRule.waitForIdle()

        val top = composeRule.onNodeWithTag(FIRST).fetchSemanticsNode().boundsInRoot.top
        assertTrue("the field starts at $top, behind the top bar, that ends at $topBarEnd", top >= topBarEnd - 1)
    }

    @Test
    fun aFieldBelowStopsOverTheBottomBar() {
        showForm()

        composeRule.runOnIdle { last.requestFocus() }
        composeRule.waitForIdle()

        val bottom = composeRule.onNodeWithTag(LAST).fetchSemanticsNode().boundsInRoot.bottom
        assertTrue("the field ends at $bottom, behind the bottom bar, that starts at $bottomBarStart", bottom <= bottomBarStart + 1)
    }

    private val density: Density get() = composeRule.density

    private val topBarEnd: Float get() = with(density) { bars.calculateTopPadding().toPx() }

    private val bottomBarStart: Float
        get() = composeRule.onNodeWithTag(SCREEN).fetchSemanticsNode().boundsInRoot.bottom -
            with(density) { bars.calculateBottomPadding().toPx() }

    private fun showForm() {
        composeRule.setContent {
            DSTheme {
                DSScreen(
                    title = "Form",
                    modifier = Modifier.testTag(SCREEN),
                    bottomBar = {
                        DSNavigationBar(listOf(DSNavigationItem(0, "Home", DSIcons.Home)), selection = 0, onSelectionChange = {})
                    }
                ) { padding ->
                    bars = padding

                    DSScreenColumn(padding) {
                        repeat(FIELDS) { index ->
                            DSTextField(value = "", onValueChange = {}, label = "Field $index", modifier = Modifier.markedAt(index))
                        }
                    }
                }
            }
        }
    }

    private fun Modifier.markedAt(index: Int): Modifier = when (index) {
        0 -> testTag(FIRST).focusRequester(first)
        FIELDS - 1 -> testTag(LAST).focusRequester(last)
        else -> this
    }

    private companion object {
        const val FIELDS = 16
        const val FIRST = "first"
        const val LAST = "last"
        const val SCREEN = "screen"
    }
}
