package me.manulorenzo.rickandmorty.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakePreferences : DataStore<Preferences> {
    var updateError: Exception? = null

    override val data = MutableStateFlow(emptyPreferences())

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
        updateError?.let { throw it }
        return transform(data.value).also { data.value = it }
    }
}
