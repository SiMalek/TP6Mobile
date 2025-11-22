package com.example.gestionetudiants.viewmodel

import androidx.lifecycle.*
import com.example.gestionetudiants.data.Etudiant
import com.example.gestionetudiants.data.EtudiantRepository
import kotlinx.coroutines.launch

class EtudiantViewModel(private val repo: EtudiantRepository) : ViewModel() {
    val etudiants: LiveData<List<Etudiant>> = repo.allEtudiants
    private val _selected = MutableLiveData<Etudiant?>()
    val selected: LiveData<Etudiant?> = _selected
    
    private val _searchResults = MutableLiveData<List<Etudiant>>()
    val searchResults: LiveData<List<Etudiant>> = _searchResults

    fun ajouterEtudiant(e: Etudiant) = viewModelScope.launch { repo.insert(e) }
    fun delete(e: Etudiant) = viewModelScope.launch { repo.delete(e) }
    fun update(e: Etudiant) = viewModelScope.launch { repo.update(e) }
    fun select(e: Etudiant) { _selected.value = e }
    
    fun setSearchQuery(query: String) {
        viewModelScope.launch {
            val result = repo.searchByClasse("%$query%")
            _searchResults.postValue(result)
        }
    }
}