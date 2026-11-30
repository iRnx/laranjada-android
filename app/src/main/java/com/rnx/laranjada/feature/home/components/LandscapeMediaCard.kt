package com.rnx.laranjada.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.rnx.laranjada.feature.catalog.components.ComingSoonBadge
import com.rnx.laranjada.feature.catalog.components.ContentLockIcon
import com.rnx.laranjada.feature.home.MediaItemUi

@Composable
fun LandscapeMediaCard(
    item: MediaItemUi,
    modifier: Modifier = Modifier,

    /*
     * [ALTERAÇÃO]
     *
     * No celular o valor padrão continua
     * exatamente em 150dp.
     *
     * A Home passa um valor maior somente
     * quando estiver em largura de tablet.
     */
    cardWidth: Dp = 150.dp,

    onClick: () -> Unit = {}
) {
    val interactionSource =
        remember {
            MutableInteractionSource()
        }

    Box(
        modifier =
            modifier
                .width(
                    cardWidth
                )
                .aspectRatio(
                    16f / 9f
                )
                .clip(
                    RoundedCornerShape(
                        10.dp
                    )
                )
                .background(
                    Brush.linearGradient(
                        item.gradientColors
                    )
                )
                .clickable(
                    interactionSource =
                        interactionSource,

                    indication =
                        null,

                    onClick =
                        onClick
                )
    ) {
        AsyncImage(
            model =
                item.imageUrl,

            contentDescription =
                item.title,

            modifier =
                Modifier.matchParentSize(),

            contentScale =
                ContentScale.Crop
        )

        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    androidx.compose.ui.graphics.Color.Transparent,

                                    androidx.compose.ui.graphics.Color.Black.copy(
                                        alpha =
                                            0.10f
                                    )
                                )
                        )
                    )
        )

        when {
            item.comingSoon -> {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            androidx.compose.ui.graphics.Color.Black.copy(
                                alpha = 0.16f
                            )
                        )
                )

                val compactComingSoonBadge =
                    cardWidth <= 180.dp

                ComingSoonBadge(
                    modifier = Modifier
                        .align(
                            androidx.compose.ui.Alignment.BottomStart
                        )
                        .padding(
                            start =
                                if (compactComingSoonBadge) {
                                    6.dp
                                } else {
                                    8.dp
                                },

                            bottom =
                                if (compactComingSoonBadge) {
                                    4.dp
                                } else {
                                    8.dp
                                }
                        ),

                    compact =
                        compactComingSoonBadge
                )
            }

            item.locked -> {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            androidx.compose.ui.graphics.Color.Black.copy(
                                alpha = 0.20f
                            )
                        )
                )

                ContentLockIcon(
                    modifier = Modifier
                        .align(
                            androidx.compose.ui.Alignment.BottomStart
                        )
                        .padding(
                            start = 8.dp,
                            bottom = 8.dp
                        )
                )
            }
        }
    }
}