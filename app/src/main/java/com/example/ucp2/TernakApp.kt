package com.example.ucp2

import android.app.Application
import com.example.ucp2.data.container.AppContainer
import com.example.ucp2.data.container.DefaultAppContainer

class TernakApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
