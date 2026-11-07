package com.example.callrecap

import android.app.Application
import com.example.callrecap.sync.CallSyncWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CallRecapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CallSyncWorker.schedule(this)
    }
}
