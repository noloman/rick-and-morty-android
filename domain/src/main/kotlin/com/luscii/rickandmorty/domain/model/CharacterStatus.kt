package com.luscii.rickandmorty.domain.model

enum class CharacterStatus {
    ALIVE,
    DEAD,
    UNKNOWN,
    ;

    companion object {
        /** Anything other than "alive" or "dead", in any case, is [UNKNOWN]. */
        fun from(value: String): CharacterStatus =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: UNKNOWN
    }
}
