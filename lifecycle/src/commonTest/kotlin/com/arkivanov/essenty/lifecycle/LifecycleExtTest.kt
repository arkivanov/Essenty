package com.arkivanov.essenty.lifecycle

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

@Suppress("TestFunctionName")
class LifecycleExtTest {
    private val owner = TestLifecycleOwner()
    private val events = ArrayList<String>()

    @Test
    fun GIVEN_initialized_WHEN_doOnCreate_THEN_not_called() {
        owner.doOnCreate(callback())

        assertNoEvents()
    }

    @Test
    fun GIVEN_created_WHEN_doOnCreate_THEN_called() {
        owner.lifecycle.moveToCreated()

        owner.doOnCreate(callback())

        assertOneEvent()
    }

    @Test
    fun GIVEN_destroyed_WHEN_doOnCreate_THEN_not_called() {
        owner.lifecycle.moveToDestroyed()

        owner.doOnCreate(callback())

        assertNoEvents()
    }

    @Test
    fun WHEN_doOnCreate_and_onCreate_called_THEN_called() {
        owner.doOnCreate(callback())
        owner.lifecycle.moveToCreated()

        assertOneEvent()
    }

    @Test
    fun GIVEN_created_WHEN_doOnStart_THEN_not_called() {
        owner.lifecycle.moveToCreated()

        owner.doOnStart(block = callback())

        assertNoEvents()
    }

    @Test
    fun GIVEN_started_WHEN_doOnStart_THEN_called() {
        owner.lifecycle.moveToStarted()

        owner.doOnStart(block = callback())

        assertOneEvent()
    }

    @Test
    fun WHEN_doOnStart_and_onStart_called_multiple_times_THEN_called_multiple_times() {
        owner.doOnStart(block = callback())
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToCreated()
        owner.lifecycle.moveToStarted()

        assertEquals(2, events.size)
    }

    @Test
    fun WHEN_doOnStart_isOneTime_true_and_onStart_called_multiple_times_THEN_called_once() {
        owner.doOnStart(isOneTime = true, block = callback())
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToCreated()
        owner.lifecycle.moveToStarted()

        assertOneEvent()
    }

    @Test
    fun GIVEN_started_WHEN_doOnResume_THEN_not_called() {
        owner.lifecycle.moveToStarted()

        owner.doOnResume(block = callback())

        assertNoEvents()
    }

    @Test
    fun GIVEN_resumed_WHEN_doOnResume_THEN_called() {
        owner.lifecycle.moveToResumed()

        owner.doOnResume(block = callback())

        assertOneEvent()
    }

    @Test
    fun WHEN_doOnResume_and_onResume_called_multiple_times_THEN_called_multiple_times() {
        owner.doOnResume(block = callback())
        owner.lifecycle.moveToResumed()
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToResumed()

        assertEquals(2, events.size)
    }

    @Test
    fun WHEN_doOnResume_isOneTime_true_and_onResume_called_multiple_times_THEN_called_once() {
        owner.doOnResume(isOneTime = true, block = callback())
        owner.lifecycle.moveToResumed()
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToResumed()

        assertOneEvent()
    }

    @Test
    fun WHEN_doOnPause_and_onPause_called_multiple_times_THEN_called_multiple_times() {
        owner.doOnPause(block = callback())
        owner.lifecycle.moveToResumed()
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToResumed()
        owner.lifecycle.moveToStarted()

        assertEquals(2, events.size)
    }

    @Test
    fun WHEN_doOnPause_isOneTime_true_and_onPause_called_multiple_times_THEN_called_once() {
        owner.doOnPause(isOneTime = true, block = callback())
        owner.lifecycle.moveToResumed()
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToResumed()
        owner.lifecycle.moveToStarted()

        assertOneEvent()
    }

    @Test
    fun WHEN_doOnStop_and_onStop_called_multiple_times_THEN_called_multiple_times() {
        owner.doOnStop(block = callback())
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToCreated()
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToCreated()

        assertEquals(2, events.size)
    }

    @Test
    fun WHEN_doOnStop_isOneTime_true_and_onStop_called_multiple_times_THEN_called_once() {
        owner.doOnStop(isOneTime = true, block = callback())
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToCreated()
        owner.lifecycle.moveToStarted()
        owner.lifecycle.moveToCreated()

        assertOneEvent()
    }

    @Test
    fun WHEN_doOnDestroy_and_onDestroy_called_THEN_called() {
        owner.doOnDestroy(callback())
        owner.lifecycle.moveToDestroyed()

        assertOneEvent()
    }

    @Test
    fun GIVEN_state_DESTROYED_WHEN_doOnDestroy_THEN_called() {
        owner.lifecycle.moveToDestroyed()

        owner.doOnDestroy(callback())

        assertOneEvent()
    }

    private fun assertNoEvents() {
        assertContentEquals(emptyList(), events)
    }

    private fun assertOneEvent() {
        assertEquals(1, events.size)
    }

    private fun callback(name: String = "event"): () -> Unit =
        { events += name }

    private class TestLifecycleOwner : LifecycleOwner {
        override val lifecycle: LifecycleRegistry = LifecycleRegistry.createUnsafe(this)
    }
}
