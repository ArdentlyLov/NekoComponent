package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun NekoCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(NekoDesign.spacing.cardInset),
    containerColor: Color = CardDefaults.cardColors().containerColor,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = NekoDesign.spacing
    Card(
        modifier = modifier,
        shape = NekoDesign.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = NekoDesign.colors.onSurface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
            content = content,
        )
    }
}

@Composable
fun NekoItemCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(NekoDesign.spacing.cardInset),
    content: @Composable ColumnScope.() -> Unit,
) {
    // no padding
    val spacing = NekoDesign.spacing
    Card(
        modifier = modifier,
        shape = NekoDesign.shapes.medium,
    ) {
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
            content = content,
        )
    }
}

@Composable
fun NekoSectionCard(
    title: String,
    titleDescription: String? = null,
    titleStyle: TextStyle = NekoDesign.typography.titleSmall,
    titleEndArrowIcon: ImageVector? = null,
    iconSize: Int = 24,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    containerColor: Color = CardDefaults.cardColors().containerColor,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = NekoDesign.spacing
    val interactionSource = remember { MutableInteractionSource() }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.smallTitleToCard)) {
        Row(Modifier.fillMaxWidth().then(clickableModifier), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                modifier = Modifier
                    .padding(start = spacing.cardInset)
                    .semantics { heading() },
                style = titleStyle,
                color = NekoDesign.colors.onSurfaceVariant,
            )
            if (titleEndArrowIcon != null) {
                Icon(
                    imageVector = titleEndArrowIcon,
                    contentDescription = titleDescription,
                    modifier = Modifier.size(iconSize.dp).alpha(0.3f),
                )
            }
        }

        NekoCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = contentPadding,
            containerColor = containerColor,
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun NekoProfileCard(
    userName: String = "Misaki",
    subTitleName: String = "",
    userImg: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NekoDesign.spacing.medium),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(NekoDesign.colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "M",
                style = NekoDesign.typography.titleMedium,
                color = NekoDesign.colors.onPrimaryContainer,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(NekoDesign.spacing.small / 2),
        ) {
            Text(
                text = userName,
                style = NekoDesign.typography.titleMedium,
                color = NekoDesign.colors.onSurface,
            )
            Surface(
                shape = CircleShape,
                color = NekoDesign.colors.secondaryContainer,
                contentColor = NekoDesign.colors.onSecondaryContainer,
            ) {
                Text(
                    text = subTitleName,
                    modifier = Modifier.padding(
                        horizontal = NekoDesign.spacing.small,
                        vertical = 2.dp
                    ),
                    style = NekoDesign.typography.labelMedium,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun NekoCardPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Column() {
            NekoItemCard {
                Text("card test")
            }

        }
    }
}