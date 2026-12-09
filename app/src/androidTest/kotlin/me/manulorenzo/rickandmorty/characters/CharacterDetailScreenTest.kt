package me.manulorenzo.rickandmorty.characters

import android.app.Instrumentation
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.content.IntentCompat
import androidx.test.platform.app.InstrumentationRegistry
import me.manulorenzo.rickandmorty.domain.export.ExportResult
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.CharacterStatus
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.ui.theme.RickAndMortyTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CharacterDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<CharacterDetailAction>()
    private var backPresses = 0

    // Catches the chooser that Open and Share start, so no real chooser opens on the device.
    private val startedActivities = mutableListOf<Intent>()
    private val chooserCatcher =
        object : Instrumentation.ActivityMonitor() {
            override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? {
                if (intent.action != Intent.ACTION_CHOOSER) return null
                startedActivities += intent
                return Instrumentation.ActivityResult(0, null)
            }
        }

    @Before
    fun catchChoosers() {
        InstrumentationRegistry.getInstrumentation().addMonitor(chooserCatcher)
    }

    @After
    fun stopCatchingChoosers() {
        InstrumentationRegistry.getInstrumentation().removeMonitor(chooserCatcher)
    }

    @Test
    fun theCharacterShowsItsDetails() {
        show(CharacterDetailUiState(rick))

        composeRule.onNodeWithText("Rick Sanchez").assertIsDisplayed()
        composeRule.onNodeWithText("Alive").assertIsDisplayed()
        composeRule.onNodeWithText("Human").assertIsDisplayed()
        composeRule.onNodeWithText("Earth (C-137)").assertIsDisplayed()
        composeRule.onNodeWithText("51").assertIsDisplayed()
    }

    @Test
    fun aDeadCharacterSaysDead() {
        show(CharacterDetailUiState(rick.copy(status = CharacterStatus.DEAD)))

        composeRule.onNodeWithText("Dead").assertIsDisplayed()
    }

    @Test
    fun aCharacterWithAnUnknownStatusSaysUnknown() {
        show(CharacterDetailUiState(rick.copy(status = CharacterStatus.UNKNOWN)))

        composeRule.onNodeWithText("Unknown").assertIsDisplayed()
    }

    @Test
    fun theExportButtonAsksForAnExport() {
        show(CharacterDetailUiState(rick))

        composeRule.onNodeWithContentDescription("Export to CSV").performClick()

        assertEquals(listOf(CharacterDetailAction.Export), actions)
    }

    @Test
    fun aSavedExportOffersToOpenOrShareIt() {
        show(
            CharacterDetailUiState(
                rick,
                exportResult = saved,
            ),
        )

        composeRule.onNodeWithText("Rick Sanchez saved as CSV").assertIsDisplayed()
        composeRule.onNodeWithText("Open").assertIsDisplayed()
        composeRule.onNodeWithText("Share").assertIsDisplayed()
    }

    @Test
    fun openShowsTheFileInAnotherAppAndClosesTheMessage() {
        show(CharacterDetailUiState(rick, exportResult = saved))

        composeRule.onNodeWithText("Open").performClick()

        val view = startedActivities.single().chosenIntent()
        assertEquals(Intent.ACTION_VIEW, view.action)
        assertEquals(Uri.parse(saved.uri), view.data)
        assertMessageClosedAndReported("Rick Sanchez saved as CSV")
    }

    @Test
    fun shareSendsTheFileWithItsNameAndClosesTheMessage() {
        show(CharacterDetailUiState(rick, exportResult = saved))

        composeRule.onNodeWithText("Share").performClick()

        val send = startedActivities.single().chosenIntent()
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals(Uri.parse(saved.uri), send.streamUri())
        assertEquals(saved.fileName, send.getStringExtra(Intent.EXTRA_TITLE))
        assertMessageClosedAndReported("Rick Sanchez saved as CSV")
    }

    @Test
    fun aFailedExportSaysSo() {
        show(CharacterDetailUiState(rick, exportResult = ExportResult.Failed))

        composeRule
            .onNodeWithText(
                "Couldn't save the CSV. Check that there is free space and try again.",
            ).assertIsDisplayed()
    }

    @Test
    fun theExportMessageIsReportedShownOnlyOnceItHasGone() {
        show(CharacterDetailUiState(rick, exportResult = ExportResult.Failed))

        composeRule.mainClock.advanceTimeBy(1_000)
        assertTrue(actions.isEmpty())

        // A short snackbar is gone after four seconds.
        composeRule.mainClock.advanceTimeBy(4_000)
        assertMessageClosedAndReported(
            "Couldn't save the CSV. Check that there is free space and try again.",
        )
    }

    @Test
    fun anErrorWithNoCharacterOffersARetry() {
        show(CharacterDetailUiState(error = RefreshError.Network))

        composeRule
            .onNodeWithText("Can't reach the server. Check your connection and try again.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(listOf(CharacterDetailAction.Refresh), actions)
    }

    @Test
    fun anErrorKeepsTheStoredCharacterOnScreen() {
        show(CharacterDetailUiState(rick, error = RefreshError.Network))

        composeRule
            .onNodeWithText("Can't reach the server. Check your connection and try again.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Rick Sanchez").assertIsDisplayed()
    }

    @Test
    fun theRetryAboveAStoredCharacterRefreshes() {
        show(CharacterDetailUiState(rick, error = RefreshError.Network))

        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(listOf(CharacterDetailAction.Refresh), actions)
    }

    @Test
    fun aCharacterGoneFromTheServerOffersNoRetry() {
        show(CharacterDetailUiState(error = RefreshError.NotFound))

        composeRule.onNodeWithText("This no longer exists on the server.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun whileLoadingThereIsNothingToExport() {
        composeRule.mainClock.autoAdvance = false
        show(CharacterDetailUiState())

        // The spinner only appears after 300 ms, so fast loads don't flash it.
        composeRule.mainClock.advanceTimeBy(250)
        composeRule.onNodeWithContentDescription("Loading character").assertDoesNotExist()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithContentDescription("Loading character").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Export to CSV").assertDoesNotExist()
    }

    @Test
    fun theBackButtonGoesBack() {
        show(CharacterDetailUiState(rick))

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backPresses)
    }

    private fun show(uiState: CharacterDetailUiState) {
        composeRule.setContent {
            RickAndMortyTheme {
                CharacterDetailScreen(
                    uiState = uiState,
                    onAction = { actions += it },
                    onBack = { backPresses++ },
                )
            }
        }
    }

    private fun assertMessageClosedAndReported(message: String) {
        composeRule.onNodeWithText(message).assertDoesNotExist()
        assertEquals(listOf(CharacterDetailAction.ExportResultShown), actions)
    }

    private fun Intent.chosenIntent(): Intent = requireNotNull(
        IntentCompat.getParcelableExtra(this, Intent.EXTRA_INTENT, Intent::class.java),
    )

    private fun Intent.streamUri(): Uri? =
        IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)

    private companion object {
        val rick =
            Character(1, "Rick Sanchez", CharacterStatus.ALIVE, "Human", "Earth (C-137)", "", 51)
        val saved = ExportResult.Saved("content://media/1", "Rick Sanchez.csv")
    }
}
