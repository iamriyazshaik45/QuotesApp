package com.riyazproject.quotesapp.ui.quotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riyazproject.quotesapp.domain.model.Quote
import com.riyazproject.quotesapp.domain.repository.QuoteRepository
import com.riyazproject.quotesapp.utils.Constants
import com.riyazproject.quotesapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class QuoteViewModel @Inject constructor(
    private val repository: QuoteRepository
) : ViewModel() {

    private val _rawRemoteQuotes = MutableStateFlow<List<Quote>>(emptyList())
    private val _homeMetaState = MutableStateFlow(HomeMetaState())
    private val _homeSearchQuery = MutableStateFlow("")
    private val _savedSearchQuery = MutableStateFlow("")
    private val _selectedBaseQuote = MutableStateFlow<Quote?>(null)

    private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

    val savedSearchQuery: StateFlow<String> = _savedSearchQuery.asStateFlow()
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    val savedQuotes: StateFlow<List<Quote>> = _savedSearchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.observeSavedQuotes()
            } else {
                repository.searchSavedQuotes(query.trim())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val allSavedQuotes: StateFlow<List<Quote>> = repository.observeSavedQuotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val favoriteQuotes: StateFlow<List<Quote>> = repository.observeFavoriteQuotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val homeUiState: StateFlow<QuotesHomeUiState> = combine(
        _rawRemoteQuotes,
        allSavedQuotes,
        favoriteQuotes,
        _homeMetaState,
        _homeSearchQuery
    ) { remoteQuotes, localSaved, localFavorites, meta, query ->
        val savedIds = localSaved.mapTo(HashSet()) { it.id }
        val favoriteIds = localFavorites.mapTo(HashSet()) { it.id }
        val mergedQuotes = remoteQuotes.map { remote ->
            remote.copy(
                isSaved = remote.id in savedIds,
                isFavorite = remote.id in favoriteIds
            )
        }
        QuotesHomeUiState(
            quotes = mergedQuotes,
            isLoading = meta.isLoading,
            isRefreshing = meta.isRefreshing,
            isLoadingMore = meta.isLoadingMore,
            errorMessage = meta.errorMessage,
            paginationErrorMessage = meta.paginationErrorMessage,
            searchQuery = query,
            hasMore = meta.hasMore
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = QuotesHomeUiState(isLoading = true)
    )

    val selectedQuote: StateFlow<Quote?> = _selectedBaseQuote
        .flatMapLatest { baseQuote ->
            if (baseQuote == null) {
                flowOf(null)
            } else {
                repository.observeQuoteById(baseQuote.id).combine(flowOf(baseQuote)) { saved, fallback ->
                    saved ?: fallback.copy(isSaved = false, isFavorite = false)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null
        )

    private var currentSkip: Int = 0

    init {
        loadInitialQuotes()
    }

    fun loadInitialQuotes() {
        val meta = _homeMetaState.value
        if (meta.isLoading && _rawRemoteQuotes.value.isNotEmpty()) return

        viewModelScope.launch {
            currentSkip = 0
            _homeMetaState.update {
                it.copy(
                    isLoading = true,
                    isRefreshing = false,
                    isLoadingMore = false,
                    errorMessage = null,
                    paginationErrorMessage = null,
                    hasMore = true
                )
            }

            when (val result = repository.getRemoteQuotes(limit = Constants.DEFAULT_PAGE_LIMIT, skip = 0)) {
                is Resource.Success -> {
                    val page = result.data
                    _rawRemoteQuotes.value = page.quotes
                    currentSkip = page.quotes.size
                    _homeMetaState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            hasMore = page.hasMore
                        )
                    }
                }
                is Resource.Error -> {
                    _homeMetaState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun refreshQuotes() {
        if (_homeMetaState.value.isRefreshing || _homeMetaState.value.isLoading) return

        viewModelScope.launch {
            _homeMetaState.update {
                it.copy(
                    isRefreshing = true,
                    errorMessage = null,
                    paginationErrorMessage = null
                )
            }

            when (val result = repository.getRemoteQuotes(limit = Constants.DEFAULT_PAGE_LIMIT, skip = 0)) {
                is Resource.Success -> {
                    val page = result.data
                    _rawRemoteQuotes.value = page.quotes
                    currentSkip = page.quotes.size
                    _homeMetaState.update {
                        it.copy(
                            isRefreshing = false,
                            errorMessage = null,
                            hasMore = page.hasMore
                        )
                    }
                }
                is Resource.Error -> {
                    _homeMetaState.update {
                        it.copy(
                            isRefreshing = false,
                            errorMessage = if (_rawRemoteQuotes.value.isEmpty()) result.message else null
                        )
                    }
                    if (_rawRemoteQuotes.value.isNotEmpty()) {
                        _uiMessages.tryEmit(result.message)
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun loadNextPage() {
        val meta = _homeMetaState.value
        if (meta.isLoading || meta.isRefreshing || meta.isLoadingMore || !meta.hasMore) return

        viewModelScope.launch {
            _homeMetaState.update {
                it.copy(isLoadingMore = true, paginationErrorMessage = null)
            }

            when (
                val result = repository.getRemoteQuotes(
                    limit = Constants.DEFAULT_PAGE_LIMIT,
                    skip = currentSkip
                )
            ) {
                is Resource.Success -> {
                    val page = result.data
                    val existing = _rawRemoteQuotes.value
                    val existingIds = existing.mapTo(HashSet()) { it.id }
                    val uniqueNewQuotes = page.quotes.filterNot { it.id in existingIds }
                    _rawRemoteQuotes.value = existing + uniqueNewQuotes
                    currentSkip += page.quotes.size
                    _homeMetaState.update {
                        it.copy(
                            isLoadingMore = false,
                            paginationErrorMessage = null,
                            hasMore = page.hasMore
                        )
                    }
                }
                is Resource.Error -> {
                    _homeMetaState.update {
                        it.copy(
                            isLoadingMore = false,
                            paginationErrorMessage = result.message
                        )
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun retry() {
        if (_rawRemoteQuotes.value.isEmpty()) {
            loadInitialQuotes()
        } else {
            loadNextPage()
        }
    }

    fun updateHomeSearchQuery(query: String) {
        _homeSearchQuery.value = query
    }

    fun updateSavedSearchQuery(query: String) {
        _savedSearchQuery.value = query
    }

    fun selectQuote(quote: Quote) {
        _selectedBaseQuote.value = quote
    }

    fun toggleSaveQuote(quote: Quote) {
        viewModelScope.launch {
            try {
                if (quote.isSaved) {
                    repository.deleteQuote(quote)
                    _uiMessages.tryEmit("Removed from saved quotes")
                } else {
                    repository.saveQuote(quote)
                    _uiMessages.tryEmit("Quote saved locally")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiMessages.tryEmit(e.localizedMessage ?: "Failed to update saved quote")
            }
        }
    }

    fun deleteSavedQuote(quote: Quote) {
        viewModelScope.launch {
            try {
                repository.deleteQuote(quote)
                _uiMessages.tryEmit("Removed from saved quotes")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiMessages.tryEmit(e.localizedMessage ?: "Failed to delete quote")
            }
        }
    }

    fun deleteAllSavedQuotes() {
        viewModelScope.launch {
            try {
                repository.clearSavedQuotes()
                _uiMessages.tryEmit("All saved quotes cleared")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiMessages.tryEmit(e.localizedMessage ?: "Failed to clear saved quotes")
            }
        }
    }

    fun toggleFavorite(quote: Quote) {
        viewModelScope.launch {
            try {
                val willBeFavorite = !quote.isFavorite
                repository.toggleFavorite(quote)
                _uiMessages.tryEmit(
                    if (willBeFavorite) "Added to favorites" else "Removed from favorites"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiMessages.tryEmit(e.localizedMessage ?: "Failed to update favorite status")
            }
        }
    }

    private data class HomeMetaState(
        val isLoading: Boolean = false,
        val isRefreshing: Boolean = false,
        val isLoadingMore: Boolean = false,
        val errorMessage: String? = null,
        val paginationErrorMessage: String? = null,
        val hasMore: Boolean = true
    )
}
