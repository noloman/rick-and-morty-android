package me.manulorenzo.rickandmorty.episodes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.ui.theme.RickAndMortyTheme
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
    fun aRefreshUnderAMinuteAgoSaysJustNow() {
        show(EpisodeListUiState(listOf(pilot), refreshedAgo = RefreshedAgo.JustNow))

        composeRule.onNodeWithText("Updated just now").assertIsDisplayed()
    }

    @Test
    fun aRefreshHoursAgoSaysHowManyHours() {
        show(EpisodeListUiState(listOf(pilot), refreshedAgo = RefreshedAgo.Hours(3)))

        composeRule.onNodeWithText("Updated 3 hours ago").assertIsDisplayed()
    }

    @Test
    fun aRefreshOneDayAgoSaysOneDay() {
        show(EpisodeListUiState(listOf(pilot), refreshedAgo = RefreshedAgo.Days(1)))

        composeRule.onNodeWithText("Updated 1 day ago").assertIsDisplayed()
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
    fun anErrorKeepsTheStoredEpisodesAndRetryInTheBottomBarRefreshes() {
        show(EpisodeListUiState(listOf(pilot), error = RefreshError.Network))

        composeRule.onNodeWithText("Pilot").assertIsDisplayed()
        composeRule.onNodeWithText("Can't reach the server. Check your connection and try again.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(listOf(EpisodeListAction.Refresh), actions)
    }

    @Test
    fun noEpisodesAndNoErrorSaysThereAreNone() {
        show(EpisodeListUiState())

        composeRule.onNodeWithText("No episodes found").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Refresh episodes").assertDoesNotExist()
    }

    @Test
    fun theFirstLoadShowsASpinnerAfter300Milliseconds() {
        composeRule.mainClock.autoAdvance = false
        show(EpisodeListUiState(isLoading = true))

        // The spinner only appears after 300 ms, so fast loads don't flash it.
        composeRule.mainClock.advanceTimeBy(250)
        composeRule.onNodeWithContentDescription("Loading episodes").assertDoesNotExist()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithContentDescription("Loading episodes").assertIsDisplayed()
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
