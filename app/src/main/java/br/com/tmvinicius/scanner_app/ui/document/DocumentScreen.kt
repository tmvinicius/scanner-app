package br.com.tmvinicius.scanner_app.ui.document

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import br.com.tmvinicius.scanner_app.R
import br.com.tmvinicius.scanner_app.domain.model.DocumentNaming
import br.com.tmvinicius.scanner_app.ui.components.BackTopAppBar
import br.com.tmvinicius.scanner_app.ui.components.DeleteDocumentDialog
import br.com.tmvinicius.scanner_app.ui.components.DocumentItemUi
import br.com.tmvinicius.scanner_app.ui.components.DocumentThumbnail
import br.com.tmvinicius.scanner_app.ui.components.RenameDocumentDialog
import br.com.tmvinicius.scanner_app.ui.components.formattedFileSize
import br.com.tmvinicius.scanner_app.ui.components.openDocument
import br.com.tmvinicius.scanner_app.ui.components.shareDocument
import br.com.tmvinicius.scanner_app.ui.sample.SampleDocuments
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme

/** Composable de rota: liga a tela Documento ao [DocumentViewModel] e às intents do sistema. */
@Composable
fun DocumentRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DocumentViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(PDF_MIME_TYPE),
    ) { destination -> viewModel.onExportDestinationChosen(destination?.toString()) }

    val context = LocalContext.current
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnBack by rememberUpdatedState(onBack)
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is DocumentEvent.ShareFile -> context.shareDocument(event.contentUri, event.documentName)
                    is DocumentEvent.OpenFile -> if (!context.openDocument(event.contentUri)) {
                        snackbarHostState.showSnackbar(resources.getString(R.string.open_no_app))
                    }
                    DocumentEvent.Deleted -> currentOnBack()
                    is DocumentEvent.ShowMessage ->
                        snackbarHostState.showSnackbar(resources.getString(event.message.stringRes()))
                }
            }
        }
    }

    DocumentScreen(
        uiState = uiState,
        onBack = onBack,
        onShareClick = viewModel::onShareClick,
        onSaveClick = { name -> exportLauncher.launch(DocumentNaming.fileName(name)) },
        onOpenWithClick = viewModel::onOpenWithClick,
        onRename = viewModel::onRename,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

private const val PDF_MIME_TYPE = "application/pdf"

@StringRes
private fun DocumentMessage.stringRes(): Int = when (this) {
    DocumentMessage.ShareFailed -> R.string.share_failed
    DocumentMessage.ExportSucceeded -> R.string.export_succeeded
    DocumentMessage.ExportFailed -> R.string.export_failed
    DocumentMessage.InvalidName -> R.string.rename_empty_error
    DocumentMessage.RenameFailed -> R.string.rename_failed
    DocumentMessage.DeleteFailed -> R.string.delete_failed
}

/**
 * Tela Documento: prévia da página, nome (editável), tamanho e ações. Compartilhar fica em
 * destaque; excluir sempre pede confirmação.
 *
 * @param onSaveClick recebe o nome do documento, para sugerir o nome do arquivo no seletor.
 */
@Composable
fun DocumentScreen(
    uiState: DocumentUiState,
    onBack: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: (String) -> Unit,
    onOpenWithClick: () -> Unit,
    onRename: (String) -> Unit,
    onDeleteConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val document = uiState.document
    var showRename by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            BackTopAppBar(
                title = document?.name ?: stringResource(R.string.document_title_fallback),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .padding(16.dp)
        when {
            // Ainda lendo o banco.
            uiState.isLoading -> Unit
            document == null -> DocumentNotFound(modifier = contentModifier)
            else -> DocumentContent(
                document = document,
                onShareClick = onShareClick,
                onSaveClick = { onSaveClick(document.name) },
                onOpenWithClick = onOpenWithClick,
                onRenameClick = { showRename = true },
                onDeleteClick = { showDelete = true },
                modifier = contentModifier,
            )
        }
    }

    if (document != null && showRename) {
        RenameDocumentDialog(
            currentName = document.name,
            onConfirm = { newName ->
                showRename = false
                onRename(newName)
            },
            onDismiss = { showRename = false },
        )
    }
    if (document != null && showDelete) {
        DeleteDocumentDialog(
            documentName = document.name,
            onConfirm = {
                showDelete = false
                onDeleteConfirmed()
            },
            onDismiss = { showDelete = false },
        )
    }
}

@Composable
private fun DocumentContent(
    document: DocumentItemUi,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onOpenWithClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DocumentThumbnail(
            filePath = document.filePath,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.document_size, formattedFileSize(document.sizeBytes)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRenameClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.action_rename),
                )
            }
        }

        Button(onClick = onShareClick, modifier = Modifier.fillMaxWidth()) {
            ButtonIcon(R.drawable.ic_share)
            Text(text = stringResource(R.string.action_share))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onSaveClick, modifier = Modifier.weight(1f)) {
                ButtonIcon(R.drawable.ic_download)
                Text(text = stringResource(R.string.action_save_to_device), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(onClick = onOpenWithClick, modifier = Modifier.weight(1f)) {
                ButtonIcon(R.drawable.ic_open_in_new)
                Text(text = stringResource(R.string.action_open_with), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        TextButton(
            onClick = onDeleteClick,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            ButtonIcon(R.drawable.ic_delete)
            Text(text = stringResource(R.string.action_delete))
        }
    }
}

/** Ícone decorativo dentro de um botão que já tem texto. */
@Composable
private fun ButtonIcon(@DrawableRes iconRes: Int) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = null,
        modifier = Modifier.size(ButtonDefaults.IconSize),
    )
    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
}

@Composable
private fun DocumentNotFound(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_document),
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.document_not_found),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Escuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DocumentScreenPreview() {
    ScannerTheme(dynamicColor = false) {
        DocumentScreen(
            uiState = DocumentUiState(document = SampleDocuments.items.first()),
            onBack = {},
            onShareClick = {},
            onSaveClick = {},
            onOpenWithClick = {},
            onRename = {},
            onDeleteConfirmed = {},
        )
    }
}
