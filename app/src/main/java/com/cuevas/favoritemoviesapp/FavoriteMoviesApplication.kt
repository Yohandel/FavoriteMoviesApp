package com.cuevas.favoritemoviesapp

import android.app.Application
import com.cuevas.favoritemoviesapp.data.repository.PeliculaRepositoryImpl

class FavoriteMoviesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PeliculaRepositoryImpl.init(this)
    }
}
