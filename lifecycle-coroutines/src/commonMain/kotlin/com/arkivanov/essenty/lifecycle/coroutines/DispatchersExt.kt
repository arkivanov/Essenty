package com.arkivanov.essenty.lifecycle.coroutines

import kotlinx.coroutines.MainCoroutineDispatcher
import kotlin.concurrent.Volatile

@Volatile
private var isImmediateSupported: Boolean = true

internal val MainCoroutineDispatcher.immediateOrFallback: MainCoroutineDispatcher
    get() {
        if (isImmediateSupported) {
            try {
                return immediate
            } catch (_: UnsupportedOperationException) {
            } catch (_: NotImplementedError) {
            } catch (_: IllegalStateException) {
            }

            isImmediateSupported = false
        }

        return this
    }
