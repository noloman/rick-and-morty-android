package me.manulorenzo.rickandmorty.data.export

import android.content.ContentProvider
import android.content.ContentValues
import android.content.ContextWrapper
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.test.mock.MockContentResolver
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.test.runTest
import me.manulorenzo.rickandmorty.domain.export.CharacterCsv
import me.manulorenzo.rickandmorty.domain.export.ExportResult
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.CharacterStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CsvCharacterExporterTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val exporter = CsvCharacterExporter(context)
    private val savedUris = mutableListOf<Uri>()
    private val fakeFile get() = File(context.cacheDir, "fake-download.csv")

    private val rick = Character(
        id = 1,
        name = "Rick Sanchez",
        status = CharacterStatus.ALIVE,
        species = "Human",
        originName = "Earth (C-137)",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episodeCount = 51,
    )

    @After
    fun tearDown() {
        savedUris.forEach { context.contentResolver.delete(it, null, null) }
        File(context.filesDir, "exports").deleteRecursively()
        fakeFile.delete()
    }

    @Test
    fun savedFileHoldsTheCsv() = runTest {
        val saved = exporter.export(rick) as ExportResult.Saved
        val uri = Uri.parse(saved.uri).also { savedUris += it }

        val text = context.contentResolver.openInputStream(uri)!!.use {
            it.readBytes().decodeToString()
        }
        assertEquals(CharacterCsv.format(listOf(rick)), text)
    }

    @Test
    fun appStorageFileHoldsTheCsv() = runTest {
        // The Android 8 and 9 path: the file stays in the app and goes out through the FileProvider.
        val saved = CsvCharacterExporter(
            context,
            useDownloads = false,
        ).export(rick) as ExportResult.Saved
        val uri = Uri.parse(saved.uri)

        assertEquals("${context.packageName}.exports", uri.authority)
        assertEquals("Rick Sanchez.csv", saved.fileName)
        val text = context.contentResolver.openInputStream(uri)!!.use {
            it.readBytes().decodeToString()
        }
        assertEquals(CharacterCsv.format(listOf(rick)), text)
    }

    @Test
    fun secondExportKeepsTheFirstFile() = runTest {
        val first = exporter.export(rick) as ExportResult.Saved
        val second = exporter.export(rick) as ExportResult.Saved
        savedUris += Uri.parse(first.uri)
        savedUris += Uri.parse(second.uri)

        assertNotEquals(first.uri, second.uri)
        // Android picked "Rick Sanchez (1).csv" or similar.
        assertNotEquals(first.fileName, second.fileName)
    }

    @Test
    fun failedWriteReturnsFailed() = runTest {
        // A plain file where the exports folder should be, so the folder can't be made and the write fails.
        val exports = File(context.filesDir, "exports")
        exports.deleteRecursively()
        exports.writeText("not a folder")

        val result = CsvCharacterExporter(context, useDownloads = false).export(rick)

        assertEquals(ExportResult.Failed, result)
    }

    @Test
    fun downloadsErrorOtherThanIoReturnsFailedAndRemovesThePendingFile() = runTest {
        val downloads = FakeDownloads(fakeFile, failPublish = true)

        val result = exporterWith(downloads).export(rick)

        assertEquals(ExportResult.Failed, result)
        assertEquals(listOf(FakeDownloads.ROW), downloads.deleted)
    }

    @Test
    fun failedCleanupDoesNotHideTheFirstError() = runTest {
        // The publish fails, then removing the pending file fails too: the publish error still decides the result.
        val downloads = FakeDownloads(fakeFile, failPublish = true, failDelete = true)

        val result = exporterWith(downloads).export(rick)

        assertEquals(ExportResult.Failed, result)
        assertEquals(listOf(FakeDownloads.ROW), downloads.deleted)
    }

    @Test
    fun failedNameLookupStillReturnsSavedWithTheRequestedName() = runTest {
        val downloads = FakeDownloads(fakeFile, failNameLookup = true)

        val result = exporterWith(downloads).export(rick)

        assertEquals(ExportResult.Saved(FakeDownloads.ROW.toString(), "Rick Sanchez.csv"), result)
        assertEquals(emptyList<Uri>(), downloads.deleted)
    }

    private fun exporterWith(downloads: FakeDownloads): CsvCharacterExporter {
        downloads.attachInfo(context, ProviderInfo().apply { authority = MediaStore.AUTHORITY })
        val resolver = MockContentResolver().apply { addProvider(MediaStore.AUTHORITY, downloads) }
        val fakeContext = object : ContextWrapper(context) {
            override fun getContentResolver() = resolver
        }
        return CsvCharacterExporter(fakeContext, useDownloads = true)
    }

    /** Takes the file, and throws a non-IO error, as MediaStore may, at the step a test picks. */
    private class FakeDownloads(
        private val file: File,
        private val failPublish: Boolean = false,
        private val failNameLookup: Boolean = false,
        private val failDelete: Boolean = false,
    ) : ContentProvider() {
        val deleted = mutableListOf<Uri>()

        override fun onCreate() = true

        override fun insert(uri: Uri, values: ContentValues?): Uri = ROW

        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor =
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode(mode))

        override fun update(
            uri: Uri,
            values: ContentValues?,
            selection: String?,
            args: Array<String>?,
        ): Int = if (failPublish) throw IllegalStateException("MediaStore is unavailable") else 1

        override fun delete(uri: Uri, selection: String?, args: Array<String>?): Int {
            deleted += uri
            if (failDelete) throw UnsupportedOperationException("Can't delete $uri")
            return 1
        }

        override fun query(
            uri: Uri,
            projection: Array<String>?,
            selection: String?,
            args: Array<String>?,
            sortOrder: String?,
        ): Cursor? =
            if (failNameLookup) throw IllegalStateException("MediaStore is unavailable") else null

        override fun getType(uri: Uri): String? = null

        companion object {
            val ROW: Uri = Uri.parse("content://media/external/downloads/1")
        }
    }
}
