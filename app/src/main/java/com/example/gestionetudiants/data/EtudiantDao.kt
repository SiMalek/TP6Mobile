package com.example.gestionetudiants.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface EtudiantDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(etudiant: Etudiant)

    @Delete
    suspend fun delete(etudiant: Etudiant)

    @Update
    suspend fun update(etudiant: Etudiant)

    @Query("SELECT * FROM etudiant_table ORDER BY id ASC")
    fun getAll(): LiveData<List<Etudiant>>

    @Query("SELECT * FROM etudiant_table WHERE classe LIKE :query")
    suspend fun searchByClasse(query: String): List<Etudiant>
}