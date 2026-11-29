package com.arkivanov.essenty.statekeeper

import androidx.savedstate.read
import androidx.savedstate.savedState
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SavedStateExtTest {

    @Test
    fun getSerializable_returns_same_value_after_putSerializable_without_serialization() {
        val value = Value(value = "123")
        val bundle = savedState { putSerializable(key = "key", value = value, strategy = Value.serializer()) }
        val newValue = bundle.read { getSerializableOrNull(key = "key", strategy = Value.serializer()) }

        assertEquals(value, newValue)
    }

    @Test
    fun getSerializable_returns_same_value_after_putSerializable_with_serialization() {
        val value = Value(value = "123")
        val bundle = savedState { putSerializable(key = "key", value = value, strategy = Value.serializer()) }
        val newValue = bundle.serializeAndDeserialize().read { getSerializableOrNull(key = "key", strategy = Value.serializer()) }

        assertEquals(value, newValue)
    }

    @Test
    fun getSerializable_returns_null_value_after_putSerializable_null_without_serialization() {
        val bundle = savedState { putSerializable(key = "key", value = null, strategy = Value.serializer()) }
        val newValue = bundle.read { getSerializableOrNull(key = "key", strategy = Value.serializer()) }

        assertNull(newValue)
    }

    @Test
    fun getSerializable_returns_null_value_after_putSerializable_null_with_serialization() {
        val bundle = savedState { putSerializable(key = "key", value = null, strategy = Value.serializer()) }
        val newValue = bundle.serializeAndDeserialize().read { getSerializableOrNull(key = "key", strategy = Value.serializer()) }

        assertNull(newValue)
    }

    @Serializable
    data class Value(val value: String)
}
