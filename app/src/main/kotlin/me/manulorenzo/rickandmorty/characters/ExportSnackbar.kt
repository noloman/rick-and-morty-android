package me.manulorenzo.rickandmorty.characters

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.manulorenzo.rickandmorty.R
import me.manulorenzo.rickandmorty.domain.export.CharacterCsv

/** Shows "<name> saved as CSV" with Open and Share, and waits until it is gone. */
internal suspend fun SnackbarHostState.showExported(message: String, uri: Uri, fileName: String) {
    showSnackbar(ExportedSnackbar(message, uri, fileName))
}

/** A snackbar has room for one action, so the export one draws its own Open and Share buttons. */
@Composable
internal fun ExportSnackbarHost(hostState: SnackbarHostState) {
    val context = LocalContext.current
    SnackbarHost(hostState) { data ->
        val visuals = data.visuals
        if (visuals is ExportedSnackbar) {
            Snackbar(
                modifier = Modifier.padding(12.dp),
                action = {
                    Row {
                        TextButton(
                            onClick = {
                                data.dismiss()
                                context.openExport(visuals.uri)
                            },
                        ) {
                            Text(stringResource(R.string.export_open))
                        }
                        TextButton(
                            onClick = {
                                data.dismiss()
                                context.shareExport(visuals.uri, visuals.fileName)
                            },
                        ) {
                            Text(stringResource(R.string.export_share))
                        }
                    }
                },
            ) { Text(visuals.message) }
        } else {
            Snackbar(data)
        }
    }
}

private class ExportedSnackbar(override val message: String, val uri: Uri, val fileName: String) :
    SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction = false
    override val duration = SnackbarDuration.Long
}

// Choosers, so a phone without a CSV app shows "No apps can perform this action" instead of crashing.
private fun Context.openExport(uri: Uri) {
    val view = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, CharacterCsv.MIME_TYPE)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    startActivity(Intent.createChooser(view, null))
}

// The name goes along because some apps show a MediaStore file by its number ("1000000023") otherwise.
private fun Context.shareExport(uri: Uri, fileName: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType(CharacterCsv.MIME_TYPE)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_TITLE, fileName)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newUri(contentResolver, fileName, uri)
    startActivity(Intent.createChooser(send, null))
}
