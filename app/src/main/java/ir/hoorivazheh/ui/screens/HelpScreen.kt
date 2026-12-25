package ir.hoorivazheh.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ir.hoorivazheh.ui.components.RoundIconButton
import ir.hoorivazheh.ui.components.StarFieldBackdrop
import ir.hoorivazheh.ui.theme.AppColors

@Composable
fun HelpScreen(onBack: () -> Unit) {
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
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
                    text = "راهنمای بازی",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AppColors.OnSurface,
                )
            }

            HelpCard(
                icon = Icons.Rounded.Gesture,
                iconBg = AppColors.PrimaryContainer,
                iconTint = AppColors.OnPrimaryContainer,
                title = "اتصال حروف و ثبت کلمه",
                body = "انگشت خود را روی حروف بکشید یا با لمس حروف و زدن دکمه «ثبت کلمه»، واژه را بسازید.",
            )
            HelpCard(
                icon = Icons.Rounded.Shuffle,
                iconBg = AppColors.Secondary,
                iconTint = AppColors.OnSecondary,
                title = "به‌هم‌ریختن حروف",
                body = "برای دید تازه به حروف، دکمه «به‌هم‌ریختن حروف» را بزنید. این کار همیشه رایگان است.",
            )
            HelpCard(
                icon = Icons.Rounded.Lightbulb,
                iconBg = AppColors.TertiaryContainer,
                iconTint = AppColors.Tertiary,
                title = "راهنما و سکه‌ها",
                body = "با هر مرحله ۱۰ سکه و با هر فصل ۵۰ سکه می‌گیرید. نمایش یک حرف ۲۰ سکه و نمایش یک کلمه ۶۰ سکه هزینه دارد.",
            )
            HelpCard(
                icon = Icons.Rounded.Stars,
                iconBg = AppColors.PrimaryContainer,
                iconTint = AppColors.OnPrimaryContainer,
                title = "کلمات اضافی و باز شدن فصل‌ها",
                body = "کلمات معتبر خارج از جدول ۲ سکه جایزه دارند. با پایان هر ۱۰۰ مرحله، فصل بعدی باز می‌شود.",
            )
        }
    }
}

@Composable
private fun HelpCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    body: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.SurfaceContainer)
            .border(1.dp, AppColors.Outline, RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.OnSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.OnSurfaceVariant,
            )
        }
    }
}
