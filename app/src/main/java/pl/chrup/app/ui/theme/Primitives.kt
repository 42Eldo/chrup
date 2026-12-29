package pl.chrup.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    bgColor: Color = NeoBrutalTokens.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(NeoBrutalTokens.radius)
    Box(modifier = modifier) {
        // Twardy cień Neobrutalistyczny
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = NeoBrutalTokens.shadowOffset, y = NeoBrutalTokens.shadowOffset)
                .background(NeoBrutalTokens.ink, shape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(bgColor, shape)
                .border(NeoBrutalTokens.borderWidth, NeoBrutalTokens.ink, shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            content = content
        )
    }
}

@Composable
fun NeoDashedButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(NeoBrutalTokens.radius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White, shape)
            .border(2.dp, NeoBrutalTokens.ink, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}
