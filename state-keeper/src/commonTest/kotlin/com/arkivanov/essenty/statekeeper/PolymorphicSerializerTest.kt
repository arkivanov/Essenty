package com.arkivanov.essenty.statekeeper

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlin.test.Test
import kotlin.test.assertEquals

class PolymorphicSerializerTest {

    @Test
    fun serialize_and_deserialize() {
        val someListSerializer = ListSerializer(DataHolderSerializer)
        val originalSome = listOf(DataHolder1(data = SerializableData()), DataHolder2(data = SerializableData()))

        val newSome = originalSome.serialize(someListSerializer).deserialize(someListSerializer)

        assertEquals(originalSome, newSome)
    }

    @Test
    fun json() {
        val dataListSerializer = ListSerializer(DataSerializer)
        val data = listOf(Data1(value = "1"), Data2(value = 2))

        val json = essentyJson.encodeToString(dataListSerializer, data)

        assertEquals(
            """[{"type":"com.arkivanov.essenty.statekeeper.PolymorphicSerializerTest.Data1","value":{"value":"1"}},""" +
                """{"type":"com.arkivanov.essenty.statekeeper.PolymorphicSerializerTest.Data2","value":{"value":2}}]""",
            json,
        )
    }

    private interface DataHolder

    @Serializable
    private data class DataHolder1(val data: SerializableData) : DataHolder

    @Serializable
    private data class DataHolder2(val data: SerializableData) : DataHolder

    @OptIn(ExperimentalStateKeeperApi::class, ExperimentalSerializationApi::class)
    private object DataHolderSerializer : KSerializer<DataHolder> by polymorphicSerializer(
        SerializersModule {
            polymorphic(DataHolder::class) {
                subclass(DataHolder1::class, DataHolder1.serializer())
                subclass(DataHolder2::class, DataHolder2.serializer())
            }
        }
    )

    private interface Data

    @Serializable
    private data class Data1(val value: String) : Data

    @Serializable
    private data class Data2(val value: Int) : Data

    @OptIn(ExperimentalStateKeeperApi::class, ExperimentalSerializationApi::class)
    private object DataSerializer : KSerializer<Data> by polymorphicSerializer(
        SerializersModule {
            polymorphic(Data::class) {
                subclass(Data1::class, Data1.serializer())
                subclass(Data2::class, Data2.serializer())
            }
        }
    )
}
