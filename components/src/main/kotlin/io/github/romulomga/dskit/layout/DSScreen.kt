package io.github.romulomga.dskit

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Uma tela do app, o `Scaffold` do Material 3 com o que toda tela repete: a barra superior (que encolhe ou
 * muda de cor ao rolar), o FAB, a barra inferior, o snackbar e o "puxar para atualizar".
 *
 * O conteúdo recebe o `PaddingValues` das barras, como no `Scaffold`, e decide como rolar: uma
 * [DSScreenColumn] para formulários e telas curtas, uma `LazyColumn` com [DSScreenDefaults.contentPadding]
 * para listas.
 *
 * ```
 * DSScreen(title = "Publicações", topBarStyle = DSTopAppBarStyle.Large, floatingActionButton = { DSFab(…) }) { padding ->
 *     LazyColumn(contentPadding = DSScreenDefaults.contentPadding(padding)) { items(posts) { PostCard(it) } }
 * }
 * ```
 *
 * @param title título da barra superior; sem título, sem [onBack] e sem [navigationIcon], a tela não tem barra.
 * @param topBarStyle o tamanho da barra; `Medium` e `Large` encolhem ao rolar. Sem ele, o [LocalDSTopAppBarStyle] do app.
 * @param onBack mostra a seta de voltar.
 * @param navigationIcon o que fica no lugar da seta numa tela sem [onBack]: a marca do app na tela de topo de uma aba.
 * @param actions botões à direita da barra.
 * @param snackbarHostState onde os snackbars da tela aparecem (acima do FAB e da barra inferior).
 * @param onRefresh liga o "puxar para atualizar"; [isRefreshing] mostra o indicador.
 * @param containerColor o fundo da tela, que a barra superior parada acompanha: um fundo agrupado (lista de cards
 * sobre cinza), por exemplo. Sem ele, o `background` do tema e a barra do Material.
 * @param titleContent o que fica no lugar do título escrito (um logo no meio, com `CenterAligned`); o [title] continua
 *   sendo o nome da tela lido pelo TalkBack.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun DSScreen(
    modifier: Modifier = Modifier,
    title: String? = null,
    topBarStyle: DSTopAppBarStyle = LocalDSTopAppBarStyle.current,
    onBack: (() -> Unit)? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState? = null,
    isRefreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    containerColor: Color? = null,
    titleContent: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val showsTopBar = title != null || titleContent != null || onBack != null || navigationIcon != null
    val scrollBehavior = when (topBarStyle) {
        DSTopAppBarStyle.Medium, DSTopAppBarStyle.Large -> TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        DSTopAppBarStyle.Small, DSTopAppBarStyle.CenterAligned -> TopAppBarDefaults.pinnedScrollBehavior()
    }

    Scaffold(
        modifier = modifier.then(if (showsTopBar) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier),
        topBar = {
            if (showsTopBar) {
                TopAppBarContent(
                    title = title.orEmpty(),
                    modifier = Modifier,
                    style = topBarStyle,
                    onBack = onBack,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                    containerColor = containerColor,
                    titleContent = titleContent
                )
            }
        },
        bottomBar = bottomBar,
        snackbarHost = { if (snackbarHostState != null) DSSnackbarHost(snackbarHostState) },
        floatingActionButton = floatingActionButton,
        containerColor = containerColor ?: MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (onRefresh == null) {
            content(innerPadding)
        } else {
            // O indicador desce por baixo da barra superior: a caixa começa onde a barra termina.
            val layoutDirection = LocalLayoutDirection.current

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize().padding(top = innerPadding.calculateTopPadding())
            ) {
                content(
                    PaddingValues(
                        start = innerPadding.calculateStartPadding(layoutDirection),
                        end = innerPadding.calculateEndPadding(layoutDirection),
                        bottom = innerPadding.calculateBottomPadding()
                    )
                )
            }
        }
    }
}

/** Medidas de conteúdo de tela. */
public object DSScreenDefaults {
    /** Margem lateral do conteúdo, a do Material em janela compacta. */
    public val margin: Dp = DSSpacing.lg

    /**
     * O `PaddingValues` das barras ([innerPadding]) somado às margens de tela, para o `contentPadding` de uma
     * `LazyColumn`: o primeiro e o último item não encostam nas barras e a lista rola por baixo delas.
     *
     * @param horizontalMargin margem lateral; passe `0.dp` numa lista de [DSListItem], que já tem a sua.
     */
    @Composable
    public fun contentPadding(innerPadding: PaddingValues, horizontalMargin: Dp = margin): PaddingValues {
        val layoutDirection = LocalLayoutDirection.current

        return PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection) + horizontalMargin,
            end = innerPadding.calculateEndPadding(layoutDirection) + horizontalMargin,
            top = innerPadding.calculateTopPadding() + DSSpacing.sm,
            bottom = innerPadding.calculateBottomPadding() + DSSpacing.xl
        )
    }
}

/**
 * O conteúdo de um [DSScreen] que rola como um todo (formulário, detalhe): coluna com as margens de tela,
 * espaço entre os blocos, coluna de leitura em tela larga e folga para o teclado, para o campo focado nunca
 * ficar escondido. O campo que a tela procura (o primeiro erro, depois de um Salvar recusado) para entre as barras, e não atrás
 * de uma: a coluna rola por baixo delas.
 *
 * ```
 * DSScreen(title = "Editar perfil", onBack = ::pop) { padding ->
 *     DSScreenColumn(padding) { DSTextField(…); DSButton(…) }
 * }
 * ```
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
public fun DSScreenColumn(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(DSSpacing.lg),
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    val outer = LocalBringIntoViewSpec.current
    val betweenBars = remember(innerPadding, density, outer) { BetweenBars(innerPadding, density, outer) }

    CompositionLocalProvider(LocalBringIntoViewSpec provides betweenBars) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(DSScreenDefaults.contentPadding(innerPadding))
                .dsReadableColumn(),
            verticalArrangement = verticalArrangement
        ) {
            // As barras cobrem esta coluna, e não o que rola dentro dela (uma linha de chips, um texto longo).
            CompositionLocalProvider(LocalBringIntoViewSpec provides outer) { content() }
        }
    }
}

/**
 * Quanto rolar para trazer algo à vista, contando só o espaço entre as [bars], com a folga que o primeiro bloco tem da de cima: o
 * rótulo de um campo focado flutua acima da borda dele. O que cobre a parte de baixo é a barra ou, no lugar dela, o teclado: o
 * `imePadding` desconta dele a altura da barra. Lidas na hora, porque a barra de cima encolhe ao rolar.
 */
@OptIn(ExperimentalFoundationApi::class)
private class BetweenBars(private val bars: PaddingValues, private val density: Density, private val outer: BringIntoViewSpec) :
    BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float = with(density) {
        val top = (bars.calculateTopPadding() + DSSpacing.sm).toPx()
        val bottom = (bars.calculateBottomPadding() + DSSpacing.sm).toPx()

        outer.calculateScrollDistance(offset - top, size, (containerSize - top - bottom).coerceAtLeast(0f))
    }
}

@DSPreviews
@Composable
private fun DSScreenPreview() {
    DSPreviewContainer("Screen", modifier = Modifier.height(480.dp)) {
        DSScreen(title = "Edit profile", onBack = {}, floatingActionButton = { DSFab(DSIcons.Check, "Save", onClick = {}) }) { padding ->
            DSScreenColumn(padding) {
                DSCard { Text("Content goes here") }
            }
        }
    }
}

@DSPreviews
@Composable
private fun DSScreenLazyPreview() {
    DSPreviewContainer("Lazy screen", modifier = Modifier.height(480.dp)) {
        DSScreen(title = "Messages", topBarStyle = DSTopAppBarStyle.Large) { padding ->
            LazyColumn(contentPadding = DSScreenDefaults.contentPadding(padding, horizontalMargin = 0.dp)) {
                items(20) { index -> DSListItem("Conversation ${index + 1}", supporting = "Last message") }
            }
        }
    }
}
