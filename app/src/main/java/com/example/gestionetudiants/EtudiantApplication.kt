package com.example.gestionetudiants

import android.app.Application
import com.example.gestionetudiants.data.EtudiantDatabase
import com.example.gestionetudiants.data.EtudiantRepository

class EtudiantApplication : Application() {
    lateinit var repository: EtudiantRepository

    override fun onCreate() {
        super.onCreate()
        val dao = EtudiantDatabase.getDatabase(this).etudiantDao()
        repository = EtudiantRepository(dao)
    }
}