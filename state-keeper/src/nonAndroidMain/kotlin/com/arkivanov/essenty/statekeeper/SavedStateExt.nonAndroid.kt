package com.arkivanov.essenty.statekeeper

import androidx.savedstate.SavedStateReader
import androidx.savedstate.SavedStateWriter
import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

/**
 * Inserts the provided `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] value
 * into this [Bundle], replacing any existing value for the given [key].
 *
 * Unlike [encodeToSavedState][androidx.savedstate.serialization.encodeToSavedState],
 * this function doesn't immediately encode the provided [value] on Android. The value is
 * placed in the [Bundle] as a lazy [Parcelable] and only encoded on demand.
 *
 * On all other platforms, the value is encoded immediately because the [SavedState][androidx.savedstate.SavedState] API
 * doesn't support laziness.
 */
actual fun <T : Any> SavedStateWriter.putSerializable(key: String, value: T?, strategy: SerializationStrategy<T>) {
    if (value == null) {
        putNull(key = key)
    } else {
        putSavedState(
            key = key,
            value = encodeToSavedState(serializer = strategy, value = value)
        )
    }
}

/**
 * Returns a `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] associated with
 * the given [key], or `null` if no mapping exists for the given [key] or `null` is explicitly
 * associated with the [key].
 */
actual fun <T : Any> SavedStateReader.getSerializableOrNull(key: String, strategy: DeserializationStrategy<T>): T? =
    getSavedStateOrNull(key = key)?.let {
        decodeFromSavedState(deserializer = strategy, savedState = it)
    }
