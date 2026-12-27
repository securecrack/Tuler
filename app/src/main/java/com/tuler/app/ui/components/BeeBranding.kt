package com.tuler.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuler.app.R
import com.tuler.app.data.model.Platform
import com.tuler.app.ui.theme.HiveMuted
import com.tuler.app.ui.theme.HoneyGold
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun BeeLogo(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Image(
        painter = painterResource(R.drawable.ic_bee_logo),
        contentDescription = "Tuler honey bee logo",
        modifier = modifier.size(size),
    )
}

@Composable
fun BeeMascot(modifier: Modifier = Modifier, size: Dp = 72.dp) {
    Image(
        painter = painterResource(R.drawable.ic_bee),
        contentDescription = "Tuler bee",
        modifier = modifier.size(size),
    )
}

@Composable
fun TulerBrandRow(subtitle: String? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        BeeLogo(size = 42.dp)
        Spacer(Modifier.width(10.dp))
        androidx.compose.foundation.layout.Column {
            Text(
                text = "TULER",
                color = HoneyGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
            )
            if (subtitle != null) {
                Text(text = subtitle, color = HiveMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PlatformBadge(platform: Platform, modifier: Modifier = Modifier) {
    val accent = Color(platform.accentHex)
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = platform.label,
            color = accent,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Decorative honeycomb outline pattern used behind empty states and headers. */
@Composable
fun HoneycombBackdrop(modifier: Modifier = Modifier, alpha: Float = 0.10f) {
    val lineColor = HoneyGold.copy(alpha = alpha)
    Canvas(modifier = modifier.fillMaxSize()) {
        val radius = 42.dp.toPx()
        val dx = radius * 1.5f
        val dy = sqrt(3f) * radius
        var col = 0
        var x = -radius
        while (x < size.width + radius) {
            var row = 0
            var y = if (col % 2 == 0) -dy / 2 else 0f
            while (y < size.height + dy) {
                val path = Path()
                for (i in 0..6) {
                    val angle = Math.toRadians((60 * i).toDouble())
                    val px = x + radius * cos(angle).toFloat()
                    val py = y + radius * sin(angle).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                drawPath(path, lineColor, style = Stroke(width = 1.5.dp.toPx()))
                y += dy
                row++
            }
            x += dx
            col++
        }
    }
}

@Composable
fun BeeLoadingBadge(modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(HoneyGold.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        val painter: Painter = painterResource(R.drawable.ic_bee)
        Image(painter = painter, contentDescription = "Loading", modifier = Modifier.size(size * 0.7f))
    }
}
