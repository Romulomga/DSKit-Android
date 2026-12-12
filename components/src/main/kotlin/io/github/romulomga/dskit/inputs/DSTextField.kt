package io.github.romulomga.dskit

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import io.github.romulomga.dskit.components.R

/**
 * Campo de texto do Material 3, com contorno e rótulo que flutua para a borda ao focar. Abaixo dele, o
 * texto de apoio ou, se houver, o erro (na cor de erro, e o TalkBack anuncia).
 *
 * @param label rótulo do campo; é também o que o TalkBack lê.
 * @param placeholder dica dentro do campo vazio, depois que o rótulo flutuou.
 * @param supportingText linha de apoio ("Mínimo 6 caracteres").
 * @param errorText mensagem de erro; não nula, o campo fica em estado de erro.
 * @param leadingIcon ícone decorativo à esquerda (busca, e-mail).
 * @param leadingContent conteúdo próprio no início, no lugar de [leadingIcon]: um seletor que faz parte do valor,
 * como o DDI de um telefone ou a UF de um registro. Garanta alvo de 48 dp e descrição para o TalkBack.
 * @param trailingContent conteúdo próprio no fim (um sufixo que se escolhe, uma unidade). Fica atrás do olho da
 * senha e na frente do botão de limpar e do ícone de erro.
 * @param password esconde o texto e mostra o olho para alternar. Força o teclado de senha (sem sugestão nem
 * aprendizado, mesmo com [keyboardOptions] próprio) e avisa o autofill que o campo é senha.
 * @param clearable mostra o botão de limpar enquanto há texto.
 * @param onClear chamado depois de o botão de limpar esvaziar o texto, e só nele: apagar digitando não chama. Para a
 * tela que distingue o "x" de quem apagou à mão (um evento de "limpar a busca"). Igual ao DSKit iOS 1.0.54.
 * @param singleLine `false` para textos longos, que crescem até [maxLines].
 * @param contentType o que o campo guarda, para o autofill do sistema e os gerenciadores de senha
 * (`ContentType.EmailAddress`, `ContentType.Username`, `ContentType.NewPassword`…). Com [password] e sem
 * este, é `ContentType.Password`.
 * @param visualTransformation como o texto aparece, sem mudar o [value]: a máscara de um telefone ou documento
 * enquanto se digita. O estado guarda só o que importa (os dígitos) e o cursor fica onde a pessoa está. Ignorado
 * com [password] escondido.
 * @param labelStyle o rótulo dentro do campo, subindo para a borda (o Material), ou fora, em cima; por padrão o do
 * app ([LocalDSTextFieldLabelStyle]).
 */
@Composable
public fun DSTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    leadingIcon: ImageVector? = null,
    password: Boolean = false,
    clearable: Boolean = false,
    onClear: (() -> Unit)? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentType: ContentType? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    labelStyle: DSTextFieldLabelStyle = LocalDSTextFieldLabelStyle.current
) {
    val above = labelStyle == DSTextFieldLabelStyle.Above

    if (above) {
        LabelAbove(label, modifier) {
            DSTextFieldInput(
                value, onValueChange, label, above, Modifier.semantics { contentDescription = label }, placeholder,
                supportingText, errorText, leadingIcon, password, clearable, onClear, enabled, readOnly, singleLine, maxLines,
                keyboardOptions, keyboardActions, contentType, visualTransformation, leadingContent, trailingContent
            )
        }
    } else {
        DSTextFieldInput(
            value, onValueChange, label, above, modifier, placeholder, supportingText, errorText, leadingIcon, password,
            clearable, onClear, enabled, readOnly, singleLine, maxLines, keyboardOptions, keyboardActions, contentType,
            visualTransformation, leadingContent, trailingContent
        )
    }
}

@Suppress("LongParameterList")
@Composable
private fun DSTextFieldInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    labelAbove: Boolean,
    modifier: Modifier,
    placeholder: String?,
    supportingText: String?,
    errorText: String?,
    leadingIcon: ImageVector?,
    password: Boolean,
    clearable: Boolean,
    onClear: (() -> Unit)?,
    enabled: Boolean,
    readOnly: Boolean,
    singleLine: Boolean,
    maxLines: Int,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    contentType: ContentType?,
    visualTransformation: VisualTransformation,
    leadingContent: (@Composable () -> Unit)?,
    trailingContent: (@Composable () -> Unit)?
) {
    var revealed by rememberSaveable { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val isError = errorText != null
    val autofillType = contentType ?: if (password) ContentType.Password else null

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .then(if (errorText != null) Modifier.semantics { error(errorText) } else Modifier)
            .then(if (autofillType != null) Modifier.semantics { this.contentType = autofillType } else Modifier),
        enabled = enabled,
        readOnly = readOnly,
        // Flutuando sobre o contorno (com texto ou foco), o rótulo fica numa linha: duas, com a fonte grande, passavam por
        // cima da borda. Em repouso, dentro do campo, é dica como o placeholder ([fieldHintMaxLines]). O TalkBack lê o
        // texto inteiro. Em cima do campo, o título é do [LabelAbove].
        label = if (labelAbove) {
            null
        } else {
            { Text(label, maxLines = if (focused || value.isNotEmpty()) 1 else fieldHintMaxLines(), overflow = TextOverflow.Ellipsis) }
        },
        interactionSource = interactionSource,
        placeholder = placeholder?.let { { DSFieldPlaceholder(it) } },
        leadingIcon = leadingContent ?: leadingIcon?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = when {
            password -> {
                {
                    val description = stringResource(if (revealed) R.string.dskit_hide_password else R.string.dskit_show_password)
                    IconButton(onClick = { revealed = !revealed }) {
                        Icon(if (revealed) DSIcons.VisibilityOff else DSIcons.Visibility, contentDescription = description)
                    }
                }
            }

            trailingContent != null -> trailingContent

            clearable && value.isNotEmpty() && enabled && !readOnly -> {
                {
                    IconButton(
                        onClick = {
                            onValueChange("")
                            onClear?.invoke()
                        }
                    ) {
                        Icon(DSIcons.Cancel, contentDescription = stringResource(R.string.dskit_clear))
                    }
                }
            }

            isError -> {
                { Icon(DSIcons.Error, contentDescription = null) }
            }

            else -> null
        },
        supportingText = (errorText ?: supportingText)?.let { { Text(it) } },
        isError = isError,
        visualTransformation = if (password && !revealed) PasswordVisualTransformation() else visualTransformation,
        keyboardOptions = if (password) {
            keyboardOptions.copy(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
        } else {
            keyboardOptions
        },
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines
    )
}

@DSPreviews
@Composable
private fun DSTextFieldPreview() {
    DSPreviewContainer("Text field") {
        Column(verticalArrangement = Arrangement.spacedBy(DSSpacing.sm)) {
            DSTextField(value = "", onValueChange = {}, label = "Name", supportingText = "As it shows on your profile")

            DSTextField(value = "secret", onValueChange = {}, label = "Password", password = true)

            DSTextField(value = "broker@", onValueChange = {}, label = "Email", errorText = "Invalid email")

            DSTextField(value = "Ipanema", onValueChange = {}, label = "Search", leadingIcon = DSIcons.Search, clearable = true)

            DSTextField(
                value = "11 98765-4321",
                onValueChange = {},
                label = "Phone",
                leadingContent = { DSTextButton("+55", onClick = {}) }
            )
        }
    }
}

/** A dica longa (rótulo em repouso e placeholder): uma linha com "…" na fonte padrão, livre na fonte grande. */
@DSPreviews
@Composable
private fun DSTextFieldHintsPreview() {
    DSPreviewContainer("Text field hints") {
        Column(verticalArrangement = Arrangement.spacedBy(DSSpacing.sm)) {
            DSTextField(
                value = "",
                onValueChange = {},
                label = "Type the name of the neighborhood, city or condominium",
                leadingIcon = DSIcons.Search,
                clearable = true
            )

            DSTextField(
                value = "",
                onValueChange = {},
                label = "Search",
                placeholder = "Type the code, the description or the address of the listing",
                leadingIcon = DSIcons.Search,
                labelStyle = DSTextFieldLabelStyle.Above
            )
        }
    }
}
