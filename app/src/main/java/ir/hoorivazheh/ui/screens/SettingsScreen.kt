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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ir.hoorivazheh.data.GameSettings
import ir.hoorivazheh.ui.components.RoundIconButton
import ir.hoorivazheh.ui.components.StarFieldBackdrop
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onToggleReducedMotion: () -> Unit,
    onOpenHelp: () -> Unit,
    onResetAll: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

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
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RoundIconButton(
                        icon = Icons.Rounded.ArrowForward,
                        contentDescription = "بازگشت",
                        onClick = onBack,
                    )
                    Text(
                        text = "تنظیمات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppColors.OnSurface,
                    )
                }

                // Toggles group
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppColors.SurfaceContainer)
                        .border(1.dp, AppColors.Outline, RoundedCornerShape(20.dp)),
                ) {
                    SettingsToggleRow(
                        icon = Icons.Rounded.VolumeUp,
                        label = "صدا",
                        checked = settings.sound,
                        onToggle = onToggleSound,
                    )
                    HorizontalDivider(color = AppColors.Outline)
                    SettingsToggleRow(
                        icon = Icons.Rounded.Vibration,
                        label = "لرزش",
                        checked = settings.vibration,
                        onToggle = onToggleVibration,
                    )
                    HorizontalDivider(color = AppColors.Outline)
                    SettingsToggleRow(
                        icon = Icons.Rounded.MotionPhotosOff,
                        label = "کاهش حرکت",
                        checked = settings.reducedMotion,
                        onToggle = onToggleReducedMotion,
                    )
                }

                // Help & About group
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppColors.SurfaceContainer)
                        .border(1.dp, AppColors.Outline, RoundedCornerShape(20.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenHelp)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Help,
                                contentDescription = null,
                                tint = AppColors.Tertiary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "راهنمای بازی",
                                style = MaterialTheme.typography.titleMedium,
                                color = AppColors.OnSurface,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = AppColors.OnSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    HorizontalDivider(color = AppColors.Outline)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAbout = !showAbout }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = AppColors.OnSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = "درباره بازی",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AppColors.OnSurface,
                                )
                                Text(
                                    text = "حوری‌واژه • نسخه ۱.۰ آفلاین",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AppColors.OnSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showAbout) Icons.Rounded.ExpandMore else Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = AppColors.OnSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                if (showAbout) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppColors.SurfaceContainerLow)
                            .border(1.dp, AppColors.Outline, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "حوری‌واژه یک بازی کاملاً آفلاین اتصال حروف و جدول کلمات فارسی با ۵۰ فصل و ۵۰۰۰ مرحله است که تمام پیشرفت‌ها و سکه‌ها روی دستگاه ذخیره می‌شوند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.OnSurfaceVariant,
                        )
                    }
                }

                if (confirmReset) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(AppColors.SurfaceContainerLow)
                            .border(1.dp, AppColors.Error.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "همه پیشرفت‌ها و سکه‌ها پاک می‌شوند. مطمئنی؟",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.OnSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.SurfaceContainer)
                                    .border(1.dp, AppColors.Outline, RoundedCornerShape(14.dp))
                                    .clickable { confirmReset = false },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "انصراف",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AppColors.OnSurface,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.Error)
                                    .clickable {
                                        confirmReset = false
                                        onResetAll()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "پاک کردن",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AppColors.OnError,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom destructive action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.SurfaceContainer)
                    .border(1.dp, AppColors.Error, RoundedCornerShape(16.dp))
                    .clickable { confirmReset = true },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = AppColors.Error,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = " شروع دوباره",
                    style = MaterialTheme.typography.labelLarge,
                    color = AppColors.Error,
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) AppColors.Primary else AppColors.OnSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.OnSurface,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppColors.OnPrimary,
                checkedTrackColor = AppColors.Primary,
                uncheckedThumbColor = AppColors.OnSurfaceVariant,
                uncheckedTrackColor = AppColors.SurfaceContainerLow,
                uncheckedBorderColor = AppColors.Outline,
            ),
        )
    }
}
