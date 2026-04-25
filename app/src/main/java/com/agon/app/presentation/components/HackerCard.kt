package com.agon.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.agon.app.presentation.theme.HackerBackground
import com.agon.app.presentation.theme.HackerBorder
import com.agon.app.presentation.theme.HackerPrimary
import com.agon.app.presentation.theme.HackerSurface
import androidx.compose.material3.Surface

@Composable
fun HackerPanel(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    content: @Composable () -> Unit,
) {
    val borderGrad = Brush.linearGradient(
        listOf(
            HackerPrimary.copy(0.55f),
            HackerBorder,
            HackerPrimary.copy(0.2f),
        ),
    )
    Surface(
        modifier = modifier
            .shadow(10.dp, shape, spotColor = HackerPrimary.copy(0.28f))
            .border(1.dp, borderGrad, shape)
            .background(HackerBackground.copy(0.4f), shape),
        shape = shape,
        color = HackerSurface,
    ) {
        content()
    }
}

@Composable
fun HackerSubCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .border(1.dp, HackerBorder.copy(0.6f), shape),
        shape = shape,
        color = HackerBackground.copy(0.55f),
    ) {
        content()
    }
}
