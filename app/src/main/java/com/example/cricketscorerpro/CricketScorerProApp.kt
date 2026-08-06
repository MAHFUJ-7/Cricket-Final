package com.example.cricketscorerpro

import android.app.Application
import com.example.cricketscorerpro.di.AppContainer

class CricketScorerProApp : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
