package com.lafzai.app.ui.home

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lafzai.app.data.local.LafzDatabase
import com.lafzai.app.data.repository.OfflineFirstDictionaryRepository
import com.lafzai.app.domain.model.LanguageDirection
import com.lafzai.app.domain.model.WordEntry
import com.lafzai.app.voice.LafzTtsManager
import com.lafzai.app.voice.VoiceInputManager
import com.lafzai.app.voice.VoiceState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LafzDatabase.getInstance(application)
    private val repo = OfflineFirstDictionaryRepository(db.dictionaryDao())

    val voiceManager = VoiceInputManager(application)
    val ttsManager = LafzTtsManager(application)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    private val _selectedWord = MutableStateFlow<WordEntry?>(null)
    val selectedWord: StateFlow<WordEntry?> = _selectedWord.asStateFlow()

    private val _wordOfTheDay = MutableStateFlow<WordEntry?>(null)
    val wordOfTheDay: StateFlow<WordEntry?> = _wordOfTheDay.asStateFlow()

    private val _direction = MutableStateFlow(LanguageDirection.EN_TO_UR)
    val direction: StateFlow<LanguageDirection> = _direction.asStateFlow()

    private val _notFoundMessage = MutableStateFlow<String?>(null)
    val notFoundMessage: StateFlow<String?> = _notFoundMessage.asStateFlow()

    private val _fontScale = MutableStateFlow(1.0f)
    val fontScale: StateFlow<Float> = _fontScale.asStateFlow()

    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private val _isOnline = MutableStateFlow(checkNetwork(application))
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    val recentSearches = repo.observeRecentSearches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favourites = repo.observeFavourites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _wordOfTheDay.value = repo.getWordOfTheDay()
        }
        viewModelScope.launch {
            voiceManager.state.collect { state ->
                if (state is VoiceState.Recognized) {
                    onQueryChange(state.word)
                    searchWord(state.word, speakUrduMeaning = true)
                    voiceManager.resetState()
                }
            }
        }
        observeConnectivity(application)
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        _notFoundMessage.value = null
        viewModelScope.launch {
            _suggestions.value = repo.getSuggestions(newQuery)
        }
    }

    fun searchWord(rawWord: String = _query.value, speakUrduMeaning: Boolean = false) {
        val target = rawWord.trim()
        if (target.isEmpty()) return
        _query.value = target
        _suggestions.value = emptyList()
        viewModelScope.launch {
            val result = repo.lookupWord(target)
            if (result != null) {
                _selectedWord.value = result
                _notFoundMessage.value = null
                if (speakUrduMeaning) {
                    ttsManager.speakUrdu(result.simpleUrdu)
                }
            } else {
                _selectedWord.value = null
                _notFoundMessage.value = "\"$target\" was not found in the Phase 1 starter lexicon."
            }
        }
    }

    fun toggleDirection() {
        _direction.value = if (_direction.value == LanguageDirection.EN_TO_UR) {
            LanguageDirection.UR_TO_EN
        } else {
            LanguageDirection.EN_TO_UR
        }
    }

    fun toggleFavourite(word: String) {
        viewModelScope.launch {
            repo.toggleFavourite(word)
            val current = _selectedWord.value
            if (current != null && current.word.equals(word, ignoreCase = true)) {
                _selectedWord.value = current.copy(isFavourite = !current.isFavourite)
            }
        }
    }

    fun adjustFontScale(delta: Float) {
        _fontScale.value = (_fontScale.value + delta).coerceIn(0.85f, 1.35f)
    }

    private fun checkNetwork(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun observeConnectivity(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _isOnline.value = true
            }

            override fun onLost(network: Network) {
                _isOnline.value = false
            }
        }
        networkCallback = cb
        cm.registerDefaultNetworkCallback(cb)
    }

    override fun onCleared() {
        networkCallback?.let {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            runCatching { cm.unregisterNetworkCallback(it) }
        }
        voiceManager.destroy()
        ttsManager.shutdown()
        super.onCleared()
    }
}
