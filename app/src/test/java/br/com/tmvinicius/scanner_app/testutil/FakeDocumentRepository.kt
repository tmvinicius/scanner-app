package br.com.tmvinicius.scanner_app.testutil

import br.com.tmvinicius.scanner_app.domain.model.Document
import br.com.tmvinicius.scanner_app.domain.model.DocumentError
import br.com.tmvinicius.scanner_app.domain.model.ScannedPdf
import br.com.tmvinicius.scanner_app.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Repositório em memória para testar ViewModels sem banco nem arquivos. */
class FakeDocumentRepository(initial: List<Document> = emptyList()) : DocumentRepository {

    val documents = MutableStateFlow(initial)

    /** Quando preenchido, a operação correspondente falha com este erro. */
    var saveScanError: Throwable? = null
    var renameError: Throwable? = null
    var deleteError: Throwable? = null
    var shareError: Throwable? = null
    var exportError: Throwable? = null

    /** Destinos recebidos por [export], na ordem. */
    val exportedTo = mutableListOf<String>()

    override fun observeDocuments(): Flow<List<Document>> = documents

    override fun observeDocument(id: Long): Flow<Document?> =
        documents.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun saveScan(scannedPdf: ScannedPdf): Result<Document> {
        saveScanError?.let { return Result.failure(it) }
        val document = Document(
            id = (documents.value.maxOfOrNull { it.id } ?: 0) + 1,
            name = "Documento",
            filePath = "/documentos/Documento.pdf",
            sizeBytes = 0,
            createdAtMillis = 0,
            pageCount = scannedPdf.pageCount,
        )
        documents.update { listOf(document) + it }
        return Result.success(document)
    }

    override suspend fun rename(id: Long, newName: String): Result<Document> {
        renameError?.let { return Result.failure(it) }
        val current = find(id) ?: return Result.failure(DocumentError.NotFound(id))
        val renamed = current.copy(name = newName)
        documents.update { list -> list.map { if (it.id == id) renamed else it } }
        return Result.success(renamed)
    }

    override suspend fun delete(id: Long): Result<Unit> {
        deleteError?.let { return Result.failure(it) }
        if (find(id) == null) return Result.failure(DocumentError.NotFound(id))
        documents.update { list -> list.filterNot { it.id == id } }
        return Result.success(Unit)
    }

    override suspend fun contentUri(id: Long): Result<String> {
        shareError?.let { return Result.failure(it) }
        if (find(id) == null) return Result.failure(DocumentError.NotFound(id))
        return Result.success(contentUriFor(id))
    }

    override suspend fun export(id: Long, destinationUri: String): Result<Unit> {
        exportError?.let { return Result.failure(it) }
        if (find(id) == null) return Result.failure(DocumentError.NotFound(id))
        exportedTo += destinationUri
        return Result.success(Unit)
    }

    private fun find(id: Long) = documents.value.firstOrNull { it.id == id }

    companion object {
        fun contentUriFor(id: Long) = "content://test.fileprovider/documentos/$id.pdf"
    }
}

fun testDocument(id: Long, name: String = "Documento $id", createdAtMillis: Long = id * 1_000) = Document(
    id = id,
    name = name,
    filePath = "/documentos/$name.pdf",
    sizeBytes = 1_024 * id,
    createdAtMillis = createdAtMillis,
    pageCount = 1,
)
