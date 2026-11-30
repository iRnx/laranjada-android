package com.rnx.laranjada.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rnx.laranjada.feature.home.CollectionUi

@Composable
fun CollectionsSection(
    collections: List<CollectionUi>,
    modifier: Modifier = Modifier,
    onCollectionClick: (CollectionUi) -> Unit = {},
    onCollectionLongClick: (CollectionUi) -> Unit = {}
) {
    if (collections.isEmpty()) {
        return
    }

    BoxWithConstraints(
        modifier =
            modifier.fillMaxWidth()
    ) {
        val containerWidth =
            maxWidth

        val isTablet =
            containerWidth >=
                    600.dp

        val isExpandedTablet =
            containerWidth >=
                    840.dp

        /*
         * Mantém a mesma densidade visual do grid antigo:
         * celular = 2 cards visíveis,
         * tablet = 3,
         * tablet expandido = 4.
         *
         * A diferença é que agora a Home mostra
         * uma única faixa horizontal rolável.
         */
        val visibleCards =
            when {
                isExpandedTablet ->
                    4

                isTablet ->
                    3

                else ->
                    2
            }

        val horizontalPadding =
            if (isTablet) {
                28.dp
            } else {
                18.dp
            }

        val horizontalSpacing =
            when {
                isExpandedTablet ->
                    16.dp

                isTablet ->
                    14.dp

                else ->
                    14.dp
            }

        val availableWidth =
            containerWidth -
                    (horizontalPadding * 2f) -
                    (
                        horizontalSpacing *
                                (visibleCards - 1).toFloat()
                    )

        val cardWidth =
            availableWidth /
                    visibleCards.toFloat()

        Column(
            modifier =
                Modifier.fillMaxWidth()
        ) {
            SectionHeader(
                title =
                    "Coleções",

                modifier =
                    Modifier.padding(
                        horizontal =
                            horizontalPadding
                    )
            )

            Spacer(
                modifier =
                    Modifier.height(
                        if (isTablet) {
                            12.dp
                        } else {
                            8.dp
                        }
                    )
            )

            LazyRow(
                modifier =
                    Modifier.fillMaxWidth(),

                contentPadding =
                    PaddingValues(
                        horizontal =
                            horizontalPadding
                    ),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        horizontalSpacing
                    )
            ) {
                items(
                    items =
                        collections,

                    key = {
                            collection ->

                        collection.uuid
                    }
                ) {
                        collection ->

                    CollectionCard(
                        collection =
                            collection,

                        modifier =
                            Modifier.width(
                                cardWidth
                            ),

                        onClick = {
                            onCollectionClick(
                                collection
                            )
                        },

                        onLongClick = {
                            onCollectionLongClick(
                                collection
                            )
                        }
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(
                        if (isTablet) {
                            14.dp
                        } else {
                            12.dp
                        }
                    )
            )
        }
    }
}
