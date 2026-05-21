package com.example.npcbrain.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.npcbrain.data.AppDatabase
import com.example.npcbrain.data.NPCDecision
import com.example.npcbrain.data.NPCLog
import com.example.npcbrain.data.NPCState
import com.example.npcbrain.npc.NPCBrain
import com.example.npcbrain.server.DecisionServer
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val npcDao = database.npcDao()
    private val brain = NPCBrain()
    private val gson = Gson()

    private val _recentLogs = MutableStateFlow<List<NPCLog>>(emptyList())
    val recentLogs = _recentLogs.asStateFlow()

    private val _isServerRunning = MutableStateFlow(false)
    val isServerRunning = _isServerRunning.asStateFlow()

    private var server: DecisionServer? = null

    init {
        loadLogs()
    }

    private fun loadLogs() {
        viewModelScope.launch {
            _recentLogs.value = npcDao.getRecentLogs()
        }
    }

    fun startServer() {
        if (server == null) {
            server = DecisionServer(8080, brain) { state, decision ->
                saveLog(state, decision)
            }
        }
        try {
            server?.start()
            _isServerRunning.value = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopServer() {
        server?.stop()
        _isServerRunning.value = false
    }

    private fun saveLog(state: NPCState, decision: NPCDecision) {
        viewModelScope.launch {
            val log = NPCLog(
                npcId = state.id,
                timestamp = System.currentTimeMillis(),
                stateJson = gson.toJson(state),
                decisionJson = gson.toJson(decision)
            )
            npcDao.insertLog(log)
            loadLogs()
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            npcDao.clearLogs()
            loadLogs()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopServer()
    }
}
