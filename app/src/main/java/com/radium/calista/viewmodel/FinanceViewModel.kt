package com.radium.calista.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.radium.calista.data.AppDatabase
import com.radium.calista.data.FinanceEntity
import kotlinx.coroutines.launch

class FinanceViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getDatabase(app).financeDao()

    val financas: LiveData<List<FinanceEntity>> = dao.getAll().asLiveData()

    // Adicionar lançamento
    fun addFinance(
        tipo: String,
        descricao: String,
        valor: Double,
        categoria: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            dao.insert(
                FinanceEntity(
                    descricao = descricao,
                    valor = valor,
                    tipo = tipo,
                    categoria = categoria,
                    timestamp = timestamp
                )
            )
        }
    }

    // Atualizar lançamento
    fun updateFinance(finance: FinanceEntity) {
        viewModelScope.launch {
            dao.update(finance)
        }
    }

    // Remover lançamento
    fun removeFinance(finance: FinanceEntity) {
        viewModelScope.launch {
            dao.delete(finance)
        }
    }
}
