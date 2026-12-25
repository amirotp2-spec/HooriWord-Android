package ir.hoorivazheh.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hoorivazheh.data.ChapterInfo
import ir.hoorivazheh.data.Chapters
import ir.hoorivazheh.data.PersianUtils
import ir.hoorivazheh.ui.components.ChapterIllustration
import ir.hoorivazheh.ui.components.CoinBadge
import ir.hoorivazheh.ui.components.RoundIconButton
import ir.hoorivazheh.ui.components.StarFieldBackdrop
import ir.hoorivazheh.ui.components.TactileButton
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun HomeScreen(
    coins: Int,
    currentLevel: Int,
    chapter: ChapterInfo,
    completedInChapter: Int,
    hasStarted: Boolean,
    onPlay: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCurrentChapterMap: () -> Unit,
) {
    val progressFraction = (completedInChapter.toFloat() / Chapters.LEVELS_PER_CHAPTER).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Surface)
            .systemBarsPadding(),
    ) {
        StarFieldBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.TertiaryContainer),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.Tertiary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "ح",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AppColors.OnTertiary,
                            )
                        }
                    }
                    Text(
                        text = "حوری‌واژه",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.OnSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CoinBadge(coins = coins)
                    RoundIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "تنظیمات",
                        onClick = onOpenSettings,
                    )
                }
            }

            // Main area
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "حوری‌واژه",
                        style = MaterialTheme.typography.displayLarge,
                        color = AppColors.OnSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "با حروف بازی کن، کلمه بساز",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                // Illustrated Chapter Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(AppColors.SurfaceContainer)
                        .border(1.dp, AppColors.Outline, RoundedCornerShape(28.dp))
                        .clickable(onClick = onOpenCurrentChapterMap),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp),
                    ) {
                        ChapterIllustration(
                            paletteIndex = chapter.paletteIndex,
                            variant = chapter.id - 1,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .clip(CircleShape)
                                .background(AppColors.Surface.copy(alpha = 0.85f))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "فصل ${PersianUtils.toPersianDigits(chapter.id)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.Tertiary,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AppColors.OnSurface,
                                )
                                Text(
                                    text = "مرحله فعلی: ${PersianUtils.toPersianDigits(currentLevel)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppColors.OnSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${PersianUtils.toPersianDigits(completedInChapter)} از ${PersianUtils.toPersianDigits(Chapters.LEVELS_PER_CHAPTER)} مرحله",
                                style = MaterialTheme.typography.labelMedium,
                                color = AppColors.Primary,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(AppColors.SurfaceContainerLow),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = progressFraction.coerceAtLeast(if (hasStarted) 0.03f else 0f))
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.Primary),
                            )
                        }
                    }
                }

                // Primary Play CTA
                TactileButton(
                    text = if (hasStarted) "ادامه بازی" else "شروع بازی",
                    onClick = onPlay,
                    leadingIcon = Icons.Rounded.PlayArrow,
                    height = 56.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Secondary navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TactileButton(
                    text = "فصل‌ها",
                    onClick = onOpenChapters,
                    containerColor = AppColors.Secondary,
                    bevelColor = AppColors.SurfaceContainerLow,
                    contentColor = AppColors.OnSecondary,
                    borderColor = AppColors.SecondaryContainer,
                    leadingIcon = Icons.Rounded.Map,
                    height = 50.dp,
                    modifier = Modifier.weight(1f),
                )
                TactileButton(
                    text = "راهنمای بازی",
                    onClick = onOpenHelp,
                    containerColor = AppColors.Secondary,
                    bevelColor = AppColors.SurfaceContainerLow,
                    contentColor = AppColors.OnSecondary,
                    borderColor = AppColors.SecondaryContainer,
                    leadingIcon = Icons.Rounded.Help,
                    height = 50.dp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
