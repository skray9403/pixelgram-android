package com.pixelgram.app

import android.app.Application
import com.pixelgram.app.backend.PixelBackend

class PixelGramApplication : Application() {
    lateinit var backend: PixelBackend
        private set

    override fun onCreate() {
        super.onCreate()
        backend = PixelBackend(this)
    }
}
