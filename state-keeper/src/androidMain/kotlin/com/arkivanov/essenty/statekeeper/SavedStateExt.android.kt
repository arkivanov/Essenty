package com.arkivanov.essenty.statekeeper

import android.os.Bundle
import android.os.Parcel
import android.os.Parcelable
import androidx.savedstate.SavedStateReader
import androidx.savedstate.SavedStateWriter
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

/**
 * Inserts the provided `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] value
 * into this [Bundle], replacing any existing value for the given [key].
 *
 * Unlike [encodeToSavedState][androidx.savedstate.serialization.encodeToSavedState],
 * this function doesn't immediately encode the provided [value] on Android. The value is
 * placed in the [Bundle] as a lazy [Parcelable] and only encoded on demand.
 */
actual fun <T : Any> SavedStateWriter.putSerializable(key: String, value: T?, strategy: SerializationStrategy<T>) {
    putParcelable(key, ValueHolder(value = value, bytes = lazy { value?.serialize(strategy) }))
}

/**
 * Returns a `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] associated with
 * the given [key], or `null` if no mapping exists for the given [key] or `null` is explicitly
 * associated with the [key].
 */
actual fun <T : Any> SavedStateReader.getSerializableOrNull(key: String, strategy: DeserializationStrategy<T>): T? =
    getParcelableOrNull<ValueHolder<T>>(key)?.let { holder ->
        holder.value ?: holder.bytes.value?.deserialize(strategy)
    }

private class ValueHolder<out T : Any>(
    val value: T?,
    val bytes: Lazy<ByteArray?>,
) : Parcelable {
    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeByteArray(bytes.value)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<ValueHolder<Any>> {
        override fun createFromParcel(parcel: Parcel): ValueHolder<Any> =
            ValueHolder(value = null, bytes = lazyOf(parcel.createByteArray()))

        override fun newArray(size: Int): Array<ValueHolder<Any>?> =
            arrayOfNulls(size)
    }
}
