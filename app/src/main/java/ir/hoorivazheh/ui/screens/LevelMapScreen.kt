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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.hoorivazheh.data.ChapterInfo
import ir.hoorivazheh.data.Chapters
import ir.hoorivazheh.data.PersianUtils
import ir.hoorivazheh.ui.components.CoinBadge
import ir.hoorivazheh.ui.components.RoundIconButton
import ir.hoorivazheh.ui.components.StarFieldBackdrop
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun LevelMapScreen(
    chapter: ChapterInfo,
    coins: Int,
    currentLevel: Int,
    completedLevels: Set<Int>,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
) {
    val levels = remember(chapter.id) { (chapter.endLevel downTo chapter.startLevel).toList() }
    val completedCount = (chapter.startLevel..chapter.endLevel).count { it in completedLevels }
    val progress = (completedCount.toFloat() / Chapters.LEVELS_PER_CHAPTER).coerceIn(0f, 1f)
    val listState = rememberLazyListState()

    LaunchedEffect(chapter.id, currentLevel) {
        val targetLevel = currentLevel.coerceIn(chapter.startLevel, chapter.endLevel)
        val targetIndex = levels.indexOf(targetLevel)
        if (targetIndex >= 0) {
            listState.scrollToItem((targetIndex - 2).coerceAtLeast(0))
        }
    }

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
                    modifier = Modifier.weight(1f),
                ) {
                    RoundIconButton(
                        icon = Icons.Rounded.ArrowForward,
                        contentDescription = "بازگشت",
                        onClick = onBack,
                    )
                    Column {
                        Text(
                            text = "فصل ${PersianUtils.toPersianDigits(chapter.id)} • ${chapter.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = AppColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${PersianUtils.toPersianDigits(completedCount)} از ${PersianUtils.toPersianDigits(Chapters.LEVELS_PER_CHAPTER)} مرحله تکمیل شده",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppColors.Primary,
                        )
                    }
                }
                CoinBadge(coins = coins)
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(AppColors.SurfaceContainerLow),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(AppColors.Primary),
                )
            }

            // Winding LazyColumn of all 100 levels in this chapter
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                itemsIndexed(levels, key = { _, lvl -> lvl }) { index, lvl ->
                    val isCompleted = lvl in completedLevels
                    val isCurrent = lvl == currentLevel
                    val isUnlocked = lvl <= currentLevel || isCompleted

                    val align = when (index % 4) {
                        0 -> Alignment.CenterStart
                        1 -> Alignment.Center
                        2 -> Alignment.CenterEnd
                        else -> Alignment.Center
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = align,
                    ) {
                        when {
                            isCurrent -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.clickable { onSelectLevel(lvl) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(AppColors.Tertiary)
                                            .padding(horizontal = 12.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "مرحله فعلی",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AppColors.OnTertiary,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.Tertiary.copy(alpha = 0.28f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(AppColors.TertiaryContainer),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(bottom = 4.dp)
                                                    .clip(CircleShape)
                                                    .background(AppColors.Tertiary),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = PersianUtils.toPersianDigits(lvl),
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = AppColors.OnTertiary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            isCompleted -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.clickable { onSelectLevel(lvl) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.Primary),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(bottom = 4.dp)
                                                .clip(CircleShape)
                                                .background(AppColors.PrimaryContainer),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "تکمیل شده",
                                                tint = AppColors.OnPrimaryContainer,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = PersianUtils.toPersianDigits(lvl),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AppColors.OnSurface,
                                    )
                                }
                            }
                            isUnlocked -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.clickable { onSelectLevel(lvl) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.SecondaryContainer),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(bottom = 4.dp)
                                                .clip(CircleShape)
                                                .background(AppColors.SurfaceContainerHigh),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = PersianUtils.toPersianDigits(lvl),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = AppColors.OnSurface,
                                            )
                                        }
                                    }
                                    Text(
                                        text = "مرحله ${PersianUtils.toPersianDigits(lvl)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AppColors.OnSurfaceVariant,
                                    )
                                }
                            }
                            else -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.alpha(0.6f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.SurfaceContainerLow)
                                            .border(2.dp, AppColors.Outline, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "قفل",
                                            tint = AppColors.OnSurfaceVariant,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Text(
                                        text = "مرحله ${PersianUtils.toPersianDigits(lvl)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AppColors.OnSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
