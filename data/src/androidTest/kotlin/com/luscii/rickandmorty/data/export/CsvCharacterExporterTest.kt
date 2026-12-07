package com.luscii.rickandmorty.data.export

import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.luscii.rickandmorty.domain.export.CharacterCsv
import com.luscii.rickandmorty.domain.export.ExportResult
import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CsvCharacterExporterTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val exporter = CsvCharacterExporter(context)
    private val savedUris = mutableListOf<Uri>()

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
}
