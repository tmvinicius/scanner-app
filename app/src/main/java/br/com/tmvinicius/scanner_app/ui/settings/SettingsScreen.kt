package br.com.tmvinicius.scanner_app.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import br.com.tmvinicius.scanner_app.BuildConfig
import br.com.tmvinicius.scanner_app.R
import br.com.tmvinicius.scanner_app.domain.model.DocumentNaming
import br.com.tmvinicius.scanner_app.domain.model.ThemeMode
import br.com.tmvinicius.scanner_app.ui.components.BackTopAppBar
import br.com.tmvinicius.scanner_app.ui.theme.ScannerTheme

/** Tag do campo de prefixo, para os testes de UI. */
const val PREFIX_FIELD_TAG = "prefix_field"

/** Composable de rota: liga a tela Configurações ao [SettingsViewModel]. */
@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    SettingsEvent.SaveFailed ->
                        snackbarHostState.showSnackbar(resources.getString(R.string.settings_save_failed))
                }
            }
        }
    }

    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)
    SettingsScreen(
        uiState = uiState,
        versionName = BuildConfig.VERSION_NAME,
        onBack = onBack,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onFileNamePrefixChanged = viewModel::onFileNamePrefixChanged,
        // Abre no navegador; o app continua sem a permissão INTERNET.
        onOpenPrivacyPolicy = privacyPolicyUrl.takeIf { it.isNotBlank() }?.let { url -> { context.openUrl(url) } },
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

private fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (e: ActivityNotFoundException) {
        // Sem navegador instalado: o resumo da política já está no diálogo.
    }
}

/**
 * Tela Configurações: tema, nome dos arquivos novos, política de privacidade e versão.
 *
 * @param onOpenPrivacyPolicy abre a política completa no navegador; `null` enquanto ela não
 *   estiver publicada (o diálogo mostra só o resumo).
 */
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    versionName: String,
    onBack: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onFileNamePrefixChanged: (String) -> Unit,
    onOpenPrivacyPolicy: (() -> Unit)?,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var showPrefixDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = { BackTopAppBar(title = stringResource(R.string.settings_title), onBack = onBack) },
    ) { innerPadding ->
        if (uiState.isLoading) return@Scaffold
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            SectionTitle(R.string.settings_section_appearance)
            ThemeOptions(selected = uiState.themeMode, onSelected = onThemeModeSelected)

            HorizontalDivider()
            SectionTitle(R.string.settings_section_documents)
            ListItem(
                headlineContent = { Text(text = stringResource(R.string.settings_file_name)) },
                supportingContent = {
                    Text(text = fileNamePreview(uiState.fileNamePrefix, uiState.nowMillis))
                },
                modifier = Modifier.clickable { showPrefixDialog = true },
            )

            HorizontalDivider()
            SectionTitle(R.string.settings_section_about)
            ListItem(
                headlineContent = { Text(text = stringResource(R.string.settings_privacy_policy)) },
                supportingContent = { Text(text = stringResource(R.string.settings_privacy_summary)) },
                modifier = Modifier.clickable { showPrivacyDialog = true },
            )
            ListItem(
                headlineContent = { Text(text = stringResource(R.string.settings_version)) },
                supportingContent = { Text(text = versionName) },
            )
        }
    }

    if (showPrefixDialog) {
        FileNamePrefixDialog(
            currentPrefix = uiState.fileNamePrefix,
            nowMillis = uiState.nowMillis,
            onConfirm = { prefix ->
                showPrefixDialog = false
                onFileNamePrefixChanged(prefix)
            },
            onDismiss = { showPrefixDialog = false },
        )
    }
    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onOpenFullPolicy = onOpenPrivacyPolicy, onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
private fun SectionTitle(@StringRes textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp)
            .semantics { heading() },
    )
}

/** Três opções de tema; a linha inteira é clicável (área de toque ≥ 48 dp) e lida como um grupo. */
@Composable
private fun ThemeOptions(selected: ThemeMode, onSelected: (ThemeMode) -> Unit) {
    Column(modifier = Modifier.selectableGroup()) {
        ThemeMode.entries.forEach { mode ->
            ListItem(
                headlineContent = { Text(text = stringResource(mode.labelRes())) },
                leadingContent = { RadioButton(selected = mode == selected, onClick = null) },
                modifier = Modifier.selectable(
                    selected = mode == selected,
                    onClick = { onSelected(mode) },
                    role = Role.RadioButton,
                ),
            )
        }
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

/** Nome que o próximo documento escaneado vai receber, ex.: "Documento_2026-12-03_1015.pdf". */
private fun fileNamePreview(prefix: String, nowMillis: Long): String =
    DocumentNaming.fileName(DocumentNaming.defaultName(prefix, nowMillis))

@Composable
private fun FileNamePrefixDialog(
    currentPrefix: String,
    nowMillis: Long,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var prefix by rememberSaveable { mutableStateOf(currentPrefix) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_file_name)) },
        text = {
            OutlinedTextField(
                value = prefix,
                onValueChange = { prefix = it },
                label = { Text(text = stringResource(R.string.settings_file_name_prefix)) },
                singleLine = true,
                // Prefixo vazio vira "Documento", como na regra de nomes.
                supportingText = {
                    Text(text = stringResource(R.string.settings_file_name_example, fileNamePreview(prefix, nowMillis)))
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.testTag(PREFIX_FIELD_TAG),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(prefix) }) { Text(text = stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_cancel)) }
        },
    )
}

/** Resumo da política (funciona sem internet) e, quando publicada, o link para a versão completa. */
@Composable
private fun PrivacyPolicyDialog(onOpenFullPolicy: (() -> Unit)?, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_privacy_policy)) },
        text = { Text(text = stringResource(R.string.privacy_policy_text)) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_close)) }
        },
        dismissButton = if (onOpenFullPolicy != null) {
            {
                TextButton(onClick = { onDismiss(); onOpenFullPolicy() }) {
                    Text(text = stringResource(R.string.settings_privacy_open_full))
                }
            }
        } else {
            null
        },
    )
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Escuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenPreview() {
    ScannerTheme(dynamicColor = false) {
        SettingsScreen(
            uiState = SettingsUiState(nowMillis = 1_796_390_100_000),
            versionName = "0.1.0",
            onBack = {},
            onThemeModeSelected = {},
            onFileNamePrefixChanged = {},
            onOpenPrivacyPolicy = null,
        )
    }
}
