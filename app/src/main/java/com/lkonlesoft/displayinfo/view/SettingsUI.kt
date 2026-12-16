package com.lkonlesoft.displayinfo.view

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.`object`.AppTheme
import com.lkonlesoft.displayinfo.view.components.CommonSwitchOption
import com.lkonlesoft.displayinfo.view.components.HeaderLine
import com.lkonlesoft.displayinfo.view.components.IndividualLine
import com.lkonlesoft.displayinfo.view.components.NewThemePickerItem
import com.lkonlesoft.displayinfo.view.components.PopupSelectionLine
import com.lkonlesoft.displayinfo.view.components.getCurrentLanguage
import com.lkonlesoft.displayinfo.view.components.staggeredHeader
import com.lkonlesoft.displayinfo.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settings: SettingsViewModel,
    onAboutClick: () -> Unit,
    paddingValues: PaddingValues
) {
    val typographyType by settings.typographyType.collectAsStateWithLifecycle()
    val appColor by settings.appColor.collectAsStateWithLifecycle()
    val useDynamicColors by settings.useDynamicColors.collectAsStateWithLifecycle()
    val longPressCopy by settings.longPressCopy.collectAsStateWithLifecycle()
    val copyTitle by settings.copyTitle.collectAsStateWithLifecycle()
    val showNotice by settings.showNotice.collectAsStateWithLifecycle()
    val showTabName by settings.showTabName.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resource = LocalResources.current
    val layoutDirection = LocalLayoutDirection.current
    val uriHandler = LocalUriHandler.current
    var showLangDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var currentLang by remember { mutableStateOf("") }
    val localeOptions = remember {
        mapOf(
            "default" to R.string.system_default,
            "vi" to R.string.vi,
            "ru" to R.string.ru,
            "zh" to R.string.zh,
            "ja" to R.string.ja,
            "ko" to R.string.ko,
            "en" to R.string.en,
            "fr" to R.string.fr,
            "nl" to R.string.nl,
            "de" to R.string.de,
            "it" to R.string.it,
            "pt" to R.string.pt,
            "es" to R.string.es,
            "uz" to R.string.uz,
        )
    }
    val screensaverIntent = Intent(Settings.ACTION_DREAM_SETTINGS)
    LaunchedEffect(Unit) {
        currentLang = getCurrentLanguage()
    }
    AnimatedVisibility(
        visible = showLangDialog,
        enter = fadeIn(
            animationSpec = tween(220, delayMillis = 100)
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = tween(220, delayMillis = 100)
        ),
        exit = fadeOut(animationSpec = tween(100))
    ) {
        LanguageSelectionPopup(
            modifier = Modifier.fillMaxWidth(),
            localeOptions = localeOptions,
            currentLang = currentLang,
            onDismiss = {
                showLangDialog = !showLangDialog
            },
            onClick = { newLang ->
                if (currentLang != newLang) {
                    currentLang = newLang
                    if (newLang == "default")
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
                    else
                        AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(
                                currentLang
                            )
                        )
                }
            }
        )
    }
    AnimatedVisibility(
        visible = showFontDialog,
        enter = fadeIn(
            animationSpec = tween(220, delayMillis = 100)
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = tween(220, delayMillis = 100)
        ),
        exit = fadeOut(animationSpec = tween(100))
    ) {
        FontSelectionPopup(
            modifier = Modifier.fillMaxWidth(),
            currentFont = typographyType,
            onDismiss = {
                showFontDialog = !showFontDialog
            },
            onClick = { newFont ->
                settings.setTypographyType(newFont)
            }
        )
    }
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(320.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = paddingValues.calculateTopPadding(),
                start = paddingValues.calculateStartPadding(layoutDirection),
                end = paddingValues.calculateEndPadding(layoutDirection))
            .clip(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding()),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                HeaderLine(title = stringResource(R.string.appearance))
                ThemeSelector(
                    selectedTheme = appColor,
                    onThemeSelected = {
                        settings.setAppColor(it)
                    },
                    bottomStart = 5.dp,
                    bottomEnd = 5.dp
                )
                IndividualLine(
                    title = stringResource(R.string.font),
                    info = if (typographyType == 1) stringResource(R.string.system_default)
                    else stringResource(R.string.gg_sf_font),
                    onClick = {
                        showFontDialog = !showFontDialog
                    }
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    CommonSwitchOption(
                        text = R.string.material_you,
                        subText = R.string.material_you_details,
                        extra = "",
                        checked = useDynamicColors,
                        onClick = {
                            settings.setUseDynamicColors(!useDynamicColors)
                        },
                        onSwitch = {
                            settings.setUseDynamicColors(it)
                        }
                    )
                }
                CommonSwitchOption(
                    text = R.string.show_labels,
                    subText = R.string.show_labels_details,
                    extra = "",
                    checked = showTabName,
                    onClick = {
                        settings.setShowTabName(!showTabName)
                    },
                    onSwitch = {
                        settings.setShowTabName(it)
                    }
                )
                CommonSwitchOption(
                    text = R.string.show_warning_notice,
                    subText = R.string.show_warning_notice_details,
                    extra = "",
                    checked = showNotice,
                    onClick = {
                        settings.setShowNotice(!showNotice)
                    },
                    onSwitch = {
                        settings.setShowNotice(it)
                    },
                    isLast = true
                )
            }
        }
        item {
            Column {
                HeaderLine(title = stringResource(R.string.general))
                CommonSwitchOption(
                    text = R.string.long_press_to_copy,
                    subText = R.string.long_press_to_copy_details,
                    extra = "",
                    checked = longPressCopy,
                    onClick = {
                        settings.setLongPressCopy(!longPressCopy)
                    },
                    onSwitch = {
                        settings.setLongPressCopy(it)
                    },
                    isFirst = true
                )
                CommonSwitchOption(
                    text = R.string.copy_title,
                    subText = R.string.copy_title_details,
                    extra = "",
                    checked = copyTitle,
                    onClick = {
                        settings.setCopyTitle(!copyTitle)
                    },
                    onSwitch = {
                        settings.setCopyTitle(it)
                    },
                    enabled = longPressCopy,
                    clickable = longPressCopy
                )
                IndividualLine(
                    title = stringResource(R.string.screensaver),
                    info = buildString {
                        append(stringResource(R.string.screensaver_access))
                        append("\n")
                        append(stringResource(R.string.not_all_device_warning))
                    },
                    isSettingItem = true,
                    onClick = {
                        try {
                            context.startActivity(screensaverIntent)
                        }
                        catch (_: Exception){
                            Toast.makeText(context, resource.getString(R.string.failure), Toast.LENGTH_SHORT).show()
                        }
                    },
                    isLast = true
                )
            }
        }
        item {
            Column {
                HeaderLine(title = stringResource(R.string.language))
                IndividualLine(
                    title = stringResource(
                        localeOptions.entries.firstOrNull { it.key == currentLang }?.value
                            ?: R.string.system_default
                    ),
                    info = "($currentLang)",
                    onClick = {
                        showLangDialog = !showLangDialog
                    },
                    isFirst = true,
                    isLast = true
                )
            }
        }
        item {
            Column {
                HeaderLine(title = stringResource(R.string.about))
                IndividualLine(
                    title = stringResource(R.string.changelog),
                    info = stringResource(R.string.changelog_sub),
                    onClick = {
                        uriHandler.openUri(resource.getString(R.string.changelog_link))
                    },
                    isFirst = true
                )
                IndividualLine(
                    title = stringResource(R.string.app_info),
                    info = stringResource(id = R.string.app_ver),
                    onClick = onAboutClick,
                    isLast = true
                )
            }
        }
        staggeredHeader {
            Spacer(modifier = Modifier.padding(20.dp))
        }
    }
}

@Composable
fun ThemeSelector(
    selectedTheme: Int,
    onThemeSelected: (Int) -> Unit,
    topStart: Dp = 20.dp,
    topEnd: Dp = 20.dp,
    bottomStart: Dp = 20.dp,
    bottomEnd: Dp = 20.dp,
    paddingValues: Dp = 20.dp
) {
    val haptics = LocalHapticFeedback.current
    val themeOptions = remember {
        mutableListOf(
            AppTheme.System,
            AppTheme.Light,
            AppTheme.Dark
        ).apply {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                remove(AppTheme.System)
            }
        }
    }
    Column {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    shape = RoundedCornerShape(
                        topStart = topStart,
                        topEnd = topEnd,
                        bottomStart = bottomStart,
                        bottomEnd = bottomEnd
                    )
                )
                .background(
                    color = MaterialTheme.colorScheme.surfaceBright,
                    shape = RoundedCornerShape(
                        topStart = topStart,
                        topEnd = topEnd,
                        bottomStart = bottomStart,
                        bottomEnd = bottomEnd
                    )
                )
                .padding(horizontal = paddingValues)
        ) {
            Text(
                text = stringResource(R.string.app_color),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(top = 5.dp)
                    .padding(vertical = 5.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                themeOptions.forEach { theme ->
                    NewThemePickerItem(
                        modifier = Modifier.wrapContentSize().padding(vertical = 8.dp),
                        checked = selectedTheme == theme.value,
                        onSwitch = {
                            onThemeSelected(theme.value)
                            haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                        },
                        icon = ImageVector.vectorResource(theme.icon),
                        checkedIcon = ImageVector.vectorResource(theme.checkedIcon),
                        text = stringResource(theme.title)
                    )
                }
            }
            Spacer(modifier = Modifier.padding(5.dp))
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
fun LanguageSelectionPopup(
    modifier: Modifier,
    currentLang: String,
    localeOptions: Map<String, Int>,
    onClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val height = LocalWindowInfo.current.containerDpSize.height
    var selectLang by remember { mutableStateOf(currentLang) }
    val firstIndex = localeOptions.entries.toList().indexOfFirst { it.key == currentLang } -1
    val state =
        rememberLazyListState(initialFirstVisibleItemIndex = if (firstIndex >= 0) firstIndex else 0)
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 10.dp,
            shape = RoundedCornerShape(25.dp)
        ) {
            Column(
                modifier = modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(id = R.string.language),
                    fontSize = 25.sp,
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 20.dp)
                )
                LazyColumn(
                    state = state, modifier = Modifier
                        .fillMaxWidth()
                        .height(height.times(0.4f))
                ) {
                    items(localeOptions.entries.toList()) { item ->
                        PopupSelectionLine(
                            name = buildString {
                                append(stringResource(item.value))
                                append("\n")
                                append("(${item.key})")
                            },
                            onSelected = selectLang == item.key,
                            onItemClick = {
                                selectLang = item.key
                            }
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 5.dp)
                        .padding(bottom = 10.dp)
                ) {
                    OutlinedButton(
                        shapes = ButtonDefaults.shapes(),
                        onClick = onDismiss,
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.cancel),
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Button(
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            onClick(selectLang)
                            onDismiss()
                        },
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.OK),
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FontSelectionPopup(
    modifier: Modifier,
    currentFont: Int,
    onClick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectFont by remember { mutableIntStateOf(currentFont) }
    val listFont = remember {
        listOf(
            R.string.gg_sf_font,
            R.string.system_default
        )
    }
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 10.dp,
            shape = RoundedCornerShape(25.dp)
        ) {
            Column(
                modifier = modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(id = R.string.font),
                    fontSize = 25.sp,
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 20.dp)
                )
                listFont.forEachIndexed { index, i ->
                    PopupSelectionLine(
                        name = stringResource(i),
                        onSelected = selectFont == index,
                        onItemClick = {
                            selectFont = index
                        }
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 5.dp)
                        .padding(bottom = 10.dp)
                ) {
                    OutlinedButton(
                        shapes = ButtonDefaults.shapes(),
                        onClick = onDismiss,
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.cancel),
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Button(
                        shapes = ButtonDefaults.shapes(),
                        onClick = {
                            onClick(selectFont)
                            onDismiss()
                        },
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.OK),
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                }
            }
        }
    }
}