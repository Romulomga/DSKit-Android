package io.github.romulomga.dskit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** O que a navegação principal diz a quem não vê a tela. */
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

    @Composable
    private fun Bar(items: List<DSNavigationItem<Int>>) = DSNavigationBar(items = items, selection = 0, onSelectionChange = {})
}
