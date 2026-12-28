package io.github.romulomga.dskit

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** O nome que o TalkBack lê no botão flutuante com texto: o Material deixa o texto fora da leitura. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FabBehaviorTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theFabIsCalledByItsText() {
        composeRule.setContent { DSTheme { DSExtendedFab("New post", DSIcons.Add, onClick = {}) } }

        composeRule.onNode(hasClickAction()).assertContentDescriptionEquals("New post")
    }

    @Test
    fun withOnlyTheIconItKeepsItsName() {
        composeRule.setContent { DSTheme { DSExtendedFab("New post", DSIcons.Add, onClick = {}, expanded = false) } }

        composeRule.onNode(hasClickAction()).assertContentDescriptionEquals("New post")
    }

    /** Os apps que já davam o nome pelo `modifier`, por falta dele aqui, continuam com um só. */
    @Test
    fun aNameTheAppGivesIsNotReadTwice() {
        composeRule.setContent {
            DSTheme {
                DSExtendedFab("New post", DSIcons.Add, onClick = {}, modifier = Modifier.semantics { contentDescription = "Write a post" })
            }
        }

        composeRule.onNode(hasClickAction()).assertContentDescriptionEquals("Write a post")
    }
}
