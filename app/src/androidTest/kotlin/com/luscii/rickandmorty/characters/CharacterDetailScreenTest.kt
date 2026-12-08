package com.luscii.rickandmorty.characters

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.luscii.rickandmorty.domain.export.ExportResult
import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.ui.theme.RickAndMortyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CharacterDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<CharacterDetailAction>()
    private var backPresses = 0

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
                exportResult = ExportResult.Saved("content://media/1", "Rick Sanchez.csv"),
            ),
        )

        composeRule.onNodeWithText("Rick Sanchez saved as CSV").assertIsDisplayed()
        composeRule.onNodeWithText("Open").assertIsDisplayed()
        composeRule.onNodeWithText("Share").assertIsDisplayed()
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

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun whileLoadingThereIsNothingToExport() {
        show(CharacterDetailUiState())

        // The spinner only appears after a short delay, so fast loads don't flash it.
        composeRule.waitUntilExactlyOneExists(hasContentDescription("Loading character"))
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

    private companion object {
        val rick =
            Character(1, "Rick Sanchez", CharacterStatus.ALIVE, "Human", "Earth (C-137)", "", 51)
    }
}
