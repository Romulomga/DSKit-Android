package io.github.romulomga.dskit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * O que a navegação principal diz e quanto a letra dela cresce, num celular estreito. O texto só tem largura de verdade com
 * o desenho nativo.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavigationBehaviorTest {
    @get:Rule
    val composeRule = createComposeRule()

    // O selo, para quem não vê a tela.

    @Test
    fun theNumberOfATabIsRead() = theBadgeIsRead { Bar(it) }

    @Test
    fun theNumberIsReadInTheRailToo() = theBadgeIsRead { DSNavigationRail(items = it, selection = 0, onSelectionChange = {}) }

    @Test
    fun theNumberIsReadInTheScaffoldToo() = theBadgeIsRead { DSNavigationScaffold(items = it, selection = 0, onSelectionChange = {}) {} }

    private fun theBadgeIsRead(navigation: @Composable (List<DSNavigationItem<Int>>) -> Unit) {
        val items = listOf(
            DSNavigationItem(0, "Home", DSIcons.Home),
            DSNavigationItem(1, "Chats", DSIcons.Inbox, badgeCount = 3),
            DSNavigationItem(2, "Posts", DSIcons.Add, badgeCount = 120),
            DSNavigationItem(3, "Tasks", DSIcons.Check, badgeCount = 3, badgeDescription = "3 overdue"),
            DSNavigationItem(4, "More", DSIcons.Person, badgeCount = 0)
        )

        composeRule.setContent { DSTheme { Box(Modifier.height(640.dp)) { navigation(items) } } }

        assertEquals(null, spokenBy("Home"))
        assertEquals(listOf("Chats, 3"), spokenBy("Chats"))
        assertEquals("the same the badge shows", listOf("Posts, 99+"), spokenBy("Posts"))
        assertEquals(listOf("Tasks, 3 overdue"), spokenBy("Tasks"))
        assertEquals("a dot has no words of its own", null, spokenBy("More"))
    }

    @Test
    fun aDotIsReadWhenTheAppSaysWhatItIs() {
        composeRule.setContent {
            DSTheme { Bar(listOf(DSNavigationItem(0, "More", DSIcons.Person, badgeCount = 0, badgeDescription = "something new"))) }
        }

        assertEquals(listOf("More, something new"), spokenBy("More"))
    }

    /** Sem selo não há do que falar: a descrição sozinha é resto de quando havia. */
    @Test
    fun withoutABadgeItsDescriptionIsNotRead() {
        composeRule.setContent {
            DSTheme { Bar(listOf(DSNavigationItem(0, "Home", DSIcons.Home, badgeDescription = "nothing overdue"))) }
        }

        assertEquals(null, spokenBy("Home"))
    }

    /** O que a aba de [label] diz no lugar do rótulo; `null`, o TalkBack lê o rótulo. */
    private fun spokenBy(label: String): List<String>? = composeRule.onNode(
        hasClickAction() and hasText(label)
    ).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)

    // A letra da barra.

    @Test
    fun fourLabelsFitAtTheLargestFont() = theLabelsFit("Início", "Garagem", "Histórico", "Ajustes")

    /** Em 1,3 "Relatórios" ainda saía cortado: com cinco abas, sobram uns 58 dp para cada uma. */
    @Test
    fun fiveLongLabelsFitAtTheLargestFont() = theLabelsFit("Início", "Recibos", "Clientes", "Relatórios", "Ajustes")

    @Test
    fun theLabelsFitInTheScaffoldToo() = theLabelsFit("Início", "Recibos", "Clientes", "Relatórios", "Ajustes") {
        DSNavigationScaffold(items = it, selection = 0, onSelectionChange = {}) {}
    }

    private fun theLabelsFit(vararg labels: String, navigation: @Composable (List<DSNavigationItem<Int>>) -> Unit = { Bar(it) }) {
        show(fontScale = 2f) { navigation(itemsOf(*labels)) }

        labels.forEach { assertFalse("$it is cut", layoutOf(it).hasVisualOverflow) }
        assertEquals("one size for all of them", 1, labels.map(::sizeOf).distinct().size)
    }

    @Test
    fun shortLabelsStopGrowingAt130Percent() {
        show(fontScale = 2f) { Bar(itemsOf("A", "B", "C")) }

        assertEquals(LABEL_SIZE * 1.3f, sizeOf("A"), 0.01f)
    }

    @Test
    fun atTheNormalFontNothingChanges() {
        show(fontScale = 1f) { Bar(itemsOf("Home", "Chats", "More")) }

        assertEquals(LABEL_SIZE, sizeOf("Home"), 0.01f)
    }

    /** Um app que já segura a letra da barra por fora fica com o limite dele. */
    @Test
    fun aLimitTheAppAlreadyHasStays() {
        show(fontScale = 1.1f) { Bar(itemsOf("Home", "Chats", "More")) }

        assertEquals(LABEL_SIZE * 1.1f, sizeOf("Home"), 0.01f)
    }

    /** O trilho cresce com o rótulo: lá a letra segue a do aparelho. */
    @Test
    fun theRailFollowsThePhone() {
        show(fontScale = 2f) { DSNavigationRail(items = itemsOf("Home", "Chats"), selection = 0, onSelectionChange = {}) }

        assertEquals(LABEL_SIZE * 2f, sizeOf("Home"), 0.01f)
    }

    @Test
    fun theScreenFollowsThePhone() {
        show(fontScale = 2f) {
            DSNavigationScaffold(items = itemsOf("Home", "Chats"), selection = 0, onSelectionChange = {}) { Text("The screen") }
        }

        assertEquals(2f, layoutOf("The screen").layoutInput.density.fontScale, 0f)
        assertTrue(sizeOf("Home") <= LABEL_SIZE * 1.3f + 0.01f)
    }

    @Composable
    private fun Bar(items: List<DSNavigationItem<Int>>) = DSNavigationBar(items = items, selection = 0, onSelectionChange = {})

    private fun itemsOf(vararg labels: String) = labels.mapIndexed { index, label -> DSNavigationItem(index, label, DSIcons.Home) }

    private fun show(fontScale: Float, content: @Composable () -> Unit) {
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) { DSTheme { content() } }
        }
    }

    /** O tamanho do rótulo na tela, em dp. */
    private fun sizeOf(label: String): Float {
        val layout = layoutOf(label)
        val size: TextUnit = layout.layoutInput.style.fontSize

        return with(layout.layoutInput.density) { size.toDp().value }
    }

    private fun layoutOf(text: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()

        composeRule.onNodeWithText(text, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            it(layouts)
        }

        return layouts.single()
    }

    private companion object {
        /** O `labelMedium` do Material. */
        const val LABEL_SIZE = 12f
    }
}
