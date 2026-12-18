package com.example.myapplication.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entity.DeteksiEntity
import com.example.myapplication.data.model.HasilDeteksi
import com.example.myapplication.data.repository.DeteksiRepository
import com.example.myapplication.util.DeteksiEngine
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DeteksiViewModel(app: Application) : AndroidViewModel(app) {

    private val repo: DeteksiRepository

    val allDeteksi: LiveData<List<DeteksiEntity>>

    private val _hasilDeteksi = MutableLiveData<HasilDeteksi?>()
    val hasilDeteksi: LiveData<HasilDeteksi?> = _hasilDeteksi

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _savedImagePath = MutableLiveData<String>()
    val savedImagePath: LiveData<String> = _savedImagePath

    private val _snackbarMessage = MutableLiveData<String?>()
    val snackbarMessage: LiveData<String?> = _snackbarMessage

    init {
        val db = AppDatabase.getInstance(app)
        repo = DeteksiRepository(db.deteksiDao())
        allDeteksi = repo.allDeteksi
    }

    fun prosesDeteksi(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            _hasilDeteksi.postValue(null)
            try {
                delay(1500) // Simulasi waktu pemrosesan OCR+SVM
                val hasil = DeteksiEngine.deteksi(bitmap)
                _hasilDeteksi.postValue(hasil)

                // Simpan gambar
                val imgPath = DeteksiEngine.saveBitmapToFile(getApplication(), bitmap)
                _savedImagePath.postValue(imgPath)
            } catch (e: Exception) {
                _hasilDeteksi.postValue(
                    HasilDeteksi(
                        labelList = emptyList(),
                        konfidensOcr = 0f,
                        konfidensSvm = 0f,
                        pesanError = "Gagal memproses gambar: ${e.message}",
                        sukses = false
                    )
                )
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun simpanHasilDeteksi(entity: DeteksiEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.insert(entity)
            _snackbarMessage.postValue("Hasil deteksi berhasil disimpan!")
        }
    }

    fun hapusDeteksi(entity: DeteksiEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (entity.imagePath.isNotBlank()) {
                try {
                    File(entity.imagePath).delete()
                } catch (_: Exception) {}
            }
            repo.delete(entity)
            _snackbarMessage.postValue("Riwayat dihapus")
        }
    }

    fun hapusSemua() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = allDeteksi.value.orEmpty()
            list.forEach { item ->
                if (item.imagePath.isNotBlank()) {
                    try {
                        File(item.imagePath).delete()
                    } catch (_: Exception) {}
                }
            }
            repo.deleteAll()
            _snackbarMessage.postValue("Semua riwayat dihapus")
        }
    }

    fun clearHasilDeteksi() {
        _hasilDeteksi.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
