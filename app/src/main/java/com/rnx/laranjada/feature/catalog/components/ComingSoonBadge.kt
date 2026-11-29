package com.rnx.laranjada.feature.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val ComingSoonBackgroundColor =
    Color(
        0xFFF3F3F5
    )

val ComingSoonContentColor =
    Color(
        0xFF121215
    )

@Composable
fun ComingSoonBadge(
    modifier: Modifier = Modifier
) {
    Box(
        modifier =
            modifier
                .background(
                    color =
                        ComingSoonBackgroundColor,

                    shape =
                        RoundedCornerShape(
                            5.dp
                        )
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
                "Em processamento",

            color =
                ComingSoonContentColor,

            fontSize =
                11.sp
        )
    }
}
