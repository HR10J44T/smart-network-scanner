package com.arya.smartnetworkscanner.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

object DispatchersProvider {
    val io: CoroutineDispatcher = Dispatchers.IO
}
