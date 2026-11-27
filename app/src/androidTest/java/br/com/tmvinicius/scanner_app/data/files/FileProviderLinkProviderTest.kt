package br.com.tmvinicius.scanner_app.data.files

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Confere o FileProvider de verdade (AndroidManifest + res/xml/file_paths.xml). */
@RunWith(AndroidJUnit4::class)
class FileProviderLinkProviderTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val documentsDir = File(context.filesDir, "documentos")
    private val pdf = File(documentsDir, "Contrato de aluguel.pdf")
    private val provider = FileProviderLinkProvider(context)

    @Before
    fun setUp() {
        documentsDir.mkdirs()
        pdf.writeText("%PDF-1.7 teste")
    }

    @After
    fun tearDown() {
        pdf.delete()
    }

    @Test
    fun documentInDocumentsFolder_getsAppContentUri() {
        val uri = Uri.parse(provider.contentUriFor(pdf.absolutePath))

        assertEquals("content", uri.scheme)
        assertEquals("${context.packageName}.fileprovider", uri.authority)
        assertTrue(uri.path.orEmpty().startsWith("/documentos/"))
    }

    @Test
    fun receivingAppSeesFileNameAndContent() {
        val uri = Uri.parse(provider.contentUriFor(pdf.absolutePath))

        val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        val content = context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }

        assertEquals(pdf.name, name)
        assertEquals("%PDF-1.7 teste", content)
    }

    @Test(expected = IllegalArgumentException::class)
    fun fileOutsideDocumentsFolder_isRefused() {
        val outside = File(context.filesDir, "settings.preferences_pb")
        provider.contentUriFor(outside.absolutePath)
    }
}
