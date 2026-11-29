package com.arkivanov.essenty.statekeeper

import android.os.Bundle
import kotlinx.serialization.Serializable
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class BundleExtTest {

    @Test
    fun getSerializable_returns_same_value_after_putSerializable_without_serialization() {
        val value = Value(value = "123")
        val bundle = Bundle()
        bundle.putSerializable(key = "key", value = value, strategy = Value.serializer())
        val newValue = bundle.getSerializable(key = "key", strategy = Value.serializer())

        assertEquals(value, newValue)
    }

    @Test
    fun getSerializable_returns_same_value_after_putSerializable_with_serialization() {
        val value = Value(value = "123")
        val bundle = Bundle()
        bundle.putSerializable(key = "key", value = value, strategy = Value.serializer())
        val newValue = bundle.parcelize().deparcelize().getSerializable(key = "key", strategy = Value.serializer())

        assertEquals(value, newValue)
    }

    @Test
    fun getSerializable_returns_same_value_after_putSerializable_with_double_serialization() {
        val value = Value(value = "123")
        val bundle = Bundle()
        bundle.putSerializable(key = "key", value = value, strategy = Value.serializer())
        bundle.putInt("int", 123)
        val newBundle = bundle.parcelize().deparcelize()
        newBundle.getInt("int") // Force partial deserialization of the Bundle
        val newValue = newBundle.parcelize().deparcelize().getSerializable(key = "key", strategy = Value.serializer())

        assertEquals(value, newValue)
    }

    @Test
    fun getSerializable_returns_null_value_after_putSerializable_null_without_serialization() {
        val bundle = Bundle()
        bundle.putSerializable(key = "key", value = null, strategy = Value.serializer())
        val newValue = bundle.getSerializable(key = "key", strategy = Value.serializer())

        assertNull(newValue)
    }

    @Test
    fun getSerializable_returns_null_value_after_putSerializable_null_with_serialization() {
        val bundle = Bundle()
        bundle.putSerializable(key = "key", value = null, strategy = Value.serializer())
        val newValue = bundle.parcelize().deparcelize().getSerializable(key = "key", strategy = Value.serializer())

        assertNull(newValue)
    }

    @Test
    fun getSerializable_returns_null_value_after_putSerializable_null_with_double_serialization() {
        val bundle = Bundle()
        bundle.putSerializable(key = "key", value = null, strategy = Value.serializer())
        bundle.putInt("int", 123)
        val newBundle = bundle.parcelize().deparcelize()
        newBundle.getInt("int") // Force partial deserialization of the Bundle
        val newValue = newBundle.parcelize().deparcelize().getSerializable(key = "key", strategy = Value.serializer())

        assertNull(newValue)
    }

    @Serializable
    data class Value(val value: String)
}
