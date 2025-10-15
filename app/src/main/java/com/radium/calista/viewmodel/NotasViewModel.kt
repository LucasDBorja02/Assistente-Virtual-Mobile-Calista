package com.radium.calista.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.radium.calista.data.*
import kotlinx.coroutines.launch

class NotasViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getDatabase(app).notaDao()
    val notas: LiveData<List<NotaEntity>> = dao.getNotas().asLiveData()

    fun addNota(nota: NotaEntity) {
        viewModelScope.launch { dao.insert(nota) }
    }

    fun updateNota(nota: NotaEntity) {
        viewModelScope.launch { dao.update(nota) }
    }

    fun deleteNota(nota: NotaEntity) {
        viewModelScope.launch { dao.delete(nota) }
    }
}
