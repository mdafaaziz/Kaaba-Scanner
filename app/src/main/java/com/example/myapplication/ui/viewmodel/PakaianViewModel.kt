package com.example.myapplication.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entity.PakaianEntity
import com.example.myapplication.data.repository.PakaianRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PakaianViewModel(app: Application) : AndroidViewModel(app) {

    private val repo: PakaianRepository

    val allPakaian: LiveData<List<PakaianEntity>>

    private val _snackbarMessage = MutableLiveData<String?>()
    val snackbarMessage: LiveData<String?> = _snackbarMessage

    init {
        val db = AppDatabase.getInstance(app)
        repo = PakaianRepository(db.pakaianDao())
        allPakaian = repo.allPakaian
    }

    fun tambahPakaian(pakaian: PakaianEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.insert(pakaian)
            _snackbarMessage.postValue("Pakaian berhasil ditambahkan!")
        }
    }

    fun updatePakaian(pakaian: PakaianEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.update(pakaian)
            _snackbarMessage.postValue("Data pakaian diperbarui!")
        }
    }

    fun hapusPakaian(pakaian: PakaianEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.delete(pakaian)
            _snackbarMessage.postValue("Pakaian dihapus")
        }
    }

    fun search(query: String): LiveData<List<PakaianEntity>> = repo.search(query)

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
