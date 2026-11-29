package com.arkivanov.essenty.lifecycle.reaktive

import androidx.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.LifecycleRegistryOwner
import com.arkivanov.essenty.lifecycle.moveToCreated
import com.arkivanov.essenty.lifecycle.moveToDestroyed
import com.badoo.reaktive.disposable.Disposable
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Suppress("TestFunctionName")
class DisposableWithLifecycleTest {

    private val lifecycleOwner =
        object : LifecycleRegistryOwner {
            override val lifecycle: LifecycleRegistry = LifecycleRegistry.createUnsafe(this)
        }

    private val lifecycle by lifecycleOwner::lifecycle

    @Test
    fun GIVEN_lifecycle_not_destroyed_WHEN_disposable_created_THEN_disposable_is_not_disposed() {
        val disposable = Disposable().withLifecycle(lifecycle)

        assertFalse(disposable.isDisposed)
    }

    @Test
    fun GIVEN_lifecycle_destroyed_WHEN_disposable_created_THEN_disposable_is_disposed() {
        lifecycle.moveToCreated()
        lifecycle.moveToDestroyed()

        val scope = Disposable().withLifecycle(lifecycle)

        assertTrue(scope.isDisposed)
    }

    @Test
    fun WHEN_lifecycle_destroyed_THEN_disposable_is_disposed() {
        val scope = Disposable().withLifecycle(lifecycle)
        lifecycle.moveToCreated()

        lifecycle.moveToDestroyed()

        assertTrue(scope.isDisposed)
    }
}
