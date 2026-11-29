package com.arkivanov.essenty.statekeeper

/**
 * Represents a holder of [StateKeeperDispatcher].
 */
interface StateKeeperDispatcherOwner : StateKeeperOwner {

    override val stateKeeper: StateKeeperDispatcher
}
