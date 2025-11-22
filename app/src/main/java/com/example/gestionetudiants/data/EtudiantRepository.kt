package com.example.gestionetudiants.data

import androidx.lifecycle.LiveData

class EtudiantRepository(private val dao: EtudiantDao) {
    val allEtudiants: LiveData<List<Etudiant>> = dao.getAll()

    suspend fun insert(etudiant: Etudiant) = dao.insert(etudiant)
    suspend fun delete(etudiant: Etudiant) = dao.delete(etudiant)
    suspend fun update(etudiant: Etudiant) = dao.update(etudiant)
    suspend fun searchByClasse(query: String): List<Etudiant> = dao.searchByClasse(query)
}