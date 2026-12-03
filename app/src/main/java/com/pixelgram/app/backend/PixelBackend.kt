package com.pixelgram.app.backend

import android.content.Context
import com.pixelgram.app.auth.AuthController
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.td.TdStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class PixelBackend(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val td = TdClient(context.applicationContext, scope, offline = false)
    val store = TdStore(td, scope, context.applicationContext)
    val auth = AuthController(td, scope)
}
