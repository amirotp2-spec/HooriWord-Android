package ir.hoorivazheh.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.hoorivazheh.data.CompletionSummary
import ir.hoorivazheh.data.PersianUtils
import ir.hoorivazheh.ui.components.TactileButton
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun CompletionScreen(
    summary: CompletionSummary,
    onNextLevel: () -> Unit,
    onBackToMap: () -> Unit,
) {
    val totalEarned = summary.coinsEarned + summary.chapterBonus

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Surface)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        // Confetti backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(AppColors.Tertiary, Offset(size.width * 0.14f, size.height * 0.15f), Size(22f, 12f))
            drawRect(AppColors.Primary, Offset(size.width * 0.80f, size.height * 0.18f), Size(22f, 12f))
            drawCircle(AppColors.Primary, radius = 9f, center = Offset(size.width * 0.22f, size.height * 0.26f))
            drawCircle(AppColors.Tertiary, radius = 9f, center = Offset(size.width * 0.78f, size.height * 0.29f))
            drawRect(AppColors.Tertiary, Offset(size.width * 0.18f, size.height * 0.76f), Size(20f, 12f))
            drawRect(AppColors.Primary, Offset(size.width * 0.76f, size.height * 0.73f), Size(20f, 12f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(AppColors.SurfaceContainer)
                .border(1.dp, AppColors.Tertiary.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Gold Emblem
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(AppColors.TertiaryContainer),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 5.dp)
                        .clip(CircleShape)
                        .background(AppColors.Tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AppColors.OnTertiary,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "مرحله ${PersianUtils.toPersianDigits(summary.levelNumber)} • ${summary.chapterTitle}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AppColors.Primary,
                )
                Text(
                    text = if (summary.chapterCompleted) {
                        "فوق‌العاده! فصل ${PersianUtils.toPersianDigits(summary.chapterId)} کامل شد"
                    } else {
                        "آفرین! مرحله رو تموم کردی"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = AppColors.OnSurface,
                    textAlign = TextAlign.Center,
                )
            }

            // Earned Coins Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AppColors.SurfaceContainerLow)
                    .border(1.dp, AppColors.Outline, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (summary.isFirstCompletion) "سکه‌های دریافتی" else "تکمیل دوباره مرحله",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppColors.OnSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = null,
                        tint = AppColors.Tertiary,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = if (totalEarned > 0) "+${PersianUtils.toPersianDigits(totalEarned)}" else "۰",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppColors.Tertiary,
                    )
                }
            }

            if (summary.isFirstCompletion) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppColors.Secondary.copy(alpha = 0.8f))
                        .border(1.dp, AppColors.SecondaryContainer, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AppColors.Tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (summary.chapterCompleted) {
                            " فصل ${PersianUtils.toPersianDigits(summary.chapterId + 1)} باز شد (+${PersianUtils.toPersianDigits(summary.chapterBonus)} سکه جایزه)"
                        } else {
                            " مرحله ${PersianUtils.toPersianDigits(summary.nextLevelNumber)} باز شد"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = AppColors.OnSecondary,
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TactileButton(
                    text = "مرحله بعد",
                    onClick = onNextLevel,
                    trailingIcon = Icons.Rounded.ArrowBack,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
                TactileButton(
                    text = "بازگشت به نقشه",
                    onClick = onBackToMap,
                    containerColor = AppColors.Secondary,
                    bevelColor = AppColors.SurfaceContainerLow,
                    contentColor = AppColors.OnSecondary,
                    borderColor = AppColors.SecondaryContainer,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
