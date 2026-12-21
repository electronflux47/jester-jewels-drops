package com.siqqeha7.lezved.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.siqqeha7.lezved.core.theme.GlassHighlight
import com.siqqeha7.lezved.core.theme.GoldHairline
import com.siqqeha7.lezved.core.theme.SurfaceWarm

@Composable
fun GlassPlate(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    fill: Color = SurfaceWarm,
    borderColor: Color = GoldHairline,
    elevation: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = fill,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = elevation
    ) {
        Box {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(
                        Brush.verticalGradient(listOf(GlassHighlight, Color.Transparent))
                    )
            )
            content()
        }
    }
}
