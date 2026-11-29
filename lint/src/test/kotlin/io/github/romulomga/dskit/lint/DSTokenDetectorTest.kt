package io.github.romulomga.dskit.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest
import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestMode
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Issue

class DSTokenDetectorTest : LintDetectorTest() {
    override fun getDetector(): Detector = DSTokenDetector()

    override fun getIssues(): List<Issue> = DSTokenDetector.ISSUES

    private val stubs: Array<TestFile> = arrayOf(
        kotlin(
            """
            package androidx.compose.ui.unit
            @JvmInline
            value class Dp(val value: Float)
            val Int.dp: Dp get() = Dp(toFloat())
            """
        ).indented(),
        kotlin(
            """
            package androidx.compose.ui.graphics
            @JvmInline
            value class Color(val value: ULong) {
                companion object { val White = Color(0UL); val Black = Color(0UL) }
            }
            fun Color(color: Long): Color = Color(color.toULong())
            """
        ).indented(),
        kotlin(
            """
            package androidx.compose.ui
            import androidx.compose.ui.unit.Dp
            interface Modifier { companion object : Modifier }
            fun Modifier.padding(all: Dp): Modifier = this
            """
        ).indented(),
        kotlin(
            """
            package androidx.compose.material3
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            fun CircularProgressIndicator(modifier: Modifier = Modifier, color: Color = Color(0UL)) {}
            fun CircularProgressIndicator(progress: () -> Float, modifier: Modifier = Modifier) {}
            """
        ).indented(),
        kotlin(
            """
            package androidx.compose.runtime
            class ProvidedValue<T>
            class ProvidableCompositionLocal<T> { infix fun provides(value: T): ProvidedValue<T> = ProvidedValue() }
            fun CompositionLocalProvider(vararg values: ProvidedValue<*>, content: () -> Unit) {}
            """
        ).indented(),
        kotlin(
            """
            package io.github.romulomga.dskit
            import androidx.compose.runtime.ProvidableCompositionLocal
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            val LocalDSLoadingIndicator = ProvidableCompositionLocal<((Modifier, Color) -> Unit)?>()
            """
        ).indented()
    )

    private fun progressScreen(body: String): TestFile = kotlin(
        """
        package com.example.feature
        import androidx.compose.material3.CircularProgressIndicator
        import androidx.compose.runtime.CompositionLocalProvider
        import androidx.compose.ui.Modifier
        import androidx.compose.ui.graphics.Color
        import io.github.romulomga.dskit.LocalDSLoadingIndicator

        fun screen(accent: Color) {
        $body
        }
        """
    ).indented()

    private fun lintProgress(body: String) =
        lint().files(*stubs, progressScreen(body)).allowMissingSdk().skipTestModes(*TextMatchingModes).run()

    fun testIndeterminateIndicatorWithModifierIsReported() {
        lintProgress("    CircularProgressIndicator(modifier = Modifier)")
            .expectContains("Indicador solto: use DSLoadingState, DSLoadingOverlay ou Modifier.dsSkeleton.")
            .expectWarningCount(1)
    }

    fun testIndeterminateIndicatorWithColorIsReported() {
        lintProgress("    CircularProgressIndicator(color = accent)").expectWarningCount(1)
    }

    fun testIndeterminateIndicatorWithoutArgumentsIsReported() {
        lintProgress("    CircularProgressIndicator()").expectWarningCount(1)
    }

    fun testDeterminateIndicatorIsAllowed() {
        lintProgress("    CircularProgressIndicator(progress = { 0.5f })").expectClean()
    }

    fun testIndicatorProvidedToDSLoadingIndicatorIsAllowed() {
        lintProgress(
            """
            |    CompositionLocalProvider(
            |        LocalDSLoadingIndicator provides { modifier, _ -> CircularProgressIndicator(modifier = modifier, color = accent) }
            |    ) {}
            """.trimMargin()
        ).expectClean()
    }

    /** Guardado num `val`, o lambda sai do `provides` e a regra não sabe para onde ele vai: continua erro. */
    fun testIndicatorStoredBeforeProvidesIsReported() {
        lintProgress(
            """
            |    val indicator: (Modifier, Color) -> Unit = { modifier, _ -> CircularProgressIndicator(modifier = modifier) }
            |    CompositionLocalProvider(LocalDSLoadingIndicator provides indicator) {}
            """.trimMargin()
        ).expectWarningCount(1)
    }

    fun testLiteralsOutsideTheDesignSystemAreReported() {
        lint().files(
            *stubs,
            kotlin(
                """
                package com.example.feature
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.padding
                import androidx.compose.ui.unit.dp
                import androidx.compose.ui.graphics.Color
                import androidx.compose.material3.CircularProgressIndicator

                fun screen() {
                    val m = Modifier.padding(16.dp)
                    val c = Color(0xFFD0212E)
                    val w = Color.White
                    CircularProgressIndicator()
                }
                """
            ).indented()
        ).allowMissingSdk().skipTestModes(*TextMatchingModes).run().expectWarningCount(4)
    }

    fun testSpacingOnTheScaleOffersTheToken() {
        lint().files(
            *stubs,
            kotlin(
                """
                package com.example.feature
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.padding
                import androidx.compose.ui.unit.dp

                fun screen() {
                    val a = Modifier.padding(16.dp)
                    val b = Modifier.padding(all = 14.dp)
                }
                """
            ).indented()
        ).allowMissingSdk().skipTestModes(*TextMatchingModes).run()
            .expectContains("16.dp é DSSpacing.lg")
            .expectContains("14.dp não está na escala (o mais perto é DSSpacing.md)")
            .expectFixDiffs(
                """
                Fix for src/com/example/feature/test.kt line 7: Trocar por DSSpacing.lg:
                @@ -2 +2
                + import io.github.romulomga.dskit.DSSpacing
                @@ -7 +8
                -     val a = Modifier.padding(16.dp)
                +     val a = Modifier.padding(DSSpacing.lg)
                """
            )
    }

    fun testTheAppDesignSystemPackageIsExempt() {
        lint().files(
            *stubs,
            kotlin(
                """
                package com.example.designsystem
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.padding
                import androidx.compose.ui.unit.dp
                import androidx.compose.ui.graphics.Color

                fun card() {
                    val m = Modifier.padding(16.dp)
                    val c = Color(0xFFD0212E)
                }
                """
            ).indented()
        ).allowMissingSdk().skipTestModes(*TextMatchingModes).run().expectClean()
    }
}

/**
 * As regras de token ainda comparam o texto do código em vez de resolver o símbolo: um alias (`Color as C`) ou
 * espaços no meio (`16 . dp`) escapam delas. Limitação conhecida (CHANGELOG 0.1.2); estes modos voltam quando os
 * detectores passarem a resolver o símbolo. A regra de componentes (`DSComponent`) já roda em todos os modos.
 */
private val TextMatchingModes = arrayOf(TestMode.IMPORT_ALIAS, TestMode.WHITESPACE)
