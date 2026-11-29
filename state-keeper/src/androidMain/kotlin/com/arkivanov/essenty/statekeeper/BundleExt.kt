package com.arkivanov.essenty.statekeeper

import android.os.Bundle
import androidx.savedstate.read
import androidx.savedstate.write
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

/**
 * Inserts the provided `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] value
 * into this [Bundle], replacing any existing value for the given [key].
 */
fun <T : Any> Bundle.putSerializable(key: String, value: T?, strategy: SerializationStrategy<T>) {
    write { putSerializable(key = key, value = value, strategy = strategy) }
}

/**
 * Returns a `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] associated with
 * the given [key], or `null` if no mapping exists for the given [key] or `null` is explicitly
 * associated with the [key].
 */
fun <T : Any> Bundle.getSerializable(key: String, strategy: DeserializationStrategy<T>): T? =
    read { getSerializableOrNull(key = key, strategy = strategy) }

/**
 * Inserts the provided [SerializableContainer] into this [Bundle],
 * replacing any existing value for the given [key].
 */
fun Bundle.putSerializableContainer(key: String, value: SerializableContainer?) {
    putSerializable(key = key, value = value, strategy = SerializableContainer.serializer())
}

/**
 * Returns a [SerializableContainer] associated with the given [key],
 * or `null` if no mapping exists for the given [key] or `null`
 * is explicitly associated with the [key].
 */
fun Bundle.getSerializableContainer(key: String): SerializableContainer? =
    getSerializable(key = key, strategy = SerializableContainer.serializer())
