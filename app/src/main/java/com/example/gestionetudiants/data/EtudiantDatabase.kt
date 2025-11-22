package com.example.gestionetudiants.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Etudiant::class], version = 1, exportSchema = false)
abstract class EtudiantDatabase : RoomDatabase() {
    abstract fun etudiantDao(): EtudiantDao

    companion object {
        @Volatile private var INSTANCE: EtudiantDatabase? = null

        fun getDatabase(context: Context): EtudiantDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, EtudiantDatabase::class.java, "etudiant_db")
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    prepopulateDatabase(database.etudiantDao())
                                }
                            }
                        }
                    })
                    .build().also { INSTANCE = it }
            }
        }
        
        private suspend fun prepopulateDatabase(dao: EtudiantDao) {
            // Sample Tunisian students
            dao.insert(Etudiant(mail = "ahmed.ben.salem@iset.tn", classe = "DSI22"))
            dao.insert(Etudiant(mail = "fatma.trabelsi@esprit.tn", classe = "DSI22"))
            dao.insert(Etudiant(mail = "mohamed.gharbi@insat.tn", classe = "GL31"))
            dao.insert(Etudiant(mail = "salma.mhiri@enit.tn", classe = "GL31"))
            dao.insert(Etudiant(mail = "youssef.kacem@esprit.tn", classe = "DSI22"))
            dao.insert(Etudiant(mail = "ines.oueslati@iset.tn", classe = "RSI21"))
            dao.insert(Etudiant(mail = "omar.ben.abdallah@insat.tn", classe = "RSI21"))
        }
    }
}
