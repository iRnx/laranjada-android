package com.rnx.laranjada.feature.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rnx.laranjada.data.remote.api.CatalogOrderApiException
import com.rnx.laranjada.data.remote.api.CatalogOrderItem
import com.rnx.laranjada.data.remote.api.CatalogOrderKind
import com.rnx.laranjada.data.remote.api.CatalogPreferencesApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class CatalogOrderUiState(
    val visible: Boolean = false,
    val kind: CatalogOrderKind = CatalogOrderKind.CATEGORIES,
    val profileUuid: String = "",
    val originalOrder: List<String> = emptyList(),
    val editableItems: List<CatalogOrderItem> = emptyList(),
    val focusedOrderKey: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorCode: String = "",
    val errorMessage: String = ""
) {
    val hasChanges: Boolean
        get() =
            editableItems.map {
                it.orderKey
            } != originalOrder
}

class CatalogOrderViewModel : ViewModel() {

    var state by mutableStateOf(
        CatalogOrderUiState()
    )
        private set

    private var requestJob: Job? = null

    fun open(
        kind: CatalogOrderKind,
        originKey: String
    ) {
        requestJob?.cancel()

        state =
            CatalogOrderUiState(
                visible = true,
                kind = kind,
                focusedOrderKey = originKey,
                isLoading = true
            )

        requestJob =
            viewModelScope.launch {
                try {
                    val snapshot =
                        CatalogPreferencesApiService
                            .getOrder(kind)

                    val focusKey =
                        originKey
                            .takeIf { key ->
                                snapshot.items.any {
                                    it.orderKey == key ||
                                        it.slug == key ||
                                        it.uuid == key
                                }
                            }
                            ?.let { key ->
                                snapshot.items
                                    .first {
                                        it.orderKey == key ||
                                            it.slug == key ||
                                            it.uuid == key
                                    }
                                    .orderKey
                            }
                            ?: snapshot.items
                                .firstOrNull()
                                ?.orderKey
                                .orEmpty()

                    state =
                        state.copy(
                            profileUuid =
                                snapshot.profileUuid,
                            originalOrder =
                                snapshot.originalOrder.toList(),
                            editableItems =
                                snapshot.items.toList(),
                            focusedOrderKey =
                                focusKey,
                            isLoading = false,
                            errorCode = "",
                            errorMessage = ""
                        )

                    requestJob = null

                } catch (
                    cancelled: CancellationException
                ) {
                    throw cancelled

                } catch (
                    error: Exception
                ) {
                    requestJob = null

                    state =
                        state.copy(
                            isLoading = false,
                            errorCode =
                                (error as? CatalogOrderApiException)
                                    ?.code
                                    .orEmpty(),
                            errorMessage =
                                error.message
                                    ?: "Não foi possível carregar a ordem."
                        )
                }
            }
    }

    fun retry() {
        val current = state
        if (!current.visible) return

        open(
            kind = current.kind,
            originKey = current.focusedOrderKey
        )
    }

    fun focus(
        orderKey: String
    ) {
        if (
            state.isSaving ||
            state.isLoading
        ) {
            return
        }

        state =
            state.copy(
                focusedOrderKey = orderKey
            )
    }

    fun moveItem(
        orderKey: String,
        direction: Int
    ) {
        if (
            direction == 0 ||
            state.isSaving ||
            state.isLoading
        ) {
            return
        }

        val current =
            state.editableItems

        val fromIndex =
            current.indexOfFirst {
                it.orderKey == orderKey
            }

        if (fromIndex !in current.indices) {
            return
        }

        val toIndex =
            fromIndex + direction

        if (toIndex !in current.indices) {
            return
        }

        val updated =
            current.toMutableList()

        val moved =
            updated.removeAt(
                fromIndex
            )

        updated.add(
            toIndex,
            moved
        )

        state =
            state.copy(
                editableItems =
                    updated.mapIndexed {
                            index,
                            item ->
                        item.copy(
                            position = index + 1
                        )
                    },
                focusedOrderKey =
                    orderKey,
                errorCode = "",
                errorMessage = ""
            )
    }

    fun close() {
        requestJob?.cancel()
        requestJob = null

        state =
            CatalogOrderUiState()
    }

    fun save(
        onSaved: (
            CatalogOrderKind,
            List<CatalogOrderItem>
        ) -> Unit
    ) {
        val current = state

        if (
            current.isSaving ||
            current.isLoading ||
            current.profileUuid.isBlank()
        ) {
            return
        }

        if (!current.hasChanges) {
            val savedKind =
                current.kind

            val savedItems =
                current.editableItems
                    .toList()

            close()

            onSaved(
                savedKind,
                savedItems
            )

            return
        }

        val order =
            current.editableItems
                .map {
                    it.orderKey
                }

        if (order.isEmpty()) {
            state =
                state.copy(
                    errorCode = "invalid_order",
                    errorMessage =
                        "Não há itens para salvar."
                )
            return
        }

        state =
            state.copy(
                isSaving = true,
                errorCode = "",
                errorMessage = ""
            )

        requestJob?.cancel()

        requestJob =
            viewModelScope.launch {
                try {
                    CatalogPreferencesApiService
                        .saveOrder(
                            kind = current.kind,
                            profileUuid = current.profileUuid,
                            originalOrder =
                                current.originalOrder.toList(),
                            order = order
                        )

                    val savedKind =
                        current.kind

                    val savedItems =
                        current.editableItems
                            .toList()

                    requestJob = null
                    state =
                        CatalogOrderUiState()

                    onSaved(
                        savedKind,
                        savedItems
                    )

                } catch (
                    cancelled: CancellationException
                ) {
                    throw cancelled

                } catch (
                    error: Exception
                ) {
                    requestJob = null

                    val apiError =
                        error as?
                            CatalogOrderApiException

                    state =
                        state.copy(
                            isSaving = false,
                            errorCode =
                                apiError
                                    ?.code
                                    .orEmpty(),
                            errorMessage =
                                when (
                                    apiError
                                        ?.code
                                ) {
                                    "order_conflict" ->
                                        "A ordem foi alterada em outro dispositivo. Atualize os dados e tente novamente."

                                    "profile_changed" ->
                                        "O perfil foi alterado. Feche este organizador e abra novamente."

                                    else ->
                                        error.message
                                            ?: "Não foi possível salvar a ordem."
                                }
                        )
                }
            }
    }
}
