package com.arkivanov.essenty.lifecycle

import androidx.lifecycle.LifecycleRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Suppress("TestFunctionName")
class CoroutineScopeWithLifecycleTest {

    private val lifecycleOwner =
        object : LifecycleRegistryOwner {
            override val lifecycle: LifecycleRegistry = LifecycleRegistry.createUnsafe(this)
        }

    private val lifecycle by lifecycleOwner::lifecycle

    @Test
    fun GIVEN_lifecycle_not_destroyed_WHEN_scope_created_THEN_scope_is_active() {
        val scope = CoroutineScope(StandardTestDispatcher()).withLifecycle(lifecycle)

        assertTrue(scope.isActive)
    }

    @Test
    fun GIVEN_lifecycle_destroyed_WHEN_scope_created_THEN_scope_is_not_active() {
        lifecycle.moveToCreated()
        lifecycle.moveToDestroyed()

        val scope = CoroutineScope(StandardTestDispatcher()).withLifecycle(lifecycle)

        assertFalse(scope.isActive)
    }

    @Test
    fun WHEN_lifecycle_destroyed_THEN_scope_is_not_active() {
        val scope = CoroutineScope(StandardTestDispatcher()).withLifecycle(lifecycle)
        lifecycle.moveToCreated()

        lifecycle.moveToDestroyed()

        assertFalse(scope.isActive)
    }
}
