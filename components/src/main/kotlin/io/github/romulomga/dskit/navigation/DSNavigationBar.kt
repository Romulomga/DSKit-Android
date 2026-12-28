package io.github.romulomga.dskit

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit

/**
 * Um destino da navegação principal do app (uma aba).
 *
 * @param key o valor que identifica a aba (um enum, uma rota).
 * @param label rótulo curto, sempre visível; é o que o TalkBack lê.
 * @param icon ícone da aba; [selectedIcon] troca pela versão preenchida quando a aba está ativa.
 * @param badgeCount número no selo (conversas não lidas); `0` mostra só o ponto, `null` não mostra nada.
 * @param badgeDescription o que o TalkBack lê do selo, depois do rótulo ("3 conversas não lidas"). Sem ele, lê o número que o
 * selo mostra, e o ponto fica sem leitura.
 */
@Immutable
public data class DSNavigationItem<T>(
    val key: T,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector? = null,
    val badgeCount: Int? = null,
    val badgeDescription: String? = null
)

/**
 * A navegação principal do app, o `NavigationSuiteScaffold` do Material 3: barra embaixo no celular, barra
 * lateral em tablet e dobrável aberto, escolhida pelo tamanho da janela. O conteúdo é a tela da aba (um
 * [DSScreen]), que já recebe os insets descontados da barra.
 *
 * Na barra de baixo os itens dividem a largura da tela, e a letra dela não segue a do aparelho até o fim: para em 130 %, como nas
 * barras do sistema, e encolhe até o rótulo mais longo caber inteiro. O conteúdo segue a letra do aparelho.
 *
 * ```
 * DSNavigationScaffold(items = tabs, selection = tab, onSelectionChange = { tab = it }) {
 *     when (tab) { Tab.Home -> HomeScreen(); Tab.Chat -> ChatScreen() }
 * }
 * ```
 *
 * @param showsNavigation `false` esconde a navegação (uma tela de tela cheia dentro da aba).
 */
@Composable
public fun <T> DSNavigationScaffold(
    items: List<DSNavigationItem<T>>,
    selection: T,
    onSelectionChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    showsNavigation: Boolean = true,
    content: @Composable () -> Unit
) {
    val haptics = rememberDSHaptics()
    val adaptiveType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
    // O trilho cresce com o rótulo; só a barra divide a largura.
    val barLabels = if (adaptiveType == NavigationSuiteType.NavigationBar) items.map { it.label } else null

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            items.forEach { item ->
                val selected = item.key == selection

                item(
                    selected = selected,
                    onClick = {
                        if (!selected) haptics.light()
                        onSelectionChange(item.key)
                    },
                    icon = { if (barLabels == null) ItemIcon(item, selected) else BarFont { ItemIcon(item, selected) } },
                    label = { if (barLabels == null) ItemLabel(item) else BarFont { ItemLabel(item, barLabels) } }
                )
            }
        },
        modifier = modifier,
        layoutType = if (showsNavigation) adaptiveType else NavigationSuiteType.None,
        content = content
    )
}

/**
 * Barra de navegação inferior do Material 3, solta: de três a cinco destinos principais. Normalmente quem a
 * desenha é o [DSNavigationScaffold]; use direto só num layout próprio. A letra é a de lá: para em 130 % e encolhe até caber.
 */
@Composable
public fun <T> DSNavigationBar(
    items: List<DSNavigationItem<T>>,
    selection: T,
    onSelectionChange: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberDSHaptics()
    val labels = items.map { it.label }

    NavigationBar(modifier = modifier) {
        items.forEach { item ->
            val selected = item.key == selection

            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) haptics.light()
                    onSelectionChange(item.key)
                },
                icon = { BarFont { ItemIcon(item, selected) } },
                label = { BarFont { ItemLabel(item, labels) } }
            )
        }
    }
}

/** Barra lateral de navegação do Material 3, solta: os mesmos destinos da [DSNavigationBar], para tela larga. */
@Composable
public fun <T> DSNavigationRail(
    items: List<DSNavigationItem<T>>,
    selection: T,
    onSelectionChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null
) {
    val haptics = rememberDSHaptics()

    NavigationRail(modifier = modifier, header = header?.let { { it() } }) {
        items.forEach { item ->
            val selected = item.key == selection

            NavigationRailItem(
                selected = selected,
                onClick = {
                    if (!selected) haptics.light()
                    onSelectionChange(item.key)
                },
                icon = { ItemIcon(item, selected) },
                label = { ItemLabel(item) }
            )
        }
    }
}

@Composable
private fun <T> ItemIcon(item: DSNavigationItem<T>, selected: Boolean) {
    val icon = if (selected) item.selectedIcon ?: item.icon else item.icon

    DSBadgedBox(count = item.badgeCount) {
        Icon(icon, contentDescription = null)
    }
}

/**
 * O rótulo, com o selo da aba no que o TalkBack lê: o Material não lê o ícone de uma aba com rótulo, e o número ficava mudo.
 *
 * @param fitAll os rótulos que dividem a largura com este: todos saem do tamanho em que o mais longo cabe.
 */
@Composable
private fun <T> ItemLabel(item: DSNavigationItem<T>, fitAll: List<String>? = null) {
    val badge = item.spokenBadge()

    Text(
        item.label,
        modifier = if (badge == null) Modifier else Modifier.semantics { contentDescription = "${item.label}, $badge" },
        autoSize = fitAll?.let { OneSizeForAll(it, wanted = LocalTextStyle.current.fontSize) },
        overflow = TextOverflow.Ellipsis,
        maxLines = 1
    )
}

private fun DSNavigationItem<*>.spokenBadge(): String? = when {
    badgeCount == null -> null
    badgeDescription != null -> badgeDescription
    badgeCount > 0 -> badgeText(badgeCount)
    else -> null
}

/** A letra da barra de baixo: a que valer ali, do aparelho ou a que o app já segurou, até [MaxBarFontScale]. */
@Composable
private fun BarFont(content: @Composable () -> Unit) {
    val density = LocalDensity.current

    if (density.fontScale <= MaxBarFontScale) return content()

    CompositionLocalProvider(LocalDensity provides Density(density.density, MaxBarFontScale), content = content)
}

/**
 * O maior tamanho em que todos os rótulos da barra cabem inteiros, sem passar do [wanted]. Cada um mede todos, e a barra não fica
 * com letras de tamanhos diferentes. Abaixo de [MinBarFontScale] não se lê: dali em diante o rótulo que não cabe leva "…".
 */
private data class OneSizeForAll(private val labels: List<String>, private val wanted: TextUnit) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(constraints: Constraints, text: AnnotatedString): TextUnit {
        val smallest = minOf(MinBarFontScale, fontScale)
        var scale = fontScale

        while (scale > smallest && !allFit(wanted * (scale / fontScale), constraints)) scale -= BarFontStep

        return wanted * (maxOf(scale, smallest) / fontScale)
    }

    private fun TextAutoSizeLayoutScope.allFit(size: TextUnit, constraints: Constraints): Boolean =
        labels.all { performLayout(constraints, AnnotatedString(it), size).multiParagraph.maxIntrinsicWidth <= constraints.maxWidth }
}

private const val MaxBarFontScale = 1.3f
private const val MinBarFontScale = 0.8f
private const val BarFontStep = 0.05f

private enum class PreviewTab { Home, Messages, Profile }

@DSPreviews
@Composable
private fun DSNavigationBarPreview() {
    var tab by remember { mutableStateOf(PreviewTab.Home) }

    DSPreviewContainer("Navigation bar") {
        DSNavigationBar(
            items = listOf(
                DSNavigationItem(PreviewTab.Home, "Home", DSIcons.Home),
                DSNavigationItem(PreviewTab.Messages, "Messages", DSIcons.Inbox, badgeCount = 3),
                DSNavigationItem(PreviewTab.Profile, "Profile", DSIcons.Person)
            ),
            selection = tab,
            onSelectionChange = { tab = it }
        )
    }
}
