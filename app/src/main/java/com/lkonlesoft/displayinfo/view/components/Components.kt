package com.lkonlesoft.displayinfo.view.components

import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridItemScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.helper.copyTextToClipboard
import com.lkonlesoft.displayinfo.helper.getBatteryLevelColor
import com.lkonlesoft.displayinfo.helper.getMemoryLevelColor
import com.lkonlesoft.displayinfo.helper.toBitmap
import com.lkonlesoft.displayinfo.`object`.NavigationItem

@Composable
fun BigTile(
    title: String,
    icon: Int,
    onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.CenterHorizontally).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(icon),
                contentDescription = title,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(text = title,
                fontSize = 18.sp,
                softWrap = false,
                maxLines = 1,
                modifier = Modifier.basicMarquee()
            )
        }
    }
}

@Composable
fun CardDashboard(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
    }
}


@Composable
fun IndividualLine(
    title: String,
    info: String,
    icon: Drawable? = null,
    showFeatureTag: Boolean = false,
    featureTagText: String = "Beta",
    onClick: () -> Unit = { },
    canLongPress: Boolean = true,
    copyTitle: Boolean = true,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    isSettingItem: Boolean = false,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceBright
){
    val context = LocalContext.current
    val resource = LocalResources.current
    val isNotExpandable by remember { mutableStateOf(info.length < 120 || isSettingItem) }
    var expanded by rememberSaveable { mutableStateOf(isNotExpandable) }
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    shape = RoundedCornerShape(
                        topStart = if (isFirst) 20.dp else 4.dp,
                        topEnd = if (isFirst) 20.dp else 4.dp,
                        bottomStart = if (isLast) 20.dp else 4.dp,
                        bottomEnd = if (isLast) 20.dp else 4.dp,
                    )
                )
                .background(color = backgroundColor)
                .combinedClickable(
                    onClick = {
                        if (isNotExpandable)
                            onClick()
                        else
                            expanded = !expanded
                    },
                    onLongClick = {
                        if (canLongPress) {
                            if (copyTitle) {
                                context.copyTextToClipboard(buildString {
                                    append(title)
                                    append("\n")
                                    append(info)
                                })
                            } else {
                                context.copyTextToClipboard(info)
                            }
                            Toast.makeText(
                                context,
                                resource.getString(R.string.copied_to_clipboard),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                )
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            if (icon != null) {
                Image(
                    painter = BitmapPainter(icon.toBitmap().asImageBitmap()),
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .padding(end = 20.dp)
                )
            }
            Column {
                if (showFeatureTag)
                    FeatureTag(text = featureTagText, backgroundColor = Color.Red, textColor = Color.White)
                Text(
                    text = if (icon == null) title.split(" ")
                        .joinToString(" ") { it.replaceFirstChar { char -> char.uppercaseChar() } }
                    else title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
                AnimatedContent(
                    targetState = expanded,
                    transitionSpec = {
                        expandVertically(expandFrom = Alignment.Top) + fadeIn() togetherWith shrinkVertically(
                            shrinkTowards = Alignment.Top
                        ) + fadeOut()
                    }
                ) {
                    if (it) {
                        Text(
                            text = info,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 5.dp)
                        )
                    } else {
                        Text(
                            text = info.take(90) + "...",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 5.dp)
                        )
                    }
                }
            }
        }
        if (!isLast) {
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
fun HeaderLine(title: String, horizontalPadding: Dp = 10.dp, verticalPadding: Dp = 8.dp) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = horizontalPadding,
                vertical = verticalPadding
            )
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

fun getCurrentLanguage(): String {
    val currentLocales = AppCompatDelegate.getApplicationLocales()
    return if (!currentLocales.isEmpty) {
        currentLocales[0]?.language
            ?: "default"
    }
    else {
        "default"
    }
}

@Composable
fun PopupSelectionLine(name: String, onSelected: Boolean, onItemClick: () -> Unit) {
    // Animate scale with keyframes for a bouncy effect
    val scale by animateFloatAsState(
        targetValue = 1.0f, // Always return to 1.0f
        animationSpec = if (onSelected) {
            keyframes {
                durationMillis = 400 // Faster animation (400ms total)
                1.0f at 0 // Start at normal scale
                1.3f at 150 // Peak scale (bouncy overshoot)
                0.9f at 300 // Slight undershoot for bounce
                1.0f at 400 // Settle back to normal
            }
        } else {
            keyframes {
                durationMillis = 400 // Fast animation (400ms)
                1.0f at 0 // Start at normal scale
                0.8f at 150 // Scale down for unselection
                1.4f at 300 // Slight overshoot for bounce
                1.0f at 400 // Settle back to normal
            }
        }
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (onSelected) 16.dp else 40.dp,
        animationSpec = spring(
            dampingRatio = 0.3f,
            stiffness = 300f
        )
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(shape = androidx.compose.foundation.shape.RoundedCornerShape(cornerRadius))
            .scale(scale)
            .background(if (!onSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant)
            .clickable {
                onItemClick()
            }
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = name, modifier = Modifier
                .padding(vertical = 20.dp)
        )
        AnimatedVisibility(
            visible = onSelected,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.baseline_check_circle_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 5.dp)
            )
        }

    }
}

@Composable
fun CommonSwitchOption(
    text: Int,
    subText: Int,
    extra: Any,
    clickable: Boolean = true,
    enabled: Boolean = true,
    separator: Boolean = false,
    checked: Boolean,
    horizontalPadding: Dp = 20.dp,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onClick: () -> Unit,
    onSwitch: (Boolean) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    shape = RoundedCornerShape(
                        topStart = if (isFirst) 20.dp else 4.dp,
                        topEnd = if (isFirst) 20.dp else 4.dp,
                        bottomStart = if (isLast) 20.dp else 4.dp,
                        bottomEnd = if (isLast) 20.dp else 4.dp
                    )
                )
                .background(color = MaterialTheme.colorScheme.surfaceBright)
                .clickable(enabled = clickable) {
                    onClick()
                }
                .height(IntrinsicSize.Min)
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(0.8f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.padding(vertical = 10.dp).padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                    Text(
                        text = stringResource(id = text),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (enabled) MaterialTheme.colorScheme.onBackground else Color.Gray
                    )
                    if (subText != -1)
                        Text(
                            text = stringResource(id = subText, extra),
                            fontSize = 14.sp,
                            color = if (enabled) MaterialTheme.colorScheme.onBackground else Color.Gray
                        )
                }
            }
            if (separator) {
                VerticalDivider(
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxHeight(.4f)
                        .width(1.dp)
                )
            }
            Switch(
                modifier = Modifier
                    .weight(0.15f)
                    .padding(start = 12.dp, end = 8.dp),
                enabled = enabled,
                checked = checked,
                onCheckedChange = onSwitch,
                thumbContent = {
                    Icon(
                        imageVector = ImageVector.vectorResource(if (checked) R.drawable.baseline_check_24 else R.drawable.baseline_close_24),
                        contentDescription = null,
                        tint = if (enabled) MaterialTheme.colorScheme.onBackground else Color.Gray,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                }
            )
        }
        if (!isLast) {
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
fun GeneralWarning(
    modifier: Modifier = Modifier,
    canClick: Boolean = false,
    title: Int,
    text: Int,
    icon: Int = R.drawable.outline_comment_24,
    onClick: () -> Unit = {},
    extra: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .padding(top = 20.dp)
            .fillMaxWidth()
            .clip(shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
            .background(
                color = MaterialTheme.colorScheme.surfaceDim,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
            )
            .clickable(canClick) { onClick() }
            .padding(vertical = 10.dp, horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )
            Text(text = stringResource(title))
        }

        Text(
            text = stringResource(text),
            fontSize = 14.sp,
            modifier = Modifier
                .padding(vertical = 10.dp)
        )
        extra()
    }
}

@Composable
fun ConfirmActionPopup(
    content: @Composable () -> Unit = { },
    mainText: String = stringResource(id = R.string.are_you_sure),
    subText: String = stringResource(id = R.string.n_a),
    confirmText: String = stringResource(id = R.string.yes),
    cancelText: String = stringResource(id = R.string.no),
    onDismiss: () -> Unit,
    onClick: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 10.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = mainText,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 20.dp)
                )
                content()
                Text(text = subText, modifier = Modifier.padding(horizontal = 30.dp))
                Spacer(modifier = Modifier.padding(15.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 5.dp)
                ) {
                    TextButton(
                        shapes = ButtonDefaults.shapes(),
                        onClick = onDismiss,
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(text = cancelText, modifier = Modifier.padding(5.dp))
                    }
                    Spacer(modifier = Modifier.padding(5.dp))
                    TextButton(
                        shapes = ButtonDefaults.shapes(),
                        onClick = onClick,
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(text = confirmText, modifier = Modifier.padding(5.dp))
                    }
                }
            }
        }
    }
}

fun LazyGridScope.header(
    content: @Composable LazyGridItemScope.() -> Unit
) {
    item(span = { GridItemSpan(this.maxLineSpan) }, content = content)
}

fun LazyStaggeredGridScope.staggeredHeader(
    content: @Composable LazyStaggeredGridItemScope.() -> Unit
) {
    item(
        span = StaggeredGridItemSpan.FullLine, // Use this to span the full width
        content = content
    )
}

@Composable
fun HeaderForDashboard(title: String, icon: Int) {
    Row (modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = ImageVector.vectorResource(icon),
            contentDescription = title,
            modifier = Modifier
                .size(48.dp)
                .padding(end = 10.dp),
            tint = MaterialTheme.colorScheme.primary)
        Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun GeneralStatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Start)
        Text(text = value, fontSize = 16.sp, textAlign = TextAlign.End)
    }
}

@Composable
fun BigPercentageValue(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 64.sp,
    value: String,
    indicator: String = "%"
) {
    Row (modifier = modifier.padding(top = 20.dp)) {
        Text(text = value,
            fontSize = fontSize,
            modifier = Modifier.alignByBaseline()
        )
        Text(text = indicator, modifier = Modifier.alignByBaseline())
    }
}

@Composable
fun GeneralProgressBar(level: Long, total: Long, type: Int = 0, height: Dp = 16.dp, horizontalPadding: Dp = 0.dp, verticalPadding: Dp = 0.dp) {
    LinearProgressIndicator(
        progress = { level.toFloat().div(total) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            .height(height)
            .clip(MaterialTheme.shapes.small),
        color = if (type == 0) getBatteryLevelColor(level) else getMemoryLevelColor(((level.toDouble() / total.toDouble()) * 100).toLong())
    )
}

@Composable
fun NewThemePickerItem(
    modifier: Modifier = Modifier,
    onSwitch: (Boolean) -> Unit,
    checked: Boolean,
    icon: ImageVector,
    checkedIcon: ImageVector,
    text: String
) {
    Column(modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        IconToggleButton(
            shapes = IconToggleButtonShapes(
                checkedShape = ToggleButtonDefaults.checkedShape,
                shape = ToggleButtonDefaults.shape,
                pressedShape = ToggleButtonDefaults.pressedShape
            ),
            colors = IconButtonDefaults.outlinedIconToggleButtonVibrantColors(
                checkedContainerColor = ToggleButtonDefaults.colors().checkedContainerColor,
                checkedContentColor = ToggleButtonDefaults.colors().checkedContentColor,
                containerColor = ToggleButtonDefaults.colors().containerColor,
                contentColor = ToggleButtonDefaults.colors().contentColor
            ),
            modifier = Modifier.size(64.dp),
            checked = checked,
            onCheckedChange = onSwitch,
        ) {
            Crossfade(
                targetState = checked
            ) {
                if (it)
                    Icon(
                        imageVector = checkedIcon,
                        contentDescription = "null",
                    )
                else
                    Icon(
                        imageVector = icon,
                        contentDescription = "null",
                    )
            }

        }
        Text(text = text,
            fontSize = 14.nonScaledSp,
            fontWeight = if (checked) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.basicMarquee()
        )
    }
}

val Int.nonScaledSp
    @Composable
    get() = (this / LocalDensity.current.fontScale).sp

@Composable
fun FeatureTag(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String = "Beta",
    fontSize: TextUnit = 12.nonScaledSp,
    fontWeight: FontWeight = FontWeight.Medium,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
    cornerRadius: Dp = 5.dp
) {
    Text(
        text = text,
        fontSize = fontSize,
        fontWeight = fontWeight,
        modifier = modifier
            .clip(shape = RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .padding(horizontal = 5.dp),
        color = if (enabled) textColor else Color.Gray
    )
}

@Composable
fun ListViewItem(
    modifier: Modifier = Modifier,
    @DrawableRes iconId: Int,
    mainText: String,
    subText: String,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    tintColor: Color = MaterialTheme.colorScheme.onSurface.copy(.8f),
    iconBackgroundColor: Color,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceBright,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(
                    shape = RoundedCornerShape(
                        topStart = if (isFirst) 20.dp else 4.dp,
                        topEnd = if (isFirst) 20.dp else 4.dp,
                        bottomStart = if (isLast) 20.dp else 4.dp,
                        bottomEnd = if (isLast) 20.dp else 4.dp
                    )
                )
                .background(color = backgroundColor)
                .clickable {
                    onClick()
                }
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            //Spacer(modifier = Modifier.width(30.dp))
            Icon(
                imageVector = ImageVector.vectorResource(id = iconId),
                contentDescription = null,
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .background(color = iconBackgroundColor, shape = RoundedCornerShape(12.dp))
                    .padding(10.dp)
                    .size(28.dp),
                tint = tintColor
            )
            Column(
                modifier = Modifier.padding(
                    horizontal = 15.dp,
                    vertical = 10.dp
                )
            ) {
                Text(
                    text = mainText,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(vertical = 5.dp),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subText,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(.8f),
                    fontSize = 14.sp
                )
            }
        }
        if (!isLast)
            Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
fun GeneralDialogPopup (content: @Composable () -> Unit, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(tonalElevation = 10.dp,
            shape = RoundedCornerShape(24.dp)) {
            content()
        }
    }
}

@Composable
fun FloatingNavBarItem(
    item: NavigationItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        animationSpec = tween(220), label = ""
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220), label = ""
    )

    Row(
        modifier = Modifier
            .padding(4.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(40.dp))
            .background(backgroundColor)
            .clickable(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onClick()
            })
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .animateContentSize(tween(220)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        CapturedAnimatedVisibility(visible = isSelected,
            enter = fadeIn(tween(220)) + scaleIn(tween(220)),
            exit = fadeOut(tween(220)) + scaleOut(tween(220))
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(id = item.icon),
                contentDescription = null,
                tint = contentColor,
            )
        }
        Text(
            text = stringResource(id = item.name),
            color = contentColor,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            fontSize = 14.nonScaledSp,
            maxLines = 1,
            softWrap = false
        )
    }
}