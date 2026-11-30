package com.rnx.laranjada.feature.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.rnx.laranjada.R
import com.rnx.laranjada.data.remote.api.CatalogOrderItem
import com.rnx.laranjada.data.remote.api.CatalogOrderKind

private val OrderSurface = Color(0xFF171719)
private val OrderCardSurface = Color(0xFF242426)
private val OrderMuted = Color(0xFFAAAAB0)
private val OrderError = Color(0xFFFFB0A0)

@Composable
fun CatalogOrderDialog(
    state: CatalogOrderUiState,
    onMoveItem: (String, Int) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    if (!state.visible) {
        return
    }

    Dialog(
        onDismissRequest = {
            if (!state.isSaving) {
                onCancel()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !state.isSaving,
            dismissOnClickOutside = !state.isSaving,
            usePlatformDefaultWidth = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(
                        alpha = 0.72f
                    )
                )
                .padding(
                    horizontal = 16.dp,
                    vertical = 28.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            val dialogMaxWidth =
                maxWidth

            val columns =
                when {
                    dialogMaxWidth >= 840.dp -> 4
                    dialogMaxWidth >= 600.dp -> 3
                    else -> 2
                }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(
                        max = 980.dp
                    )
                    .clip(
                        RoundedCornerShape(
                            18.dp
                        )
                    )
                    .background(
                        OrderSurface
                    )
                    .padding(
                        18.dp
                    )
            ) {
                Text(
                    text =
                        if (
                            state.kind ==
                            CatalogOrderKind.CATEGORIES
                        ) {
                            "Organizar categorias"
                        } else {
                            "Organizar coleções"
                        },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )

                Text(
                    text =
                        "Toque nas setas para alterar a posição. A ordem só será salva quando você confirmar.",
                    color = OrderMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp
                        )
                )

                HorizontalDivider(
                    color =
                        Color.White.copy(
                            alpha = 0.10f
                        )
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp
                        )
                )

                when {
                    state.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(
                                    260.dp
                                ),
                            contentAlignment =
                                Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color =
                                    Color.White
                            )
                        }
                    }

                    state.editableItems.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(
                                    220.dp
                                ),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.Center
                        ) {
                            Text(
                                text =
                                    state.errorMessage
                                        .ifBlank {
                                            "Nenhum item foi carregado."
                                        },
                                color =
                                    if (
                                        state.errorMessage
                                            .isNotBlank()
                                    ) {
                                        OrderError
                                    } else {
                                        OrderMuted
                                    },
                                fontSize =
                                    14.sp
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(
                                        12.dp
                                    )
                            )

                            Button(
                                onClick =
                                    onRetry,
                                enabled =
                                    !state.isSaving
                            ) {
                                Text(
                                    text =
                                        "Tentar novamente"
                                )
                            }
                        }
                    }

                    else -> {
                        if (
                            state.kind ==
                            CatalogOrderKind.COLLECTIONS
                        ) {
                            val visibleCards =
                                if (
                                    dialogMaxWidth >=
                                    600.dp
                                ) {
                                    4
                                } else {
                                    2
                                }

                            val availableWidth =
                                dialogMaxWidth
                                    .coerceAtMost(
                                        980.dp
                                    ) -
                                    36.dp

                            val collectionCardWidth =
                                (
                                    availableWidth -
                                    (
                                        12.dp *
                                        (
                                            visibleCards -
                                            1
                                        ).toFloat()
                                    )
                                ) /
                                visibleCards.toFloat()

                            LazyRow(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(
                                            if (
                                                dialogMaxWidth >=
                                                600.dp
                                            ) {
                                                205.dp
                                            } else {
                                                190.dp
                                            }
                                        ),
                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        12.dp
                                    )
                            ) {
                                items(
                                    count =
                                        state.editableItems
                                            .size,
                                    key = {
                                            index ->

                                        state.editableItems[
                                            index
                                        ].orderKey
                                    }
                                ) {
                                        index ->

                                    val item =
                                        state.editableItems[
                                            index
                                        ]

                                    CatalogOrderCard(
                                        item =
                                            item,
                                        index =
                                            index,
                                        total =
                                            state.editableItems
                                                .size,
                                        kind =
                                            state.kind,
                                        busy =
                                            state.isSaving,
                                        modifier =
                                            Modifier.width(
                                                collectionCardWidth
                                            ),
                                        onMove = {
                                                direction ->

                                            onMoveItem(
                                                item.orderKey,
                                                direction
                                            )
                                        }
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns =
                                    GridCells.Fixed(
                                        columns
                                    ),
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .weight(
                                            1f,
                                            fill = false
                                        ),
                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        12.dp
                                    ),
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        12.dp
                                    )
                            ) {
                                itemsIndexed(
                                    items =
                                        state.editableItems,
                                    key = {
                                            _,
                                            item ->

                                        item.orderKey
                                    }
                                ) {
                                        index,
                                        item ->

                                    CatalogOrderCard(
                                        item =
                                            item,
                                        index =
                                            index,
                                        total =
                                            state.editableItems
                                                .size,
                                        kind =
                                            state.kind,
                                        busy =
                                            state.isSaving,
                                        onMove = {
                                                direction ->

                                            onMoveItem(
                                                item.orderKey,
                                                direction
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (
                    state.errorMessage
                        .isNotBlank() &&
                    state.editableItems
                        .isNotEmpty()
                ) {
                    Spacer(
                        modifier =
                            Modifier.height(
                                12.dp
                            )
                    )

                    Text(
                        text =
                            state.errorMessage,
                        color =
                            OrderError,
                        fontSize =
                            13.sp,
                        maxLines =
                            3,
                        overflow =
                            TextOverflow.Ellipsis
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp
                        )
                )

                HorizontalDivider(
                    color =
                        Color.White.copy(
                            alpha = 0.10f
                        )
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )

                Text(
                    text =
                        if (
                            state.hasChanges
                        ) {
                            "Alterações não salvas"
                        } else {
                            "Nenhuma alteração"
                        },
                    color =
                        OrderMuted,
                    fontSize =
                        13.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            10.dp
                        )
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            10.dp
                        )
                ) {
                    Button(
                        onClick =
                            onCancel,
                        enabled =
                            !state.isSaving,
                        modifier =
                            Modifier.weight(
                                1f
                            ),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    Color(0xFF2B2B2E),
                                contentColor =
                                    Color.White
                            )
                    ) {
                        Text(
                            text =
                                "Cancelar"
                        )
                    }

                    if (
                        state.errorCode ==
                        "order_conflict"
                    ) {
                        Button(
                            onClick =
                                onRetry,
                            enabled =
                                !state.isSaving,
                            modifier =
                                Modifier.weight(
                                    1f
                                ),
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        Color(0xFF2B2B2E),
                                    contentColor =
                                        Color.White
                                )
                        ) {
                            Text(
                                text =
                                    "Recarregar"
                            )
                        }
                    }

                    Button(
                        onClick =
                            onSave,
                        enabled =
                            !state.isSaving &&
                            !state.isLoading &&
                            state.editableItems
                                .isNotEmpty() &&
                            state.hasChanges,
                        modifier =
                            Modifier.weight(
                                1f
                            ),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    Color.White,
                                contentColor =
                                    Color.Black,
                                disabledContainerColor =
                                    Color.White.copy(
                                        alpha = 0.18f
                                    ),
                                disabledContentColor =
                                    Color.White.copy(
                                        alpha = 0.45f
                                    )
                            )
                    ) {
                        Text(
                            text =
                                if (
                                    state.isSaving
                                ) {
                                    "Salvando..."
                                } else {
                                    "Salvar ordem"
                                },
                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogOrderCard(
    item: CatalogOrderItem,
    index: Int,
    total: Int,
    kind: CatalogOrderKind,
    busy: Boolean,
    modifier: Modifier = Modifier,
    onMove: (Int) -> Unit
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        12.dp
                    )
                )
                .background(
                    OrderCardSurface
                )
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(
                        2f
                    )
                    .background(
                        Color(0xFF101012)
                    )
        ) {
            CatalogOrderArtwork(
                item =
                    item,
                kind =
                    kind,
                modifier =
                    Modifier.fillMaxSize()
            )

            Box(
                modifier =
                    Modifier
                        .align(
                            Alignment.TopStart
                        )
                        .padding(
                            8.dp
                        )
                        .clip(
                            RoundedCornerShape(
                                6.dp
                            )
                        )
                        .background(
                            Color(0xFFF3F3F5)
                        )
                        .padding(
                            horizontal =
                                8.dp,
                            vertical =
                                4.dp
                        )
            ) {
                Text(
                    text =
                        (index + 1)
                            .toString()
                            .padStart(
                                2,
                                '0'
                            ),
                    color =
                        Color(0xFF121215),
                    fontSize =
                        12.sp,
                    fontWeight =
                        FontWeight.Bold
                )
            }
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(
                        48.dp
                    )
                    .padding(
                        horizontal =
                            8.dp
                    ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            Text(
                text =
                    item.title,
                color =
                    Color.White,
                fontSize =
                    13.sp,
                fontWeight =
                    FontWeight.SemiBold,
                maxLines =
                    1,
                overflow =
                    TextOverflow.Ellipsis,
                modifier =
                    Modifier.weight(
                        1f
                    )
            )

            IconButton(
                onClick = {
                    onMove(
                        -1
                    )
                },
                enabled =
                    !busy &&
                    index > 0
            ) {
                Icon(
                    imageVector =
                        Icons.Rounded.ChevronLeft,
                    contentDescription =
                        "Mover para antes",
                    tint =
                        if (
                            !busy &&
                            index > 0
                        ) {
                            Color.White
                        } else {
                            Color.White.copy(
                                alpha = 0.20f
                            )
                        }
                )
            }

            IconButton(
                onClick = {
                    onMove(
                        1
                    )
                },
                enabled =
                    !busy &&
                    index <
                    total - 1
            ) {
                Icon(
                    imageVector =
                        Icons.Rounded.ChevronRight,
                    contentDescription =
                        "Mover para depois",
                    tint =
                        if (
                            !busy &&
                            index <
                            total - 1
                        ) {
                            Color.White
                        } else {
                            Color.White.copy(
                                alpha = 0.20f
                            )
                        }
                )
            }
        }
    }
}

@Composable
private fun CatalogOrderArtwork(
    item: CatalogOrderItem,
    kind: CatalogOrderKind,
    modifier: Modifier = Modifier
) {
    Box(
        modifier =
            modifier
                .background(
                    Color(0xFF101012)
                ),
        contentAlignment =
            Alignment.Center
    ) {
        if (
            kind ==
            CatalogOrderKind.CATEGORIES
        ) {
            categoryImageResource(
                item.slug
            )
                ?.let {
                        resource ->

                    Image(
                        painter =
                            painterResource(
                                resource
                            ),
                        contentDescription =
                            item.title,
                        modifier =
                            Modifier.fillMaxSize(),
                        contentScale =
                            ContentScale.Crop
                    )
                }
        } else if (
            item.imageUrl
                .isNotBlank()
        ) {
            AsyncImage(
                model =
                    item.imageUrl,
                contentDescription =
                    item.title,
                modifier =
                    Modifier.fillMaxSize(),
                contentScale =
                    ContentScale.Crop
            )
        }
    }
}

@DrawableRes
private fun categoryImageResource(
    slug: String
): Int? {
    return when (
        slug.trim()
            .lowercase()
    ) {
        "movies" ->
            R.drawable.movies_home

        "series" ->
            R.drawable.series_home

        "cartoons" ->
            R.drawable.desenhos_home

        "animes" ->
            R.drawable.animes_home

        "doramas" ->
            R.drawable.doramas_home

        "documentaries" ->
            R.drawable.documentarios_home

        "reality-shows" ->
            R.drawable.reality_show_home

        "soap-operas" ->
            R.drawable.novelas_home

        else ->
            null
    }
}
