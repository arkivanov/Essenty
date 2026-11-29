package com.arkivanov.essenty.statekeeper

import androidx.savedstate.SavedStateReader
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.SavedStateWriter
import androidx.savedstate.read
import androidx.savedstate.savedState
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

/**
 * Inserts the provided `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] value
 * into this [SavedStateWriter], replacing any existing value for the given [key].
 *
 * Unlike [encodeToSavedState][androidx.savedstate.serialization.encodeToSavedState],
 * this function doesn't immediately encode the provided [value] on Android. The value is
 * placed in the `Bundle` as a lazy `Parcelable` and only encoded on demand.
 *
 * On all other platforms, the value is encoded immediately because the [SavedState][androidx.savedstate.SavedState] API
 * doesn't support laziness.
 */
expect fun <T : Any> SavedStateWriter.putSerializable(key: String, value: T?, strategy: SerializationStrategy<T>)

/**
 * Returns a `kotlinx-serialization` [Serializable][kotlinx.serialization.Serializable] associated with
 * the given [key], or `null` if no mapping exists for the given [key] or `null` is explicitly
 * associated with the [key].
 */
expect fun <T : Any> SavedStateReader.getSerializableOrNull(key: String, strategy: DeserializationStrategy<T>): T?

/**
 * Inserts the provided [SerializableContainer] into this [SavedStateWriter],
 * replacing any existing value for the given [key].
 *
 * Unlike [encodeToSavedState][androidx.savedstate.serialization.encodeToSavedState],
 * this function doesn't immediately encode the provided [SerializableContainer] on Android.
 * The value is placed in the `Bundle` as a lazy `Parcelable` and only encoded on demand.
 *
 * On all other platforms, the value is encoded immediately because the [SavedState][androidx.savedstate.SavedState] API
 * doesn't support laziness.
 */
fun SavedStateWriter.putSerializableContainer(key: String, value: SerializableContainer?) {
    putSerializable(key = key, value = value, strategy = SerializableContainer.serializer())
}

/**
 * Returns a [SerializableContainer] associated with the given [key],
 * or `null` if no mapping exists for the given [key] or `null`
 * is explicitly associated with the [key].
 */
fun SavedStateReader.getSerializableContainerNull(key: String): SerializableContainer? =
    getSerializableOrNull(key = key, strategy = SerializableContainer.serializer())

/**
 * Creates a new instance of [StateKeeper] and attaches it to the provided AndroidX [SavedStateRegistry].
 *
 * @param savedStateRegistry a [SavedStateRegistry] to attach the returned [StateKeeper] to.
 * @param discardSavedState a flag indicating whether any previously saved state should be discarded or not,
 * default value is `false`.
 * @param isSavingAllowed called before saving the state.
 * When `true` then the state will be saved, otherwise it won't. Default value is `true`.
 */
fun StateKeeper(
    savedStateRegistry: SavedStateRegistry,
    discardSavedState: Boolean = false,
    isSavingAllowed: () -> Boolean = { true },
): StateKeeper =
    StateKeeper(
        savedStateRegistry = savedStateRegistry,
        key = KEY_STATE,
        discardSavedState = discardSavedState,
        isSavingAllowed = isSavingAllowed,
    )

/**
 * Creates a new instance of [StateKeeper] and attaches it to the provided AndroidX [SavedStateRegistry].
 *
 * @param savedStateRegistry a [SavedStateRegistry] to attach the returned [StateKeeper] to.
 * @param key a key to access the provided [SavedStateRegistry], to be used by the returned [StateKeeper].
 * @param discardSavedState a flag indicating whether any previously saved state should be discarded or not,
 * default value is `false`.
 * @param isSavingAllowed called before saving the state.
 * When `true` then the state will be saved, otherwise it won't. Default value is `true`.
 */
fun StateKeeper(
    savedStateRegistry: SavedStateRegistry,
    key: String,
    discardSavedState: Boolean = false,
    isSavingAllowed: () -> Boolean = { true },
): StateKeeper {
    val dispatcher =
        StateKeeperDispatcher(
            savedState = savedStateRegistry
                .consumeRestoredStateForKey(key = key)
                ?.read { getSerializableContainerNull(key = KEY_STATE) }
                ?.takeUnless { discardSavedState },
        )

    savedStateRegistry.registerSavedStateProvider(key = key) {
        savedState {
            if (isSavingAllowed()) {
                putSerializableContainer(key = KEY_STATE, value = dispatcher.save())
            }
        }
    }

    return dispatcher
}

/**
 * Creates a new instance of [StateKeeper] and attaches it to the AndroidX [SavedStateRegistry].
 *
 * @param discardSavedState a flag indicating whether any previously saved state should be discarded or not,
 * default value is `false`.
 * @param isSavingAllowed called before saving the state.
 * When `true` then the state will be saved, otherwise it won't. Default value is `true`.
 */
fun SavedStateRegistryOwner.stateKeeper(
    discardSavedState: Boolean = false,
    isSavingAllowed: () -> Boolean = { true },
): StateKeeper =
    stateKeeper(
        key = KEY_STATE,
        discardSavedState = discardSavedState,
        isSavingAllowed = isSavingAllowed,
    )

/**
 * Creates a new instance of [StateKeeper] and attaches it to the AndroidX [SavedStateRegistry].
 *
 * @param key a key to access this [SavedStateRegistry], to be used by the returned [StateKeeper].
 * @param discardSavedState a flag indicating whether any previously saved state should be discarded or not,
 * default value is `false`.
 * @param isSavingAllowed called before saving the state.
 * When `true` then the state will be saved, otherwise it won't. Default value is `true`.
 */
fun SavedStateRegistryOwner.stateKeeper(
    key: String,
    discardSavedState: Boolean = false,
    isSavingAllowed: () -> Boolean = { true },
): StateKeeper =
    StateKeeper(
        savedStateRegistry = savedStateRegistry,
        key = key,
        discardSavedState = discardSavedState,
        isSavingAllowed = isSavingAllowed
    )

private const val KEY_STATE = "STATE_KEEPER_STATE"
