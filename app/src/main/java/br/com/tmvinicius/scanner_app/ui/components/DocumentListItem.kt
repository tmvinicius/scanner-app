package br.com.tmvinicius.scanner_app.ui.components

import android.content.res.Configuration
import android.text.format.Formatter
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.tmvinicius.scanner_app.R
import br.com.tmvinicius.scanner_app.ui.sample.SampleDocuments
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme
import java.text.DateFormat
import java.util.Date

/** Linha da lista de documentos: miniatura, nome, data, tamanho e menu rápido. */
@Composable
fun DocumentListItem(
    document: DocumentItemUi,
    onClick: () -> Unit,
    onShareClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        headlineContent = {
            Text(text = document.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Text(text = documentDetails(document.createdAtMillis, document.sizeBytes))
        },
        leadingContent = {
            DocumentThumbnail(filePath = document.filePath, modifier = Modifier.size(width = 44.dp, height = 56.dp))
        },
        trailingContent = {
            DocumentQuickMenu(
                documentName = document.name,
                onShareClick = onShareClick,
                onRenameClick = onRenameClick,
                onDeleteClick = onDeleteClick,
            )
        },
        modifier = modifier.clickable(onClickLabel = stringResource(R.string.document_open_action), onClick = onClick),
    )
}

/** Botão "mais opções" com compartilhar, renomear e excluir. */
@Composable
private fun DocumentQuickMenu(
    documentName: String,
    onShareClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.document_more_options, documentName),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            QuickMenuItem(R.string.action_share, R.drawable.ic_share) { expanded = false; onShareClick() }
            QuickMenuItem(R.string.action_rename, R.drawable.ic_edit) { expanded = false; onRenameClick() }
            QuickMenuItem(R.string.action_delete, R.drawable.ic_delete) { expanded = false; onDeleteClick() }
        }
    }
}

@Composable
private fun QuickMenuItem(@StringRes textRes: Int, @DrawableRes iconRes: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text = stringResource(textRes)) },
        leadingIcon = { Icon(painter = painterResource(iconRes), contentDescription = null) },
        onClick = onClick,
    )
}

/** "27/10/26 09:15 · 240 kB", no formato do idioma do aparelho. */
@Composable
private fun documentDetails(createdAtMillis: Long, sizeBytes: Long): String {
    val date = remember(createdAtMillis) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(createdAtMillis))
    }
    return stringResource(R.string.document_details, date, formattedFileSize(sizeBytes))
}

/** Tamanho do arquivo no formato do aparelho, ex.: "240 kB". */
@Composable
fun formattedFileSize(sizeBytes: Long): String {
    val context = LocalContext.current
    return remember(sizeBytes) { Formatter.formatShortFileSize(context, sizeBytes) }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Escuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DocumentListItemPreview() {
    ScannerTheme(dynamicColor = false) {
        DocumentListItem(
            document = SampleDocuments.items.first(),
            onClick = {},
            onShareClick = {},
            onRenameClick = {},
            onDeleteClick = {},
        )
    }
}
