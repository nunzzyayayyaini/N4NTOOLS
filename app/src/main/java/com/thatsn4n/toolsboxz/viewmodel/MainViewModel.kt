package com.thatsn4n.toolsboxz.viewmodel
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.thatsn4n.toolsboxz.model.*
import com.thatsn4n.toolsboxz.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepository(app)
    val settings = repo.settings.catch { emit(Settings()) }.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())
    private val _message = MutableStateFlow(""); val message = _message.asStateFlow()
    private val _busy = MutableStateFlow(false); val busy = _busy.asStateFlow()
    fun clearMessage() { _message.value = "" }
    private fun runTask(block: suspend () -> Unit) { viewModelScope.launch { try { block() } catch (e: Exception) { _message.value = e.message ?: "Error" } } }
    fun mode(v: String) = runTask { repo.setMode(v) }
    fun language(v: String) = runTask { repo.setLanguage(v) }
    fun accent(v: String) = runTask { repo.setAccent(v) }
    fun favorite(id: String) = runTask { repo.toggleFavorite(id) }
    fun visit(id: String) = runTask { repo.visit(id) }
    fun backup(uri: Uri) = runTask {
        _busy.value = true
        try { val data = repo.backup(); withContext(Dispatchers.IO) { getApplication<Application>().contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(data) } ?: error("Cannot open file") }; _message.value = "Backup OK" } finally { _busy.value = false }
    }
    fun restore(uri: Uri) = runTask {
        _busy.value = true
        try { val data = withContext(Dispatchers.IO) { getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader -> val buf = CharArray(100001); val n = reader.read(buf); require(n in 1..100000); String(buf,0,n) } ?: error("Cannot open file") }; repo.restore(data, Catalog.all.map { it.id }.toSet()); _message.value = "Restore OK" } finally { _busy.value = false }
    }
}
