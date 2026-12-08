package com.pixelgram.app

import android.app.Application
import com.pixelgram.app.backend.PixelBackend
import com.pixelgram.app.notify.PixelNotifier

class PixelGramApplication : Application() {
    lateinit var backend: PixelBackend
        private set

    override fun onCreate() {
        super.onCreate()
        backend = PixelBackend(this)
        PixelNotifier.start(this, backend.td, backend.store, backend.scope)
    }
}
