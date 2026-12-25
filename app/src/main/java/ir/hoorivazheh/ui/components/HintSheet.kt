package ir.hoorivazheh.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.hoorivazheh.data.GameConstants
import ir.hoorivazheh.data.PersianUtils
import ir.hoorivazheh.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HintSheet(
    coins: Int,
    hasUnrevealedLetter: Boolean,
    hasUnsolvedWord: Boolean,
    onDismiss: () -> Unit,
    onRevealLetter: () -> Unit,
    onRevealWord: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val canRevealLetter = coins >= GameConstants.HINT_LETTER_COST && hasUnrevealedLetter
    val canRevealWord = coins >= GameConstants.HINT_WORD_COST && hasUnsolvedWord

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppColors.SurfaceContainer,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(48.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(AppColors.Outline)
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.TertiaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = AppColors.Tertiary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "راهنما",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AppColors.OnSurface,
                        )
                        Text(
                            text = "موجودی فعلی: ${PersianUtils.toPersianDigits(coins)} سکه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.OnSurfaceVariant,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceContainerHigh)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "بستن",
                        tint = AppColors.OnSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            HintOptionRow(
                icon = Icons.Rounded.Abc,
                iconBg = AppColors.PrimaryContainer,
                iconTint = AppColors.OnPrimaryContainer,
                title = "نمایش یک حرف",
                subtitle = "یک خانه خالی از جدول را روشن می‌کند",
                cost = GameConstants.HINT_LETTER_COST,
                borderColor = AppColors.Outline,
                enabled = canRevealLetter,
                onClick = onRevealLetter,
            )

            HintOptionRow(
                icon = Icons.Rounded.AutoFixHigh,
                iconBg = AppColors.Secondary,
                iconTint = AppColors.Tertiary,
                title = "نمایش یک کلمه",
                subtitle = "یک کلمه کامل را در جدول پیدا می‌کند",
                cost = GameConstants.HINT_WORD_COST,
                borderColor = AppColors.Tertiary.copy(alpha = 0.5f),
                enabled = canRevealWord,
                onClick = onRevealWord,
            )

            if (coins < GameConstants.HINT_LETTER_COST) {
                Text(
                    text = "سکه کافی نداری! با پیدا کردن کلمات اضافی یا اتمام مرحله سکه بگیر.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.Error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Box(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HintOptionRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    cost: Int,
    borderColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.52f)
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.SurfaceContainerHigh)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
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
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = AppColors.OnSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.OnSurfaceVariant,
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(AppColors.Tertiary)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = "${PersianUtils.toPersianDigits(cost)} سکه",
                style = MaterialTheme.typography.labelMedium,
                color = AppColors.OnTertiary,
            )
        }
    }
}
