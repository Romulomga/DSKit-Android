package io.github.romulomga.dskit

/** As escalas de fonte em que os componentes mudam de layout. */
internal object DSFontScale {
    /**
     * Fonte grande, de acessibilidade: daqui para cima o diálogo empilha os botões, o estado vazio usa o layout grande e
     * a dica de um campo (placeholder e rótulo em repouso) quebra linha, porque cortar ali esconderia quase tudo.
     */
    const val Large = 1.5f
}
