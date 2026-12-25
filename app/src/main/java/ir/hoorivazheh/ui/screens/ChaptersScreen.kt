package ir.hoorivazheh.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.hoorivazheh.data.Chapters
import ir.hoorivazheh.data.PersianUtils
import ir.hoorivazheh.ui.components.CoinBadge
import ir.hoorivazheh.ui.components.RoundIconButton
import ir.hoorivazheh.ui.components.StarFieldBackdrop
import ir.hoorivazheh.ui.components.chapterIconForKey
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun ChaptersScreen(
    coins: Int,
    currentLevel: Int,
    completedLevels: Set<Int>,
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Surface)
            .systemBarsPadding(),
    ) {
        StarFieldBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RoundIconButton(
                        icon = Icons.Rounded.ArrowForward,
                        contentDescription = "بازگشت",
                        onClick = onBack,
                    )
                    Column {
                        Text(
                            text = "فصل‌ها",
                            style = MaterialTheme.typography.titleLarge,
                            color = AppColors.OnSurface,
                        )
                        Text(
                            text = "${PersianUtils.toPersianDigits(Chapters.TOTAL_CHAPTERS)} فصل • ${PersianUtils.toPersianDigits(Chapters.TOTAL_LEVELS)} مرحله",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppColors.OnSurfaceVariant,
                        )
                    }
                }
                CoinBadge(coins = coins)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(Chapters.all, key = { it.id }) { chapter ->
                    val completedCount = (chapter.startLevel..chapter.endLevel).count { it in completedLevels }
                    val isUnlocked = chapter.id == 1 || currentLevel >= chapter.startLevel
                    val isCompleted = completedCount >= Chapters.LEVELS_PER_CHAPTER
                    val progress = (completedCount.toFloat() / Chapters.LEVELS_PER_CHAPTER).coerceIn(0f, 1f)

                    if (!isUnlocked) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(0.75f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(AppColors.SurfaceContainerLow)
                                .border(1.dp, AppColors.OutlineVariant, RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(AppColors.SurfaceContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = chapterIconForKey(chapter.iconKey),
                                            contentDescription = null,
                                            tint = AppColors.OnSurfaceVariant,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "فصل ${PersianUtils.toPersianDigits(chapter.id)} • ${chapter.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AppColors.OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "۰ از ${PersianUtils.toPersianDigits(Chapters.LEVELS_PER_CHAPTER)} مرحله",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AppColors.OnSurfaceVariant,
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.SurfaceContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "قفل",
                                        tint = AppColors.OnSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Text(
                                text = "برای باز شدن، فصل ${PersianUtils.toPersianDigits(chapter.id - 1)} را کامل کنید",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.OnSurfaceVariant,
                            )
                        }
                    } else {
                        val cardBg = if (isCompleted) AppColors.SurfaceContainer else AppColors.SurfaceContainerHigh
                        val cardBorder = if (isCompleted) AppColors.Primary.copy(alpha = 0.55f) else AppColors.Tertiary.copy(alpha = 0.6f)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(cardBg)
                                .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                                .clickable { onSelectChapter(chapter.id) }
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (isCompleted) AppColors.PrimaryContainer else AppColors.Secondary)
                                            .then(
                                                if (!isCompleted) {
                                                    Modifier.border(1.dp, AppColors.Tertiary.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = chapterIconForKey(chapter.iconKey),
                                            contentDescription = null,
                                            tint = if (isCompleted) AppColors.OnPrimaryContainer else AppColors.Tertiary,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "فصل ${PersianUtils.toPersianDigits(chapter.id)} • ${chapter.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AppColors.OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${PersianUtils.toPersianDigits(completedCount)} از ${PersianUtils.toPersianDigits(Chapters.LEVELS_PER_CHAPTER)} مرحله",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isCompleted) AppColors.Primary else AppColors.OnSurfaceVariant,
                                        )
                                    }
                                }

                                if (isCompleted) {
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(AppColors.PrimaryContainer)
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = AppColors.OnPrimaryContainer,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "تکمیل شده",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AppColors.OnPrimaryContainer,
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(AppColors.TertiaryContainer)
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "در حال بازی",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AppColors.OnTertiaryContainer,
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.SurfaceContainerLow),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isCompleted) AppColors.Primary else AppColors.Tertiary),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
