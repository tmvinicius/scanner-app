package br.com.tmvinicius.scanner_app.data.files

import android.content.Context
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

/**
 * URIs `content://<applicationId>.fileprovider/documentos/...`. O FileProvider (AndroidManifest +
 * `res/xml/file_paths.xml`) só expõe a pasta de documentos, e a leitura só é liberada para o app
 * que recebe a intent com `FLAG_GRANT_READ_URI_PERMISSION`.
 */
class FileProviderLinkProvider @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : DocumentLinkProvider {

    override fun contentUriFor(path: String): String =
        FileProvider.getUriForFile(context, "${context.packageName}$AUTHORITY_SUFFIX", File(path)).toString()

    private companion object {
        /** Igual ao `android:authorities` do provider no AndroidManifest. */
        const val AUTHORITY_SUFFIX = ".fileprovider"
    }
}
