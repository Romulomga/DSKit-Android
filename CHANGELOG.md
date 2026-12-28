# Changelog

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e as versões, o
[SemVer](https://semver.org/lang/pt-BR/). Enquanto a versão for 0.x, qualquer versão menor pode quebrar API; a
quebra vem descrita aqui com o código de migração.

## [Não lançado]

## [0.1.25] - 2026-12-28

Quatro defeitos que apareciam no leitor de tela ou com a letra grande. Os três primeiros chegam sozinhos a quem atualizar.

### Corrigido

- `DSExtendedFab`: o TalkBack dizia só "botão". O Material deixa o texto de fora da leitura e conta com a descrição do ícone, que
  só existia com o botão recolhido. O nome agora fica no próprio botão. Quem já o dava pelo `modifier`
  (`Modifier.semantics { contentDescription = … }`) continua com um só, e pode tirar.
- `DSNavigationScaffold`, `DSNavigationBar` e `DSNavigationRail`: o número do selo de uma aba não era lido. Agora vem depois do rótulo
  ("Mensagens, 3"), ou com as palavras do app, no `badgeDescription` novo do `DSNavigationItem` ("Mensagens, 3 não lidas").
- `DSScreenColumn`: um campo procurado pela tela (o primeiro erro, depois de um Salvar recusado) parava atrás da barra de cima, ou
  da de baixo, porque a coluna rola por baixo delas. Agora para entre as duas. O layout não muda.
- `DSNavigationScaffold` e `DSNavigationBar`: com a letra do aparelho a 200 %, os rótulos saíam cortados. A letra da barra de baixo para de
  crescer em 130 % e encolhe, igual em todos, até o rótulo mais longo caber inteiro; o conteúdo segue a do aparelho. Com a letra
  normal nada muda, e um app que já a segura por fora, pelo `LocalDensity`, fica com o limite dele e pode tirar o contorno.
  As capturas da barra a 200 % mudam: grave-as de novo ao subir.

Só do Android: no iOS a barra de abas é a do sistema, que lê o selo e não cresce com a letra, e o conteúdo desconta as barras.

## [0.1.24] - 2026-12-11

### Adicionado

- `onClear` no `DSTextField`: chamado depois de o botão de limpar esvaziar o texto, e só nele (apagar digitando não
  chama). Antes, o "x" só fazia `onValueChange("")`, e a tela não distinguia o toque de quem apagou à mão. Nulo por
  padrão: nenhum app muda. Igual ao `onClear` do DSKit iOS 1.0.54. Para o `clean_search` do Homer (dono, 11/12).

## [0.1.23] - 2026-12-11

### Mudado

- A dica do campo vazio, o `placeholder` e o rótulo em repouso (dentro do campo, sem foco) do `DSTextField`, do
  `DSNumberField`/`DSDecimalField` e do `DSAutocompleteField`, fica numa linha com "…" até a fonte a 150 %, e o campo
  mantém a altura dos outros inputs; a partir de 150 % ela quebra linha, como antes. Uma dica longa ao lado do ícone
  crescia o campo em duas a quatro linhas na fonte normal. O TalkBack lê o texto inteiro. Igual ao DSKit iOS 1.0.53.
  Para o Homer (dono, 11/12). Antes, o rótulo em repouso quebrava em qualquer fonte.
- O `DSAlertDialog` (botões empilhados) e o `DSEmptyState` (layout grande) usam a mesma escala de fonte grande, 150 %,
  agora numa constante só (`DSFontScale.Large`, interna). Nenhum dos dois muda.

## [0.1.22] - 2026-12-04

### Adicionado

- `LocalDSTextFieldLabelStyle` e `DSTextFieldLabelStyle` (`Floating`, `Above`): onde fica o rótulo do `DSTextField` e
  do `DSDropdownField`, para o app inteiro, no molde do `LocalDSTopAppBarStyle`. `Above` é o título fora, em cima do
  campo, como o `DSTextField(title:)` do iOS; o campo leva o rótulo como descrição do TalkBack. O `modifier` de quem
  chama fica no nó do conjunto: o `weight` de uma linha, a altura mínima (o que sobra vai para o campo), o
  `focusRequester` e o `onFocusChanged` continuam valendo. O campo que passa `labelStyle` vence (uma busca fica
  `Floating`). Sem nada ligado, `Floating`: nenhum app muda. Para o Homer (dono, 04/12). O DSKit iOS não muda: lá o
  título já fica fora.

## [0.1.21] - 2026-12-03

### Adicionado

- `LocalDSTopAppBarStyle`: o estilo das barras do app inteiro, ligado uma vez no tema
  (`CompositionLocalProvider(LocalDSTopAppBarStyle provides DSTopAppBarStyle.CenterAligned)`), no molde do
  `LocalDSTopAppBarBrandColors`. Todo `DSScreen` sem `topBarStyle` e todo `DSTopAppBar` sem `style` passam a usá-lo; o
  estilo passado pela tela continua vencendo. Sem nada ligado, `Small`: nenhum app muda. Para o Homer, que centraliza
  o título como o iOS (QA, 03/12). O DSKit iOS não muda: lá o título já é centralizado.

## [0.1.20] - 2026-12-03

### Mudado

- `DSTypography.create(fontFamily)` (e o `DSTheme(fontFamily = …)`): com a fonte da marca, os estilos saem sem o
  espaço entre letras do Material (`letterSpacing = 0.sp`). O espaço do Material (até 0,5 sp no `bodyLarge` e nos
  `label*`) é calibrado para a Roboto; numa fonte mais larga, como a Raleway do Homer, deixava cada palavra uns 6 %
  mais larga que no iOS, onde a fonte da marca não leva espaço extra, e cartões e botões cresciam além do necessário
  (QA do Homer, Galaxy A56, 03/12). Tamanhos, pesos e entrelinhas continuam os do Material, e sem `fontFamily` (a
  Roboto) nada muda. Um app com fonte própria vê o texto um pouco mais estreito: grave as capturas de novo ao subir.
  O DSKit iOS não muda: lá a fonte da marca já não tem espaço extra.

## [0.1.19] - 2026-11-29

### Corrigido

- Regra de lint `DSProgressIndicator`: passa a pegar todo `CircularProgressIndicator` indeterminado do Material fora
  do DSKit, com ou sem argumentos. Antes só pegava o sem argumentos, e um `CircularProgressIndicator(modifier = …)` ou
  `(color = …)` solto numa tela passava sem aviso (achado na paridade da decisão 55 do reference-app). Ficam livres o
  determinado (a sobrecarga com `progress`, nomeado ou posicional) e o indicador que o app entrega direto em
  `LocalDSLoadingIndicator provides { modifier, color -> … }`. Um lambda guardado num `val` antes do `provides`, ou
  uma função passada por nome, continua dando aviso: escreva o lambda no `provides` ou ponha o indicador no pacote
  `designsystem` do app. Um app com indicador solto com argumentos passa a ver o aviso no `lintDebug`. O DSKit iOS não
  muda: lá a regra é o `ds_progress_view` do SwiftLint de cada app, que já pega o `ProgressView` com e sem legenda.

## [0.1.18] - 2026-11-25

### Corrigido

- `DSTextField` e `DSDropdownField`: a 0.1.17 limitava o rótulo a uma linha também em repouso, dentro do campo vazio,
  e um rótulo longo num campo estreito passou a cortar com reticências mesmo na fonte normal ("CRECI do res…"). Agora
  o limite vale só com o rótulo flutuando (com texto, com escolha ou com foco); em repouso ele quebra como antes da
  0.1.17. Os campos passam a criar o próprio `interactionSource` para saber do foco.

## [0.1.17] - 2026-11-25

### Corrigido

- `DSTextField` e `DSDropdownField`: o rótulo fica numa linha, com reticências. Com a fonte do sistema aumentada, um
  rótulo longo quebrava em duas linhas e, flutuando sobre o contorno (campo preenchido ou com foco), passava por cima
  da borda. O TalkBack continua lendo o rótulo inteiro. Achado nas capturas do login do Homer a 200 % ("Digite seu
  e-mail ou n.º de celular."). O DSKit iOS não tem o problema: o título fica acima do campo e quebra sem sobrepor
  nada.

## [0.1.16] - 2026-11-25

### Adicionado

- Módulo opcional `screenshot-testing` (`com.github.Romulomga.DSKit-Android:screenshot-testing`), o ajudante de
  captura do DSKit publicado para os apps usarem em `testImplementation`, como o `core:screenshot-testing` do Now in
  Android: `DSScreenshotTest` (a base Robolectric), `captureDSScreen` (a tela no tema do app, em claro, escuro e fonte
  a 200 %, o ATF em cada modo, meia escala), `captureDSComponent` e `captureDSAnimatedComponent` (o componente nos
  cinco modos do DSKit), `assertDSAccessible`, `DSScreenshotMode` e `DSScreenshotDefaults`. Os testes do próprio
  DSKit passam a usá-lo, com as 234 capturas iguais. O app ainda aplica o plugin do Roborazzi e põe o
  `ui-test-manifest` em `debugImplementation`. Pedido pelo esqueleto Android do reference-app, que copiava o mínimo
  em `support/Screenshots.kt`.
- `DSIcons.CalendarToday`, `DSIcons.AccountBalance`, `DSIcons.Settings` e `DSIcons.ChevronLeft` (o par do
  `ChevronRight`, espelhado em árabe): os caminhos do Material Icons, como os outros. O DSKit iOS não tem catálogo
  de ícones (usa os SF Symbols `calendar`, `building.columns`, `gearshape` e `chevron.backward` direto), então os
  nomes são os do Material. Pedidos pelo esqueleto Android do reference-app, que os desenhava à mão.

### Corrigido

- `DSTopAppBar` (e a barra do `DSScreen`) nos estilos `Small` e `CenterAligned`: com a fonte do sistema aumentada, o
  título quebra em até duas linhas e a barra cresce junto, empurrando o conteúdo. Antes cortava com reticências, e
  "Feriados de 2026" a 200 % virava "Feriados de 2…". Na fonte normal (ou menor) nada muda: uma linha, reticências, a
  barra de 64 dp; as capturas que já existiam saem iguais. `Medium` e `Large` continuam numa linha. Pedido pelo
  esqueleto Android do reference-app.

### Mudado

- O build troca o `buildSrc` (`Versions.kt`, `Dependencies.kt`, `Configs.kt`) pelo catálogo `gradle/libs.versions.toml`,
  como o CoreKit-Android e os apps. AGP 9.4.1 e Kotlin 2.4.0 continuam os mesmos. Para quem usa a lib nada muda: as
  mesmas coordenadas, o mesmo `includeBuild`, e o grafo de dependências de release, os AARs, os POMs e os `.module`
  publicados saem byte a byte iguais aos da 0.1.15. O lint dos módulos deixa de acusar "há versão mais nova"
  (`GradleDependency`, `NewerVersionAvailable`, `AndroidGradlePluginVersion`), que passou a olhar o catálogo: subir
  versão é decisão de release.

## [0.1.15] - 2026-11-23

### Adicionado

- `LocalDSLoadingIndicator`: o indicador de carregamento do app inteiro, um `(@Composable (Modifier, Color) -> Unit)?`.
  O app liga uma vez no tema e o `DSButton` em andamento (e o `DSTonalButton`/`DSOutlinedButton`), o `DSLoadingOverlay`
  e o `DSLoadingState` desenham ele no lugar do círculo do Material, no mesmo tamanho (o do ícone do botão; o do
  círculo no overlay e no estado) e na mesma cor. A leitura do TalkBack não muda: o DSKit descarta o que o indicador
  disser e deixa só o "em andamento", e o botão continua "Carregando…" e desativado. O "puxar para atualizar" do
  `DSScreen` não usa o indicador. Sem nada ligado, nada muda. Pedido pelo Homer Android (os arcos vermelhos do
  `LoadingView`, como no iOS).

## [0.1.14] - 2026-11-23

### Adicionado

- `LocalDSTopAppBarBrandColors` + `DSTopAppBarBrandColors(container, content)`: as cores de marca da barra superior do
  app inteiro. O app liga uma vez no tema e toda `DSTopAppBar` (as do `DSScreen` inclusive) usa o fundo e a cor do
  título e dos ícones, parada e rolada, como a barra colorida do Android clássico. Sem nada ligado, nada muda.
- `DSScreen(titleContent = …)` e `DSTopAppBar(titleContent = …)`: um desenho no lugar do título escrito (um logo no
  meio, com `CenterAligned`); o `title` continua sendo o nome da tela lido pelo TalkBack, como título.
  Pedidos pelo Homer Android (a barra vermelha com o logo nas raízes das abas).

## [0.1.13] - 2026-11-22

### Adicionado

- `DSSnackbarStyle.Info`: o snackbar na cor de destaque da marca (`primary`/`onPrimary`), para uma informação que
  pede atenção sem ser erro nem sucesso. Gêmeo do `DSToast.Style.info` do DSKit iOS. Nenhuma tela muda sozinha. Pedido
  pelo porte do Homer Android (os avisos de Publicações e do meu post iguais aos do iOS).

## [0.1.12] - 2026-11-21

### Adicionado

- `DSErrorState(retryEnabled = …)`: o botão "Tentar de novo" fica desabilitado enquanto a nova tentativa roda (o app
  passa o `isRunning` do `SingleFlight`), e um segundo toque não sai. Padrão `true`, nenhuma tela muda. Pedido pelo
  porte do Homer Android (toque duplo nos "Tentar de novo"); o gêmeo iOS faz o mesmo com `.disabled` em quem chama.

## [0.1.11] - 2026-11-15

### Adicionado

- `DSEmptyState(illustration: Painter, ...)`: o estado vazio com a ilustração do próprio app, nas cores dela, no lugar
  do ícone no círculo: 120 dp de altura, 80 dp com a fonte em 1,5× ou mais, decorativa para o TalkBack. Gêmeo do
  `DSEmptyState(illustration:)` do DSKit iOS 1.0.50. O de ícone não muda.

## [0.1.10] - 2026-11-11

### Adicionado

- `DSScreen(containerColor)`: o fundo da tela, que a barra superior parada acompanha (rolada, ela sobe um degrau
  como antes). Para a tela de fundo agrupado, cinza com cards claros por cima. Sem ele, nada muda.

## [0.1.9] - 2026-11-10

### Corrigido

- `DSDatePickerDialog`: o título com a data escolhida encolhe a fonte até caber em uma linha. Em pt-BR, "10 de nov.
  de 2026" no tamanho cheio cortava o ano num celular comum.

## [0.1.8] - 2026-11-09

### Adicionado

- `DSBottomSheet(closeDescription)`: o texto que o TalkBack lê na alça, para o app com mais línguas que o DSKit
  passar o seu. Por padrão continua "Fechar".

### Corrigido

- `DSDatePickerDialog`: uma data fora da faixa (ou de um ano fora do calendário) abre sem dia escolhido, no mês de
  hoje. Antes o Material lançava exceção quando o ano da data inicial ficava fora dos anos do calendário.

## [0.1.7] - 2026-11-09

### Adicionado

- `DSDiscardGuard`, `rememberDSDiscardGuardState`, `rememberDSHasChanges` e `DSDiscardDialog`: a guarda de descarte de
  uma tela ou painel de edição. Com mudança, o voltar do sistema e o `requestExit` perguntam antes de sair. A pergunta
  aberta e o retrato de quando a tela abriu sobrevivem à recriação da Activity e à morte do processo. As strings
  ("Descartar as alterações?", "Descartar", "Continuar editando") vêm nas 10 línguas e podem ser trocadas.
- `DSConfirmDeleteDialog`: a confirmação de exclusão sobre o `DSAlertDialog`, que aparece enquanto houver um item em
  espera (`pending`), entrega o item em `onDelete` e fecha. Vibra o aviso uma vez só.
- `DSTextInputDialog`: diálogo do Material com um campo de texto já focado. Tocar fora não fecha, e a ação do teclado
  confirma.
- `DSDatePickerDialog`: o calendário do Material falando `LocalDate`, com faixa válida (`range`) e os botões "OK" e
  "Cancelar" nas 10 línguas. A API experimental do Material fica dentro, e os anos mostrados ficam entre 1900 e 2100
  (uma faixa como `LocalDate.MIN..hoje` fechava o app). O lint `DSComponent` passa a apontar o `DatePickerDialog` do
  Material.
- `DSStepper`: o ajuste de um número em passos, com os botões − e + (para `Double` e para `Int`). Segurar repete o
  passo, acelerando; no limite, o botão daquele lado desliga; a soma não acumula ruído de ponto flutuante.
- `DSDecimalField`: o `DSNumberField` para números com casas decimais (`Double?`). Vírgula e ponto valem como
  separador em qualquer idioma, e os dígitos além de `maxFractionDigits` não entram.
- `DSBottomSheet(onDismissBlocked)`: com ele, arrastar para baixo e tocar no véu não fecham o painel e chamam o
  lambda, para o painel com algo digitado perguntar antes (`DSDiscardGuard`).
- `DSBottomSheet(state)` com `DSBottomSheetState` e `rememberDSBottomSheetState`: o painel para quem o tira da
  composição por conta própria (uma navegação); `state.hide()` o faz descer antes.
- `DSMotion.exit()`: 250 ms acelerando, para o que sai da tela.
- Módulo opcional `navigation3` (`com.github.Romulomga.DSKit-Android:navigation3`): `DSBottomSheetSceneStrategy`, que
  mostra num `DSBottomSheet` a entrada do Navigation 3 marcada com `DSBottomSheetSceneStrategy.bottomSheet()`, e
  `DSNavSheets.hideThen`, que faz o painel descer antes de a entrada sair da pilha. Quem não usa o Navigation 3 não
  recebe a dependência.

### Mudado

- `DSBottomSheet`: fechado por código, desce em 250 ms com o véu apagando junto (a saída do Material chamada por
  código parecia um corte). A alça é lida "Fechar" pelo TalkBack, em vez do "Fechar planilha" do Material em
  português, e tocar nela com o leitor fecha. O voltar do sistema chama `onDismissRequest` direto, sem a animação
  de voltar preditivo do Material.

## [0.1.6] - 2026-11-03

### Adicionado

- `DSScreen(navigationIcon)` e `DSTopAppBar(navigationIcon)`: o lugar da seta de voltar numa tela sem `onBack`, para
  a marca do app na tela de topo de uma aba (ou um botão de menu). Com `onBack`, a seta vence.

## [0.1.5] - 2026-11-01

### Adicionado

- `DSAlertDialog(emphasizeConfirm)`: a confirmação vira um botão cheio quando ela é a escolha segura ("Continuar no
  alerta"), com os botões empilhados em largura cheia.
- `DSAlertDialog(onDismiss)`: o botão de cancelar pode fazer outra coisa que não o toque fora do diálogo. Sem ele,
  continua igual a `onDismissRequest`.

### Mudado

- Os ícones dos botões crescem com a fonte do sistema, até o dobro, em vez de ficarem fixos em 18dp.
- `DSAlertDialog`: a mensagem rola se não couber, e com fonte a partir de 150% os botões empilham em largura cheia,
  a confirmação em cima.

## [0.1.4] - 2026-10-31

### Adicionado

- `DSTextField(leadingContent, trailingContent)`: seletor no início ou no fim do campo, para valores em partes
  (DDI + número, UF + registro + tipo) lidos como uma coisa só.

## [0.1.3] - 2026-10-31

### Adicionado

- `DSTextField(visualTransformation)`: máscara enquanto se digita (telefone, documento) sem mudar o `value` nem
  perder a posição do cursor.

## [0.1.2] - 2026-10-31

### Removido

- Publicação pelo JitPack: o DSKit entra no app como submódulo git (ver o README).

### Adicionado

- Licença MIT.
- Módulo opcional `seed`: `DSBrand.fromSeed(cor, style)` gera a marca inteira a partir de uma cor (claro, escuro,
  contraste médio e alto, cores de status puxadas para o tom da marca), com o algoritmo de cor do Material.
- Cores de status de alto contraste (`DSStatusColors.LightHighContrast`/`DarkHighContrast`, acima de 7:1), usadas
  pelo `DSTheme` no contraste alto; o `DSBrand` aceita as suas.
- `DSBottomSheet(scrollable = false)` para conteúdo que já rola sozinho, como uma `LazyColumn`.
- `DSSlider`/`DSRangeSlider(onValueChangeFinished)`, para aplicar um filtro só ao soltar a alça.
- `DSNumberField(imeAction, keyboardActions)`, para avançar o foco num formulário.

### Mudado

- `DSLoadingOverlay` abre numa janela própria: bloqueia o toque, o TalkBack, o teclado e o voltar, e pode ser
  chamado em qualquer lugar da tela (antes só parava o dedo, e o TalkBack alcançava o que estava por baixo). A
  assinatura não muda; a saída deixa de ter o fade.
- `DSBrand.lightHighContrastStatus`/`darkHighContrastStatus` agora são opcionais (`null`): sem eles, a marca que
  personalizou `lightStatus`/`darkStatus` continua com as suas cores no contraste alto, e a que ficou com as do
  DSKit recebe as de alto contraste. Quem passava os dois não muda nada; quem os lia de um `DSBrand` trata o `null`.
- `DSSnackbarVisuals`/`showDSSnackbar`: com ação, `withDismissAction` passa a ser `true` por padrão. O snackbar com
  ação não some sozinho, e sem o "x" travava a fila do host.
- Ações destrutivas (`DSButton`, `DSTonalButton`, `DSOutlinedButton`, `DSTextButton`, `DSSheetAction`) vibram com
  `warning()`, como pede o CONVENTIONS.

### Corrigido

- Uma `LazyColumn` dentro do `DSBottomSheet` travava o app (lista sem altura máxima dentro de conteúdo que rola).
- `DSExtendedFab` recolhido ficava sem nome para o TalkBack (o texto some; agora o ícone leva o nome).
- `DSInputChip` era lido como caixa de seleção "não marcado" e repetia o rótulo; agora é um botão "Remover <rótulo>".
- `Modifier.dsSkeleton` não bloqueava o toque do elemento: o `clickable` de dentro recebia o evento primeiro.
- Linhas de lista desabilitadas com controle (`DSSwitchListItem`, `DSCheckboxListItem`, `DSRadioListItem`) ficavam
  esmaecidas duas vezes (~14 % de opacidade no controle).
- Botão carregando era anunciado como acionável; agora o TalkBack ouve "desativado".
- Sliders: o TalkBack lê o `valueText` ("3 quartos") em vez da porcentagem, o rótulo não é lido duas vezes, o
  cabeçalho esmaece quando desabilitado, e o `minimumDistance` encosta a alça no limite em vez de descartar o arraste.
- `DSNumberField`: um valor que o app devolve atrasado (ViewModel assíncrono) não desfaz mais o que foi digitado.
- `DSBanner` e `DSErrorState` são anunciados ao aparecer; os títulos deles e do `DSEmptyState` são cabeçalhos.
- `DSDropdownField` anuncia qual opção está escolhida.
- Lint: `DSComponent` pega um componente do Material importado com alias. Os testes da regra rodam em todos os modos
  do lint; os das regras de token ainda pulam o de alias e o de espaços, porque elas comparam texto (limitação
  conhecida, a resolver).
- Lint ligado com `warningsAsErrors` também no módulo `tokens`, como nos outros.
- Exemplo do `fromSeed` no KDoc e no README calcula a marca uma vez (`remember`), não a cada recomposição.

## [0.1.1] - 2026-10-11

### Adicionado

- Instalação como submódulo git (`includeBuild`), sem servidor de pacotes: os módulos têm as coordenadas Maven
  para o Gradle trocar pelos projetos, e o `lint` pode entrar por `lintChecks`.
- Incluído num app sem `local.properties` próprio, o DSKit usa o `sdk.dir` do app.

### Corrigido

- As regras de lint não achavam chamadas a funções com parâmetro `Dp` ou `Color` em código de verdade (o Kotlin
  muda o nome delas no binário): `padding(16.dp)`, `spacedBy`, `Text(fontSize = …)`, `HorizontalDivider`, `Badge`
  e outros passavam sem aviso.

## [0.1.0] - 2026-10-11

Primeira versão publicada.

### Mudou

- Reescrita sobre o Material 3 nativo ([ADR 0001](docs/adr/0001-material-3-nativo.md)). Os componentes de
  paridade com o DSKit iOS saíram; no lugar, os do Material com os padrões do app. Migração:

  | Antes | Agora |
  |---|---|
  | `DSPrimaryButton`, `DSSecondaryButton`, `DSDestructiveButton`, `DSPillButton` | `DSButton`, `DSTonalButton`, `DSOutlinedButton` (com `destructive = true`) |
  | `DSToast` | `SnackbarHostState.showDSSnackbar` + `DSSnackbarHost` |
  | `DSProgressBar` | `DSLinearProgress` |
  | `DSPickerField` | `DSDropdownField` |
  | `DSSegmentedPicker` | `DSSegmentedButton` |
  | `DSPagedTabs` | `DSTabbedPager` |
  | `DSToggleRow` | `DSSwitchListItem` |
  | `DSChip`, `DSOptionChip` | `DSFilterChip`, `DSInputChip`, `DSAssistChip` |
  | `DSSection`, `DSSettingsSection` | `DSListSectionHeader` + `DSListItem` |
  | `DSFeatureCard`, `DSResultCard` | `DSCard` com o conteúdo do app |
  | `DSColorTokens`, `DSRadius`, `DSShadow` | `DSTheme.colors`, `DSTheme.shapes`, elevação do Material |

### Adicionado

- `DSBrand` com esquemas de contraste médio e alto; `DSTheme(contrast = …)` segue o "Contraste de cor" do Android 14+.
- `DSAutocompleteField`, `DSTextLink`, `DSBanner`, `DSBadge`, `DSBadgedBox`, `DSTooltip`, `DSDivider`, `DSVerticalDivider`.
- `DSIconButton` mostra a dica do Material com o `contentDescription` ao segurar.
- Lint: `DSSpacingLiteral` e `DSAnimationLiteral` dizem o token e trocam sozinhos quando o valor está na escala.
- `DSTextField(contentType = …)` para o autofill do sistema.
- `DSTextLink(allowedSchemes, onOpenFailure)`: só abre `https`, `mailto` e `tel` por padrão e não derruba o app
  quando nenhum app abre o endereço.
- Publicação pelo JitPack, com o código-fonte junto.

### Corrigido

- `DSTextField(password = true)` com `keyboardOptions` próprio perdia o teclado de senha (o teclado sugeria e
  aprendia a senha). Agora o teclado de senha, sem correção, vale sempre, e o autofill sabe que é senha.
- `Modifier.dsSkeleton` recompunha quem o usava a cada quadro; agora o pulso só redesenha.
- "Remover animações" passa a valer na hora, sem reabrir a tela.
- Screenshots da direita para a esquerda e em alto contraste.
