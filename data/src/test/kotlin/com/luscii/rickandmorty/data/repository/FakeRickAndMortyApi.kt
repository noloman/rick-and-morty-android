package com.luscii.rickandmorty.data.repository

import com.luscii.rickandmorty.data.network.CharacterDto
import com.luscii.rickandmorty.data.network.EpisodePageDto
import com.luscii.rickandmorty.data.network.RickAndMortyApi

internal class FakeRickAndMortyApi : RickAndMortyApi {
    var episodes: suspend (page: Int) -> EpisodePageDto = { error("No episodes") }
    var character: (id: Int) -> CharacterDto = { error("No character") }

    override suspend fun getEpisodes(page: Int) = episodes(page)

    override suspend fun getCharacter(id: Int) = character(id)
}
