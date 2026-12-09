package me.manulorenzo.rickandmorty.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

private val SpinnerDelay = 300.milliseconds

/**
 * Shows the spinner only after a short delay, so stored data that arrives a moment later
 * replaces an empty screen instead of a spinner that flashes for one frame. Previews show it at once.
 */
@Composable
fun Loading(description: String, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    val inPreview = LocalInspectionMode.current
    LaunchedEffect(Unit) {
        delay(SpinnerDelay)
        visible = true
    }
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (visible || inPreview) {
            CircularProgressIndicator(Modifier.semantics { contentDescription = description })
        }
    }
}
