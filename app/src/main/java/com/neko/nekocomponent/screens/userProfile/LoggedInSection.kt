package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.data.model.MusicSourceId
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun LoggedInSection(
    modifier: Modifier = Modifier,
    userProfileInfo: UserProfile
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.large),
    ) {
        NekoCard {
            Column(
                modifier = modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    space = spacing.small,
                    alignment = Alignment.CenterVertically
                )
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(NekoDesign.colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "M",
                        style = NekoDesign.typography.bodyLarge,
                        color = NekoDesign.colors.onPrimaryContainer,
                    )
                }

                Text(
                    text = userProfileInfo.nickname,
                    modifier = Modifier.fillMaxWidth(),
                    style = NekoDesign.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = userProfileInfo.bio,
                    modifier = Modifier.fillMaxWidth(),
                    style = NekoDesign.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "用户 ID：" + userProfileInfo.id,
                    modifier = Modifier.fillMaxWidth(),
                    style = NekoDesign.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        space = spacing.small,
                        alignment = Alignment.CenterHorizontally
                    ),
                ) {
                    Text(
                        text = userProfileInfo.source.toString(),
                        style = NekoDesign.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = userProfileInfo.tier.toString(),
                        style = NekoDesign.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LoggedInSectionPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            LoggedInSection(
                modifier = Modifier,
                userProfileInfo = UserProfile(
                    id = "13456789",
                    source = MusicSourceId.NETEASE,
                    nickname = "Miskia",
                    bio = "我将溺死在你的心中",
                    // tier 有默认值 Standard
                )
            )
        }
    }
}