package com.arkivanov.essenty.statekeeper

import androidx.savedstate.SavedState
import androidx.savedstate.serialization.serializers.SavedStateSerializer
import kotlinx.serialization.KSerializer

internal fun SavedState.serializeAndDeserialize(): SavedState =
    serializeAndDeserialize(SavedStateSerializer)

internal fun <T : Any> T.serializeAndDeserialize(serializer: KSerializer<T>): T =
    serialize(strategy = serializer)
        .deserialize(strategy = serializer)

internal fun SerializableContainer.serializeAndDeserialize(): SerializableContainer =
    serializeAndDeserialize(SerializableContainer.serializer())
