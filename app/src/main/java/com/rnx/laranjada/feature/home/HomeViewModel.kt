
package com.rnx.laranjada.feature.home

import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rnx.laranjada.data.repository.LaranjadaRepositoryImpl
import com.rnx.laranjada.data.repository.WatchingProgressRepositoryImpl
import com.rnx.laranjada.data.remote.api.CatalogOrderItem
import com.rnx.laranjada.data.remote.api.CatalogOrderKind
import com.rnx.laranjada.domain.repository.LaranjadaRepository
import com.rnx.laranjada.domain.repository.WatchingProgressRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class HomeViewModel(
    private val repository: LaranjadaRepository =
        LaranjadaRepositoryImpl(),

    private val watchingProgressRepository: WatchingProgressRepository =
        WatchingProgressRepositoryImpl()
) : ViewModel() {

    /*
     * Estado inicial vazio.
     *
     * Não utilizamos HomeMockData.
     * Os conteúdos serão carregados
     * exclusivamente pela API.
     */
    var uiState by mutableStateOf(
        HomeUiState(
            heroBanners = emptyList(),
            selectedHeroIndex = 0,
            categories = emptyList(),
            selectedCategoryIndex = 0,
            continueWatching = emptyList(),
            comingSoon = emptyList(),
            contentSections = emptyList(),
            collections = emptyList()
        )
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isRefreshingContinueWatching by mutableStateOf(false)
        private set

    var restartingContentUuid by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadHome()
    }

    fun loadHome() {
        if (isLoading) {
            return
        }

        isLoading = true

        viewModelScope.launch {
            errorMessage = null

            try {
                val homeState = repository.getHome()

                uiState = homeState

                try {
                    val continueWatching =
                        repository.getContinueWatching()

                    uiState = uiState.copy(
                        continueWatching = continueWatching
                    )

                    Log.d(
                        TAG,
                        "Continue Assistindo carregado. " +
                                "count=${continueWatching.size}"
                    )

                } catch (exception: Exception) {
                    errorMessage = exception.message

                    Log.w(
                        TAG,
                        "Falha ao carregar Continue Assistindo: " +
                                "${exception.message}"
                    )
                }

            } catch (exception: Exception) {
                errorMessage = exception.message

                Log.w(
                    TAG,
                    "Falha ao carregar Home: " +
                            "${exception.message}"
                )

            } finally {
                isLoading = false
            }
        }
    }

    suspend fun refreshHomeContent() {
        if (isLoading) {
            return
        }

        try {
            val freshHome =
                repository.getHome(
                    forceRefresh = true
                )

            uiState =
                freshHome.copy(
                    continueWatching =
                        uiState.continueWatching
                )

            Log.d(
                TAG,
                "Home atualizada. sections=${freshHome.contentSections.size}"
            )
        } catch (
            cancelled:
            CancellationException
        ) {
            throw cancelled
        } catch (
            exception:
            Exception
        ) {
            Log.w(
                TAG,
                "Falha ao atualizar metadados da Home: ${exception.message}"
            )
        }
    }

    fun applyCatalogOrder(
        kind: CatalogOrderKind,
        orderedItems: List<CatalogOrderItem>
    ) {
        when (
            kind
        ) {
            CatalogOrderKind.CATEGORIES -> {
                val currentBySlug =
                    uiState.categories
                        .associateBy {
                            it.slug
                        }

                val orderedSlugs =
                    orderedItems
                        .map {
                            it.slug
                                .trim()
                        }
                        .filter {
                            it.isNotBlank()
                        }

                val fixedStart =
                    currentBySlug["all"]

                val fixedEnd =
                    currentBySlug["collections"]

                val ordered =
                    orderedSlugs
                        .mapNotNull {
                            currentBySlug[it]
                        }

                val orderedSet =
                    orderedSlugs
                        .toSet()

                val remaining =
                    uiState.categories
                        .filter {
                            it.slug !in
                                orderedSet &&
                            it.slug !=
                                "all" &&
                            it.slug !=
                                "collections"
                        }

                uiState =
                    uiState.copy(
                        categories =
                            buildList {
                                fixedStart
                                    ?.let(
                                        ::add
                                    )

                                addAll(
                                    ordered
                                )

                                addAll(
                                    remaining
                                )

                                fixedEnd
                                    ?.let(
                                        ::add
                                    )
                            }
                    )
            }

            CatalogOrderKind.COLLECTIONS -> {
                val currentByUuid =
                    uiState.collections
                        .associateBy {
                            it.uuid
                        }

                val orderedCollections =
                    orderedItems
                        .asSequence()
                        .filter {
                            it.uuid
                                .isNotBlank()
                        }
                        .take(
                            20
                        )
                        .map {
                                item ->

                            currentByUuid[
                                item.uuid
                            ]
                                ?: CollectionUi(
                                    uuid =
                                        item.uuid,

                                    title =
                                        item.title,

                                    imageUrl =
                                        item.imageUrl,

                                    gradientColors =
                                        listOf(
                                            Color(
                                                0xFF202024
                                            ),
                                            Color(
                                                0xFF09090B
                                            )
                                        )
                                )
                        }
                        .toList()

                uiState =
                    uiState.copy(
                        collections =
                            orderedCollections
                    )
            }
        }

        Log.d(
            TAG,
            "Ordem do catálogo aplicada localmente. kind=${kind.apiValue} items=${orderedItems.size}"
        )
    }

    fun refreshContinueWatching() {
        if (isLoading) {
            Log.d(
                TAG,
                "Refresh ignorado: Home ainda está carregando."
            )
            return
        }

        if (isRefreshingContinueWatching) {
            Log.d(
                TAG,
                "Refresh ignorado: já existe atualização em andamento."
            )
            return
        }

        isRefreshingContinueWatching = true

        viewModelScope.launch {
            try {
                val continueWatching =
                    repository.getContinueWatching()

                uiState = uiState.copy(
                    continueWatching = continueWatching
                )

                val firstItem =
                    continueWatching.firstOrNull()

                Log.d(
                    TAG,
                    "Continue Assistindo atualizado. " +
                            "count=${continueWatching.size} " +
                            "first=" +
                            if (firstItem != null) {
                                "${firstItem.contentType}:" +
                                        "${firstItem.contentUuid} " +
                                        "position=${firstItem.positionSeconds}s"
                            } else {
                                "none"
                            }
                )

            } catch (exception: Exception) {
                errorMessage = exception.message

                Log.w(
                    TAG,
                    "Falha ao atualizar Continue Assistindo: " +
                            "${exception.message}"
                )

            } finally {
                isRefreshingContinueWatching = false
            }
        }
    }

    fun restartContinueWatching(
        item: ContinueWatchingUi,
        onSuccess: () -> Unit
    ) {
        val normalizedContentType =
            item.contentType.trim().lowercase()

        val normalizedContentUuid =
            item.contentUuid.trim()

        if (
            normalizedContentType !in setOf(
                "movie",
                "episode"
            ) ||
            normalizedContentUuid.isBlank()
        ) {
            Log.w(
                TAG,
                "Restart ignorado: conteúdo inválido. " +
                        "content=${item.contentType}:" +
                        "${item.contentUuid}"
            )
            return
        }

        if (restartingContentUuid != null) {
            Log.d(
                TAG,
                "Restart ignorado: já existe uma reinicialização em andamento."
            )
            return
        }

        restartingContentUuid =
            normalizedContentUuid

        errorMessage = null

        viewModelScope.launch {
            try {
                val deletedCount =
                    watchingProgressRepository.resetProgress(
                        contentType = normalizedContentType,
                        contentUuid = normalizedContentUuid
                    )

                uiState = uiState.copy(
                    continueWatching =
                        uiState.continueWatching.filterNot { current ->
                            current.contentType
                                .trim()
                                .lowercase() == normalizedContentType &&
                                    current.contentUuid
                                        .trim() == normalizedContentUuid
                        }
                )

                Log.d(
                    TAG,
                    "Progresso reiniciado. " +
                            "content=$normalizedContentType:" +
                            "$normalizedContentUuid " +
                            "deleted=$deletedCount"
                )

                onSuccess()

            } catch (exception: Exception) {
                errorMessage =
                    exception.message
                        ?: "Não foi possível reiniciar o conteúdo."

                Log.w(
                    TAG,
                    "Falha ao reiniciar progresso. " +
                            "content=$normalizedContentType:" +
                            "$normalizedContentUuid " +
                            "error=${exception.message}"
                )

            } finally {
                restartingContentUuid = null
            }
        }
    }

    private companion object {
        const val TAG = "LaranjadaContinue"
    }
}
