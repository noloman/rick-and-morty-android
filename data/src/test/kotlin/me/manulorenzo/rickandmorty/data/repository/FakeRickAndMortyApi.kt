package me.manulorenzo.rickandmorty.data.repository

import me.manulorenzo.rickandmorty.data.network.CharacterDto
import me.manulorenzo.rickandmorty.data.network.EpisodePageDto
import me.manulorenzo.rickandmorty.data.network.RickAndMortyApi

internal class FakeRickAndMortyApi : RickAndMortyApi {
    var episodes: suspend (page: Int) -> EpisodePageDto = { error("No episodes") }
    var character: (id: Int) -> CharacterDto = { error("No character") }

    override suspend fun getEpisodes(page: Int) = episodes(page)

    override suspend fun getCharacter(id: Int) = character(id)
}
