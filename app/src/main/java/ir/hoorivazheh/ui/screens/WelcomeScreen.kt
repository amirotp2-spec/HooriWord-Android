package ir.hoorivazheh.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hoorivazheh.ui.components.StarFieldBackdrop
import ir.hoorivazheh.ui.components.TactileButton
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun WelcomeScreen(
    reducedMotion: Boolean,
    onToggleReducedMotion: () -> Unit,
    onStart: () -> Unit,
) {
    val floatOffset = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "emblem_float")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = -8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "float_y",
        )
        anim
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Surface)
            .systemBarsPadding(),
    ) {
        StarFieldBackdrop(dense = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: version + reduced motion toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "نسخه ۱.۰",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.OnSurfaceVariant,
                )

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (reducedMotion) AppColors.PrimaryContainer else AppColors.SurfaceContainer)
                        .border(
                            width = 1.dp,
                            color = if (reducedMotion) AppColors.Primary else AppColors.Outline,
                            shape = CircleShape,
                        )
                        .clickable(onClick = onToggleReducedMotion)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MotionPhotosOff,
                        contentDescription = null,
                        tint = AppColors.Primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "کاهش حرکت",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (reducedMotion) AppColors.OnPrimaryContainer else AppColors.OnSurfaceVariant,
                    )
                }
            }

            // Center hero: glowing Persian letter tile + mandatory exact greeting
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Box(
                    modifier = Modifier.offset(y = floatOffset.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(AppColors.Secondary.copy(alpha = 0.85f), Color.Transparent)
                                )
                            )
                    )

                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(AppColors.TertiaryContainer),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(AppColors.Tertiary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(2.dp, AppColors.OnTertiary.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "ح",
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AppColors.OnTertiary,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-6).dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(AppColors.Primary)
                                .border(2.dp, AppColors.Surface, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AppColors.OnPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "حوری‌واژه",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.Primary,
                    )
                    Text(
                        text = "سلام حوری خوش اومدی",
                        style = MaterialTheme.typography.displayLarge,
                        color = AppColors.OnSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "با حروف بازی کن، کلمه بساز",
                        style = MaterialTheme.typography.bodyLarge,
                        color = AppColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Bottom primary CTA
            Column(modifier = Modifier.fillMaxWidth()) {
                TactileButton(
                    text = "شروع بازی",
                    onClick = onStart,
                    trailingIcon = Icons.Rounded.ArrowBack,
                    height = 56.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
