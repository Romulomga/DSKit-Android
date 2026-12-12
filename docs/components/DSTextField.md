# DSTextField

Campo de texto do Material 3 (`OutlinedTextField`), com contorno e rótulo que flutua para a borda ao focar. Abaixo dele vai o texto de apoio ou, se houver, o erro. Ocupa a largura toda.

## Quando usar

Para entrada de texto livre: nome, e-mail, senha, busca, descrição. Para números inteiros, use [`DSNumberField`](DSNumberField.md). Para escolher entre opções fixas, use [`DSDropdownField`](DSDropdownField.md). Para sugestões enquanto digita, use [`DSAutocompleteField`](DSAutocompleteField.md).

Só um ícone aparece à direita, nesta ordem de prioridade: olho da senha (`password`), botão de limpar (`clearable`, com texto, habilitado e editável), ícone de erro.

## Uso

```kotlin
DSTextField(
    value = email,
    onValueChange = { email = it },
    label = "E-mail",
    errorText = if (emailInvalid) "E-mail inválido" else null,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
)

DSTextField(value = password, onValueChange = { password = it }, label = "Senha", password = true)
```

```kotlin
DSTextField(
    value = description,
    onValueChange = { description = it },
    label = "Descrição",
    supportingText = "Mínimo 20 caracteres",
    singleLine = false,
    maxLines = 6
)
```

## Parâmetros

| Parâmetro | Tipo | Padrão | Descrição |
| --- | --- | --- | --- |
| `value` | `String` | obrigatório | O texto atual. |
| `onValueChange` | `(String) -> Unit` | obrigatório | Chamado a cada edição. |
| `label` | `String` | obrigatório | Rótulo do campo; é também o que o TalkBack lê. |
| `modifier` | `Modifier` | `Modifier` | Modificador do campo (que já ocupa a largura toda). |
| `placeholder` | `String?` | `null` | Dica dentro do campo vazio, depois que o rótulo flutuou. |
| `supportingText` | `String?` | `null` | Linha de apoio ("Mínimo 6 caracteres"). Some quando há erro. |
| `errorText` | `String?` | `null` | Mensagem de erro. Não nula, o campo fica em estado de erro. |
| `leadingIcon` | `ImageVector?` | `null` | Ícone decorativo no início (busca, e-mail). |
| `password` | `Boolean` | `false` | Esconde o texto e mostra o olho para alternar. Com `keyboardOptions` padrão, usa `KeyboardType.Password`. |
| `clearable` | `Boolean` | `false` | Mostra o botão de limpar enquanto há texto. |
| `onClear` | `(() -> Unit)?` | `null` | Chamado depois de o botão de limpar esvaziar o texto, e só nele: apagar digitando não chama. |
| `enabled` | `Boolean` | `true` | Habilita ou desabilita o campo. |
| `readOnly` | `Boolean` | `false` | Mostra o valor sem deixar editar. |
| `singleLine` | `Boolean` | `true` | `false` para textos longos, que crescem até `maxLines`. |
| `maxLines` | `Int` | `1` se `singleLine`, senão `Int.MAX_VALUE` | Máximo de linhas. |
| `keyboardOptions` | `KeyboardOptions` | `KeyboardOptions.Default` | Tipo de teclado e ação do IME. |
| `keyboardActions` | `KeyboardActions` | `KeyboardActions.Default` | O que fazer na ação do IME. |
| `contentType` | `ContentType?` | `null` | O que o campo guarda, para o autofill (`EmailAddress`, `NewPassword`…). |
| `leadingContent` | `(@Composable () -> Unit)?` | `null` | Conteúdo próprio no início, no lugar de `leadingIcon`: um seletor que faz parte do valor (DDI, UF de um registro). |
| `trailingContent` | `(@Composable () -> Unit)?` | `null` | Conteúdo próprio no fim (sufixo que se escolhe, unidade). Fica atrás do olho da senha e na frente do limpar e do ícone de erro. |
| `visualTransformation` | `VisualTransformation` | `VisualTransformation.None` | Como o texto aparece sem mudar o `value`: a máscara de telefone ou documento enquanto se digita. O estado guarda só os dígitos e o cursor fica no lugar. Ignorado com a senha escondida. |

## Máscara ao digitar

Guarde só o que importa no estado e formate na exibição com uma `VisualTransformation` (com o `OffsetMapping` certo,
o cursor não pula para o fim ao editar no meio):

```kotlin
DSTextField(
    value = digits,
    onValueChange = { digits = it.filter(Char::isDigit).take(11) },
    label = "Telefone",
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    visualTransformation = PhoneMask
)
```

Reformatar o `value` a cada tecla (`onValueChange = { value = mask(it) }`) também mostra a máscara, mas o cursor
volta para o fim quando a pessoa corrige um dígito no meio.

## Valor em partes

Quando o valor tem partes que se escolhem (DDI + número, UF + número de registro + tipo), mostre tudo num campo só,
com o seletor em `leadingContent`/`trailingContent`, em vez de campos soltos lado a lado: a pessoa lê como uma coisa
só. Cada seletor precisa de alvo de 48 dp e de uma descrição que diga o que ele escolhe ("UF do CRECI: SP").

## Acessibilidade

- O TalkBack lê o `label`.
- Com `errorText`, o campo ganha a semântica `error(errorText)` e o TalkBack anuncia o erro.
- O olho da senha tem a descrição "Mostrar senha" / "Ocultar senha"; o botão de limpar, "Limpar". Os dois são `IconButton` com alvo de 48 dp.
- `leadingIcon` e o ícone de erro são decorativos.
- A dica do campo vazio (o `placeholder` e o rótulo em repouso) fica numa linha, com "…", até a fonte a 150 %, e o
  campo mantém a altura dos outros; a partir de 150 % ela quebra linha, porque cortar esconderia quase tudo. O TalkBack
  lê o texto inteiro.

## Screenshots

`inputs_text_field`:

![](../../components/screenshots/inputs_text_field_light.png)

![](../../components/screenshots/inputs_text_field_hints_light.png) ![](../../components/screenshots/inputs_text_field_hints_font200.png)

Também existem `inputs_text_field_dark`, `_font200`, `_rtl` e `_highcontrast`.
