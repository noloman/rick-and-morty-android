package me.manulorenzo.rickandmorty.episodes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.manulorenzo.rickandmorty.ui.theme.RickAndMortyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EpisodeDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clickedCharacters = mutableListOf<Int>()
    private var backPresses = 0

    @Test
    fun theEpisodeShowsItsCodeNameAirDateAndCharacters() {
        show(EpisodeDetailUiState(pilot, listOf(1, 35)))

        composeRule.onNodeWithText("S01E01").assertIsDisplayed()
        composeRule.onNodeWithText("Pilot").assertIsDisplayed()
        composeRule.onNodeWithText("02/12/2013").assertIsDisplayed()
        composeRule.onNodeWithText("Character 1").assertIsDisplayed()
        composeRule.onNodeWithText("Character 35").assertIsDisplayed()
    }

    @Test
    fun tappingACharacterOpensItById() {
        show(EpisodeDetailUiState(pilot, listOf(1, 35)))

        composeRule.onNodeWithText("Character 35").performClick()

        assertEquals(listOf(35), clickedCharacters)
    }

    @Test
    fun anEpisodeWithNoCharactersSaysSo() {
        show(EpisodeDetailUiState(pilot))

        composeRule.onNodeWithText("No characters listed for this episode.").assertIsDisplayed()
    }

    @Test
    fun anUnknownAirDateSaysSo() {
        show(EpisodeDetailUiState(pilot.copy(airDate = null)))

        composeRule.onNodeWithText("Air date unknown").assertIsDisplayed()
    }

    @Test
    fun aMissingEpisodeSaysItWasNotFound() {
        show(EpisodeDetailUiState())

        composeRule.onNodeWithText("Episode not found").assertIsDisplayed()
    }

    @Test
    fun theBackButtonGoesBack() {
        show(EpisodeDetailUiState(pilot))

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backPresses)
    }

    private fun show(uiState: EpisodeDetailUiState) {
        composeRule.setContent {
            RickAndMortyTheme {
                EpisodeDetailScreen(
                    uiState = uiState,
                    onCharacterClick = { clickedCharacters += it },
                    onBack = { backPresses++ },
                )
            }
        }
    }

    private companion object {
        val pilot = EpisodeItem(1, "Pilot", "02/12/2013", "S01E01")
    }
}
