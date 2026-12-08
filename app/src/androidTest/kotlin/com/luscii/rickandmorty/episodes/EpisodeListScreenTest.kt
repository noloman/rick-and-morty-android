package com.luscii.rickandmorty.episodes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.ui.theme.RickAndMortyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EpisodeListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<EpisodeListAction>()
    private val clickedEpisodes = mutableListOf<Int>()

    @Test
    fun eachEpisodeShowsItsNameAirDateAndCode() {
        show(EpisodeListUiState(listOf(pilot, lawnmowerDog)))

        composeRule.onNodeWithText("Pilot").assertIsDisplayed()
        composeRule.onNodeWithText("02/12/2013").assertIsDisplayed()
        composeRule.onNodeWithText("S01E01").assertIsDisplayed()
        composeRule.onNodeWithText("Lawnmower Dog").assertIsDisplayed()
        composeRule.onNodeWithText("09/12/2013").assertIsDisplayed()
        composeRule.onNodeWithText("S01E02").assertIsDisplayed()
    }

    @Test
    fun theEndOfTheListSaysSoAfterTheLastEpisode() {
        val episodes = (1..30).map {
            EpisodeItem(it, "Episode $it", "02/12/2013", "S01E%02d".format(it))
        }
        show(EpisodeListUiState(episodes))

        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasText("That's all 30 episodes"))
        composeRule.onNodeWithText("That's all 30 episodes").assertIsDisplayed()
    }

    @Test
    fun theListSaysWhenItWasLastUpdated() {
        show(EpisodeListUiState(listOf(pilot), refreshedAgo = RefreshedAgo.Minutes(5)))

        composeRule.onNodeWithText("Updated 5 minutes ago").assertIsDisplayed()
    }

    @Test
    fun theRefreshButtonAsksForARefresh() {
        show(EpisodeListUiState(listOf(pilot)))

        composeRule.onNodeWithContentDescription("Refresh episodes").performClick()

        assertEquals(listOf(EpisodeListAction.Refresh), actions)
    }

    @Test
    fun anErrorWithNoEpisodesShowsTheMessageAndRetryAsksForARefresh() {
        show(EpisodeListUiState(error = RefreshError.Network))

        composeRule.onNodeWithText("Can't reach the server. Check your connection and try again.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(listOf(EpisodeListAction.Refresh), actions)
    }

    @Test
    fun tappingAnEpisodeOpensItById() {
        show(EpisodeListUiState(listOf(pilot, lawnmowerDog)))

        composeRule.onNodeWithText("Lawnmower Dog").performClick()

        assertEquals(listOf(2), clickedEpisodes)
    }

    private fun show(uiState: EpisodeListUiState) {
        composeRule.setContent {
            RickAndMortyTheme {
                EpisodeListScreen(
                    uiState = uiState,
                    onAction = { actions += it },
                    onEpisodeClick = { clickedEpisodes += it },
                )
            }
        }
    }

    private companion object {
        val pilot = EpisodeItem(1, "Pilot", "02/12/2013", "S01E01")
        val lawnmowerDog = EpisodeItem(2, "Lawnmower Dog", "09/12/2013", "S01E02")
    }
}
