package br.com.tmvinicius.scanner_app.ui.image

import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.key.Keyer
import coil3.request.Options
import coil3.size.Dimension
import java.io.File

/**
 * Desenha a primeira página de um PDF com o `PdfRenderer` do Android. O Coil chama [fetch]
 * fora da thread principal e guarda o resultado no cache de memória (chave em [PdfPageKeyer]).
 */
class PdfPageFetcher(
    private val page: PdfPage,
    private val options: Options,
) : Fetcher {

    override suspend fun fetch(): FetchResult {
        val file = File(page.filePath)
        val bitmap = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                renderer.openPage(0).use { pdfPage ->
                    val width = requestedWidth()
                    val height = (width.toLong() * pdfPage.height / pdfPage.width.coerceAtLeast(1)).toInt()
                        .coerceIn(1, MAX_SIZE_PX)
                    createBitmap(width, height).apply {
                        // O PDF pode ter fundo transparente; a página aparece branca, como no papel.
                        eraseColor(Color.WHITE)
                        pdfPage.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                }
            }
        }
        return ImageFetchResult(image = bitmap.asImage(), isSampled = true, dataSource = DataSource.DISK)
    }

    /** Largura pedida pela tela (em pixels), limitada para não estourar a memória. */
    private fun requestedWidth(): Int =
        ((options.size.width as? Dimension.Pixels)?.px ?: DEFAULT_WIDTH_PX).coerceIn(1, MAX_SIZE_PX)

    class Factory : Fetcher.Factory<PdfPage> {
        override fun create(data: PdfPage, options: Options, imageLoader: ImageLoader): Fetcher =
            PdfPageFetcher(data, options)
    }

    private companion object {
        const val DEFAULT_WIDTH_PX = 1_080
        const val MAX_SIZE_PX = 2_048
    }
}

/** Chave de cache: muda quando o arquivo é renomeado ou alterado. */
class PdfPageKeyer : Keyer<PdfPage> {
    override fun key(data: PdfPage, options: Options): String {
        val file = File(data.filePath)
        return "pdf-page:${file.absolutePath}:${file.lastModified()}:${file.length()}"
    }
}
