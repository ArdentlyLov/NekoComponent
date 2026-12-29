package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.data.model.UserProfile
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard

@Composable
fun UserProfileHeader(
    userProfileInfo: UserProfile,
){
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    NekoCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = spacing.small,
                alignment = Alignment.CenterVertically
            )
        ) {
            RankingArtwork(
                url = userProfileInfo.avatarUrl,
                initial = userProfileInfo.nickname.take(1),
                round = true,
                modifier = Modifier.size(120.dp),
            )

            Text(
                text = userProfileInfo.nickname,
                modifier = Modifier.fillMaxWidth(),
                style = NekoDesign.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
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
                text = stringResource(R.string.profile_user_id, userProfileInfo.id),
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