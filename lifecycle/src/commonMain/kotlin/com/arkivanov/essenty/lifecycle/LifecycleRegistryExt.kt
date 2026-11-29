package com.arkivanov.essenty.lifecycle

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry

/**
 * Moves this [LifecycleRegistry] to the provided [state].
 *
 * Equivalent to `currentState = state`, but moves to [State.CREATED] first
 * if the current state is [State.INITIALIZED] and the target [state] is [State.DESTROYED].
 */
fun LifecycleRegistry.moveTo(state: Lifecycle.State): LifecycleRegistry {
    if ((state == Lifecycle.State.DESTROYED) && (currentState == Lifecycle.State.INITIALIZED)) {
        currentState = Lifecycle.State.CREATED
    }

    currentState = state

    return this
}

/**
 * A shortcut for `moveTo(Lifecycle.State.CREATED)`.
 */
fun LifecycleRegistry.moveToCreated(): LifecycleRegistry =
    moveTo(Lifecycle.State.CREATED)

/**
 * A shortcut for `moveTo(Lifecycle.State.STARTED)`.
 */
fun LifecycleRegistry.moveToStarted(): LifecycleRegistry =
    moveTo(Lifecycle.State.STARTED)

/**
 * A shortcut for `moveTo(Lifecycle.State.RESUMED)`.
 */
fun LifecycleRegistry.moveToResumed(): LifecycleRegistry =
    moveTo(Lifecycle.State.RESUMED)

/**
 * A shortcut for `moveTo(Lifecycle.State.DESTROYED)`.
 */
fun LifecycleRegistry.moveToDestroyed(): LifecycleRegistry =
    moveTo(Lifecycle.State.DESTROYED)
