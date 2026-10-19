package com.nutriexpert.app

import android.app.Application
import com.nutriexpert.app.di.AppContainer

/** La instancia del contenedor sobrevive a recreaciones de la Activity. */
class MyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
