package ir.hoorivazheh.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Cottage
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.hoorivazheh.data.PersianUtils
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun CoinBadge(coins: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(AppColors.SurfaceContainer)
            .border(1.dp, AppColors.Tertiary, CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Stars,
            contentDescription = null,
            tint = AppColors.Tertiary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = PersianUtils.toPersianDigits(coins),
            style = MaterialTheme.typography.labelMedium,
            color = AppColors.Tertiary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(AppColors.SurfaceContainer)
            .border(1.dp, AppColors.Outline, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = AppColors.OnSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = AppColors.Primary,
    bevelColor: Color = AppColors.PrimaryContainer,
    contentColor: Color = AppColors.OnPrimary,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    borderColor: Color? = null,
    enabled: Boolean = true,
    height: Dp = 54.dp,
) {
    val shape = RoundedCornerShape(16.dp)
    val bgAlpha = if (enabled) 1f else 0.45f
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(bevelColor.copy(alpha = bgAlpha))
            .then(if (borderColor != null) Modifier.border(1.dp, borderColor.copy(alpha = bgAlpha), shape) else Modifier)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(containerColor.copy(alpha = bgAlpha))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = bgAlpha),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor.copy(alpha = bgAlpha),
                maxLines = 1,
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = bgAlpha),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun StarFieldBackdrop(dense: Boolean = false, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF30205D).copy(alpha = if (dense) 0.85f else 0.55f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.24f),
                radius = size.maxDimension * 0.55f,
            )
        )
        val alpha = if (dense) 0.8f else 0.45f
        val stars = listOf(
            Triple(0.14f, 0.13f, AppColors.Tertiary),
            Triple(0.84f, 0.10f, AppColors.Primary),
            Triple(0.75f, 0.26f, AppColors.OnSurface),
            Triple(0.20f, 0.31f, AppColors.Primary),
            Triple(0.88f, 0.43f, AppColors.Tertiary),
            Triple(0.11f, 0.58f, AppColors.OnSurface),
            Triple(0.52f, 0.18f, AppColors.OnSurface),
            Triple(0.30f, 0.78f, AppColors.Tertiary),
            Triple(0.80f, 0.75f, AppColors.Primary),
        )
        for ((fx, fy, color) in stars) {
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = 3.5f,
                center = Offset(size.width * fx, size.height * fy),
            )
        }
        if (dense) {
            drawCircle(
                color = AppColors.Tertiary.copy(alpha = 0.75f),
                radius = 5f,
                center = Offset(size.width * 0.5f, size.height * 0.08f),
            )
            drawCircle(
                color = AppColors.Primary.copy(alpha = 0.65f),
                radius = 4f,
                center = Offset(size.width * 0.18f, size.height * 0.44f),
            )
        }
    }
}

@Composable
fun ChapterIllustration(
    paletteIndex: Int,
    variant: Int,
    modifier: Modifier = Modifier,
) {
    val palettes = listOf(
        Triple(Color(0xFF30205D), Color(0xFF005048), Color(0xFF35D9C5)),
        Triple(Color(0xFF1E254D), Color(0xFF2A2F48), Color(0xFF35D9C5)),
        Triple(Color(0xFF12294A), Color(0xFF005048), Color(0xFF35D9C5)),
        Triple(Color(0xFF1B2D3E), Color(0xFF005048), Color(0xFF35D9C5)),
        Triple(Color(0xFF352562), Color(0xFF2A2F48), Color(0xFFFFC857)),
    )
    val (sky, frontHill, accent) = palettes[paletteIndex % palettes.size]
    val orb = if (paletteIndex == 1) Color(0xFFB4FFF1) else AppColors.Tertiary
    val v = variant % 4

    Canvas(modifier = modifier.fillMaxWidth()) {
        val w = size.width
        val h = size.height
        drawRect(color = sky)

        val moonX = if (v == 1) w * 0.22f else w * 0.80f
        val moonY = h * 0.26f
        drawCircle(color = orb.copy(alpha = 0.18f), radius = h * 0.21f, center = Offset(moonX, moonY))
        drawCircle(color = orb.copy(alpha = 0.92f), radius = h * 0.14f, center = Offset(moonX, moonY))

        val backPath = Path().apply {
            moveTo(0f, h * 0.80f)
            cubicTo(w * 0.20f, h * 0.62f, w * 0.42f, h * 0.72f, w * 0.60f, h * 0.76f)
            cubicTo(w * 0.78f, h * 0.80f, w * 0.88f, h * 0.66f, w, h * 0.72f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backPath, color = AppColors.SurfaceContainerLow)

        val frontPath = Path().apply {
            moveTo(0f, h * 0.87f)
            cubicTo(w * 0.24f, h * 0.77f, w * 0.48f, h * 0.86f, w * 0.68f, h * 0.80f)
            cubicTo(w * 0.82f, h * 0.77f, w * 0.92f, h * 0.82f, w, h * 0.84f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontPath, color = frontHill)

        when (v) {
            0 -> {
                drawCircle(color = accent.copy(alpha = 0.25f), radius = h * 0.16f, center = Offset(w * 0.26f, h * 0.64f))
                drawCircle(color = accent.copy(alpha = 0.85f), radius = h * 0.105f, center = Offset(w * 0.26f, h * 0.64f))
                drawRoundRect(
                    color = orb,
                    topLeft = Offset(w * 0.26f - 4f, h * 0.71f),
                    size = Size(8f, h * 0.15f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                drawCircle(color = accent.copy(alpha = 0.65f), radius = h * 0.08f, center = Offset(w * 0.38f, h * 0.70f))
            }
            1 -> {
                drawLine(accent.copy(alpha = 0.55f), Offset(w * 0.46f, h * 0.12f), Offset(w * 0.42f, h * 0.30f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(accent.copy(alpha = 0.45f), Offset(w * 0.60f, h * 0.20f), Offset(w * 0.56f, h * 0.38f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(orb.copy(alpha = 0.40f), Offset(w * 0.74f, h * 0.14f), Offset(w * 0.70f, h * 0.32f), strokeWidth = 3f, cap = StrokeCap.Round)
            }
            2 -> {
                val wave1 = Path().apply {
                    moveTo(w * 0.08f, h * 0.89f)
                    quadraticTo(w * 0.22f, h * 0.82f, w * 0.36f, h * 0.89f)
                }
                val wave2 = Path().apply {
                    moveTo(w * 0.48f, h * 0.90f)
                    quadraticTo(w * 0.62f, h * 0.83f, w * 0.76f, h * 0.90f)
                }
                drawPath(wave1, color = accent.copy(alpha = 0.65f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f, cap = StrokeCap.Round))
                drawPath(wave2, color = accent.copy(alpha = 0.55f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f, cap = StrokeCap.Round))
            }
            else -> {
                val pine = Path().apply {
                    moveTo(w * 0.20f, h * 0.81f)
                    lineTo(w * 0.26f, h * 0.52f)
                    lineTo(w * 0.32f, h * 0.81f)
                    close()
                }
                drawPath(pine, color = accent.copy(alpha = 0.80f))
                val pine2 = Path().apply {
                    moveTo(w * 0.68f, h * 0.82f)
                    lineTo(w * 0.74f, h * 0.56f)
                    lineTo(w * 0.80f, h * 0.82f)
                    close()
                }
                drawPath(pine2, color = accent.copy(alpha = 0.62f))
            }
        }

        drawCircle(color = AppColors.OnSurface, radius = 3f, center = Offset(w * 0.15f, h * 0.27f))
        drawCircle(color = orb, radius = 3f, center = Offset(w * 0.45f, h * 0.19f))
        drawCircle(color = AppColors.OnSurface, radius = 2.5f, center = Offset(w * 0.59f, h * 0.35f))
    }
}

fun chapterIconForKey(key: String): ImageVector = when (key) {
    "eco" -> Icons.Rounded.Eco
    "water_drop" -> Icons.Rounded.WaterDrop
    "waves" -> Icons.Rounded.Waves
    "forest" -> Icons.Rounded.Forest
    "nights_stay" -> Icons.Rounded.NightsStay
    "location_city" -> Icons.Rounded.LocationCity
    "spa" -> Icons.Rounded.Spa
    "landscape" -> Icons.Rounded.Landscape
    "park" -> Icons.Rounded.Park
    "cloud" -> Icons.Rounded.Cloud
    "star" -> Icons.Rounded.Star
    "beach_access" -> Icons.Rounded.BeachAccess
    "terrain" -> Icons.Rounded.Terrain
    "air" -> Icons.Rounded.Air
    "wb_sunny" -> Icons.Rounded.WbSunny
    "local_florist" -> Icons.Rounded.LocalFlorist
    "architecture" -> Icons.Rounded.Architecture
    "dark_mode" -> Icons.Rounded.DarkMode
    "sailing" -> Icons.Rounded.Sailing
    "bedtime" -> Icons.Rounded.Bedtime
    "cottage" -> Icons.Rounded.Cottage
    "light_mode" -> Icons.Rounded.LightMode
    "flight" -> Icons.Rounded.Flight
    "wb_twilight" -> Icons.Rounded.WbTwilight
    "auto_awesome" -> Icons.Rounded.AutoAwesome
    "emoji_events" -> Icons.Rounded.EmojiEvents
    else -> Icons.Rounded.Eco
}
