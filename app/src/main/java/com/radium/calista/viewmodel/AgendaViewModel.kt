package com.radium.calista.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.radium.calista.data.*
import kotlinx.coroutines.launch
import com.radium.calista.notifications.agendarNotificacoes


class AgendaViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getDatabase(app).eventoDao()
    val eventos: LiveData<List<EventoEntity>> = dao.getEventos().asLiveData()

    fun addEvento(evento: EventoEntity) {
        viewModelScope.launch {
            dao.insert(evento)

            // 🔥 agenda notificações
            agendarNotificacoes(getApplication(), evento)
        }
    }

    fun updateEvento(evento: EventoEntity) {
        viewModelScope.launch {
            dao.update(evento)

            // 🔥 reprograma notificações (se a data/hora mudou)
            agendarNotificacoes(getApplication(), evento)
        }
    }

    fun deleteEvento(evento: EventoEntity) {
        viewModelScope.launch {
            dao.delete(evento)
            // ⚠️ aqui você pode opcionalmente cancelar notificações antigas
        }
    }
}
