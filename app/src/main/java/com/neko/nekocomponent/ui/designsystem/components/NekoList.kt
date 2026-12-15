package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.ui.designsystem.NekoDesign

private val listChevronSize = 20.dp

@Composable
fun NekoListDivider(alignEndToChevron: Boolean = true) {
    val inset = NekoDesign.spacing.cardInset
    // KeyboardArrowRight's tip is at x=16 in a 24-unit viewport.
    val endInset = if (alignEndToChevron) inset + listChevronSize / 3 else inset
    HorizontalDivider(
        modifier = Modifier.padding(start = inset, end = endInset),
//        thickness = Dp.Hairline,
        color = NekoDesign.colors.outlineVariant.copy(alpha = 0.2f),
    )
}

@Composable
fun NekoListRow(
    iconLeft: ImageVector? = null,
    title: String,
    modifier: Modifier,
    trailingContent: @Composable () -> Unit,
) {
    val inset = NekoDesign.spacing.cardInset
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier) // Include the content padding in the touch target and ripple.
            .padding(
                start = inset,
                end = inset,
            )
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NekoDesign.spacing.medium),
    ) {
        if (iconLeft != null) {
            Icon(
                imageVector = iconLeft,
                contentDescription = null,
                tint = NekoDesign.colors.onSurfaceVariant,
                modifier = Modifier.size(listChevronSize),
            )
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = NekoDesign.typography.bodyLarge,
            color = NekoDesign.colors.onSurface,
        )
        trailingContent()
    }
}

@Composable
fun NekoListLinkRow(
    iconLeft: ImageVector? = null,
    title: String,
    onClick: () -> Unit,
) {
    NekoListLinkArrowRightRow(iconLeft, title, Modifier.clickable(onClick = onClick))
}

@Composable
internal fun NekoNavigationLinkRow(
    iconLeft: ImageVector? = null,
    title: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState()
    val pressedColor = NekoDesign.colors.onSurface.copy(alpha = 0.10f)

    // Navigation already animates on release; keep press feedback to a single rectangle.
    NekoListLinkArrowRightRow(
        iconLeft,
        title,
        Modifier
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .drawWithContent {
                drawContent()
                if (pressed.value) drawRect(pressedColor)
            },
    )
}

@Composable
private fun NekoListLinkArrowRightRow(iconLeft: ImageVector? = null, title: String, modifier: Modifier) {
    NekoListRow(iconLeft, title, modifier) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = NekoDesign.colors.onSurfaceVariant,
            modifier = Modifier.size(listChevronSize),
        )
    }
}

@Composable
fun NekoListColumn(
    title: String,
    subTitle: String,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit = {},
) {
    val inset = NekoDesign.spacing.cardInset
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .padding(horizontal = inset)
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NekoDesign.spacing.medium),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = NekoDesign.typography.bodyLarge,
                color = NekoDesign.colors.onSurface,
            )
            Text(
                text = subTitle,
                style = NekoDesign.typography.bodySmall,
                color = NekoDesign.colors.onSurface.copy(alpha = 0.65f),
            )
        }
        trailingContent()
    }
}

@Composable
fun NekoListLinkColumn(
    title: String,
    subTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    // a not have arrow icon button, and have sub title
    NekoListColumn(title, subTitle, modifier.clickable(onClick = onClick)) {
        if (trailingContent != null) {
            trailingContent()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = NekoDesign.colors.onSurfaceVariant,
                modifier = Modifier.size(listChevronSize),
            )
        }
    }
}

@Composable
internal fun NekoListOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    subTitle: String? = null,
) {
    // The row handles the click and accessibility state; the radio button is just the indicator.
    val modifier = Modifier.selectable(
        selected = selected,
        role = Role.RadioButton,
        onClick = onClick,
    )

    if (subTitle == null) {
        NekoListRow(title = title, modifier = modifier) {
            RadioButton(selected = selected, onClick = null)
        }
    } else {
        NekoListColumn(
            title = title,
            subTitle = subTitle,
            modifier = modifier.padding(vertical = NekoDesign.spacing.small),
        ) {
            RadioButton(selected = selected, onClick = null)
        }
    }
}

@Composable
fun NekoListToggle(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    NekoListRow(
        title = title,
        modifier = Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        ),
    ) {
        Switch(checked = checked, onCheckedChange = null)
    }
}
