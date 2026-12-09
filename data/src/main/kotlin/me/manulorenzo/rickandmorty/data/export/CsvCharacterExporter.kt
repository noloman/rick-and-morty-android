package me.manulorenzo.rickandmorty.data.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.manulorenzo.rickandmorty.domain.export.CharacterCsv
import me.manulorenzo.rickandmorty.domain.export.CharacterExporter
import me.manulorenzo.rickandmorty.domain.export.ExportResult
import me.manulorenzo.rickandmorty.domain.model.Character

/**
 * Android 10 and later: the Downloads collection, which needs no permission and shows in the Files app.
 * Android 8 and 9 would need a storage permission for that, so the file stays in app storage and is shared
 * through a FileProvider instead.
 */
internal class CsvCharacterExporter(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    // A parameter, so a test on a new phone can still run the Android 8 and 9 path.
    private val useDownloads: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
) : CharacterExporter {

    override suspend fun export(character: Character): ExportResult = withContext(ioDispatcher) {
        val fileName = CharacterCsv.fileName(character)
        val bytes = CharacterCsv.format(listOf(character)).toByteArray(Charsets.UTF_8)
        try {
            // useDownloads already says this, but lint only trusts an SDK check it can see here.
            val uri = if (useDownloads && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveToDownloads(fileName, bytes)
            } else {
                saveToAppStorage(fileName, bytes)
            }
            // Downloads renames a second copy to "Rick Sanchez (1).csv", so ask for the name it really got.
            ExportResult.Saved(uri.toString(), displayName(uri) ?: fileName)
        } catch (e: CancellationException) {
            // A cancellation is an IllegalStateException too, so it has to go out before the catches below.
            throw e
        } catch (_: IOException) {
            ExportResult.Failed
        } catch (_: SecurityException) {
            ExportResult.Failed
        } catch (_: IllegalArgumentException) {
            ExportResult.Failed
        } catch (_: IllegalStateException) {
            ExportResult.Failed
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveToDownloads(fileName: String, bytes: ByteArray): Uri {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, CharacterCsv.MIME_TYPE)
            put(MediaStore.Downloads.IS_PENDING, 1) // Hidden from other apps until it's complete.
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Downloads refused the file")
        try {
            val stream = resolver.openOutputStream(uri) ?: throw IOException("No stream for $uri")
            stream.use { it.write(bytes) }
            val updated = resolver.update(
                uri,
                ContentValues().apply {
                    put(MediaStore.Downloads.IS_PENDING, 0)
                },
                null,
                null,
            )
            if (updated == 0) throw IOException("Downloads didn't make $uri visible")
        } catch (e: Exception) {
            // Whatever went wrong, don't leave a hidden, half-made file behind. If that cleanup fails too, the
            // first error is still the one that comes out, with the cleanup failure attached to it.
            try {
                resolver.delete(uri, null, null)
            } catch (cleanup: Exception) {
                e.addSuppressed(cleanup)
            }
            throw e
        }
        return uri
    }

    private fun saveToAppStorage(fileName: String, bytes: ByteArray): Uri {
        val file = File(context.filesDir, "exports/$fileName")
        file.parentFile?.mkdirs()
        file.writeBytes(bytes)
        return FileProvider.getUriForFile(context, "${context.packageName}.exports", file)
    }

    // The file is already saved, so a failed lookup only costs the exact name: null, and the caller falls back.
    private fun displayName(uri: Uri): String? = try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }?.takeIf { it.isNotBlank() }
    } catch (e: CancellationException) {
        throw e
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IllegalStateException) {
        null
    }
}
