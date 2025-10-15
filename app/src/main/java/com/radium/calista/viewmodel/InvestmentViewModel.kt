package com.radium.calista.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.radium.calista.data.AppDatabase
import com.radium.calista.data.InvestmentEntity
import kotlinx.coroutines.launch

class InvestmentViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getDatabase(app).investmentDao()

    val investments: LiveData<List<InvestmentEntity>> = dao.getInvestments().asLiveData()

    fun addInvestment(titulo: String, valor: Double, dataAplicacao: String, dataLucro: String?, lucroPrevisto: Double?) {
        viewModelScope.launch {
            dao.insert(
                InvestmentEntity(
                    titulo = titulo,
                    valor = valor,
                    dataAplicacao = dataAplicacao,
                    dataLucro = dataLucro,
                    lucroPrevisto = lucroPrevisto
                )
            )
        }
    }

    fun updateInvestment(investment: InvestmentEntity) {
        viewModelScope.launch { dao.update(investment) }
    }

    fun deleteInvestment(investment: InvestmentEntity) {
        viewModelScope.launch { dao.delete(investment) }
    }

    fun clearInvestments() {
        viewModelScope.launch { dao.clearAll() }
    }
}
