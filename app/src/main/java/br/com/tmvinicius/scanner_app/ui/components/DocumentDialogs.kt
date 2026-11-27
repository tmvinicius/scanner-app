package br.com.tmvinicius.scanner_app.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import br.com.tmvinicius.scanner_app.R
import br.com.tmvinicius.scanner_app.domain.model.DocumentNaming
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme

/** Tag do campo de nome, para os testes de UI. */
const val RENAME_FIELD_TAG = "rename_field"

/**
 * Diálogo para renomear. O botão Salvar só fica ativo quando o nome, depois de tirados os
 * caracteres não permitidos, não está vazio (a mesma regra do caso de uso RenameDocument).
 */
@Composable
fun RenameDocumentDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(currentName, selection = TextRange(0, currentName.length)))
    }
    val isValid = DocumentNaming.sanitize(field.text).isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.rename_title)) },
        text = {
            OutlinedTextField(
                value = field,
                onValueChange = { field = it },
                label = { Text(text = stringResource(R.string.rename_label)) },
                singleLine = true,
                isError = !isValid,
                supportingText = {
                    if (!isValid) Text(text = stringResource(R.string.rename_empty_error))
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.testTag(RENAME_FIELD_TAG),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(field.text) }, enabled = isValid) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_cancel)) }
        },
    )
}

/** Confirmação antes de excluir: arquivo e registro somem de vez. */
@Composable
fun DeleteDocumentDialog(
    documentName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.delete_title)) },
        text = { Text(text = stringResource(R.string.delete_message, documentName)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_cancel)) }
        },
    )
}

@Preview(name = "Renomear · claro")
@Preview(name = "Renomear · escuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RenameDocumentDialogPreview() {
    ScannerTheme(dynamicColor = false) {
        RenameDocumentDialog(currentName = "Documento_2026-10-27_0915", onConfirm = {}, onDismiss = {})
    }
}

@Preview(name = "Excluir · claro")
@Preview(name = "Excluir · escuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DeleteDocumentDialogPreview() {
    ScannerTheme(dynamicColor = false) {
        DeleteDocumentDialog(documentName = "Documento_2026-10-27_0915", onConfirm = {}, onDismiss = {})
    }
}
