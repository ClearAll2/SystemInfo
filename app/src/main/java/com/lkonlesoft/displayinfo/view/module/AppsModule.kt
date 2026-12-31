package com.lkonlesoft.displayinfo.view.module

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.helper.dc.AppInfo
import com.lkonlesoft.displayinfo.helper.dc.DeviceInfo
import com.lkonlesoft.displayinfo.utils.PackageUtils
import com.lkonlesoft.displayinfo.view.components.CardDashboard
import com.lkonlesoft.displayinfo.view.components.GeneralStatRow
import com.lkonlesoft.displayinfo.view.components.HeaderForDashboard
import com.lkonlesoft.displayinfo.view.components.IndividualLine
import com.lkonlesoft.displayinfo.view.components.nonScaledSp
import com.lkonlesoft.displayinfo.view.components.staggeredHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject


@Composable
fun AppDashboard(
    packageUtils: PackageUtils = koinInject(),
    onClick: () -> Unit
) {
    val listInfo = packageUtils.getAppCountDetails()
    CardDashboard(
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            HeaderForDashboard(
                title = stringResource(R.string.apps),
                icon = R.drawable.outline_apps_24
            )
            Spacer(modifier = Modifier.height(8.dp))
            listInfo.forEach {
                GeneralStatRow(
                    label = stringResource(it.name),
                    value = it.value.toString()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppsScreen(
    packageUtils: PackageUtils = koinInject(),
    longPressCopy: Boolean,
    copyTitle: Boolean,
    paddingValues: PaddingValues
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val width = LocalWindowInfo.current.containerDpSize.width
    val layoutDirection = LocalLayoutDirection.current
    val listState = rememberLazyStaggeredGridState()
    var previousIndex by remember { mutableIntStateOf(0) }
    var previousScrollOffset by remember { mutableIntStateOf(0) }
    val appTypes = remember {
        mapOf(
            -1 to R.string.all,
            0 to R.string.system,
            1 to R.string.user
        )
    }
    val interactionSources = remember { List(appTypes.size) { MutableInteractionSource() } }
    val contentPadding = ButtonDefaults.ButtonWithIconContentPadding
    var isLoading by remember { mutableStateOf(true) }
    var allApps by remember { mutableStateOf(emptyList<AppInfo>()) }
    var appCountInfo by remember { mutableStateOf(emptyList<DeviceInfo>()) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectType by rememberSaveable { mutableIntStateOf(-1) }
    var isFocused by remember { mutableStateOf(false) }
    val widthFraction by animateFloatAsState(
        targetValue = when {
            width > 840.dp && !isFocused -> .5f
            width > 840.dp && isFocused -> .7f
            width < 840.dp && !isFocused ->.7f
            else -> 1f
        },
        label = "SearchBarWidthAnimation"
    )
    val filteredApps by remember {
        derivedStateOf {
            val appsByType = if (selectType != -1) allApps.filter { it.type == selectType } else allApps

            if (searchQuery.isEmpty()) {
                appsByType
            } else {
                appsByType.filter { it.name.contains(searchQuery, ignoreCase = true) || it.packageName.contains(searchQuery, ignoreCase = true) }
            }
        }
    }
    val showSearchBar by remember {
        computedStateOf {
            val isAtTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            if (isAtTop) {
                true
            } else {
                val isScrollingUp = listState.firstVisibleItemIndex < previousIndex || listState.firstVisibleItemIndex <= previousIndex && listState.firstVisibleItemScrollOffset < previousScrollOffset
                isScrollingUp
            }
        }
    }
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        previousIndex = listState.firstVisibleItemIndex
        previousScrollOffset = listState.firstVisibleItemScrollOffset
    }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            allApps = packageUtils.getAllPackages().sortedBy { it.name.lowercase() }
            appCountInfo = packageUtils.getAppCountDetails()
            isLoading = false
        }
    }
    AnimatedContent (targetState = isLoading,
        transitionSpec = { fadeIn() togetherWith fadeOut() }) {
        if (it) {
            Box(modifier = Modifier
                .background(color = MaterialTheme.colorScheme.surfaceContainer)
                .fillMaxSize(), contentAlignment = Alignment.Center) {
                ContainedLoadingIndicator(
                    modifier = Modifier.size(100.dp)
                )
            }
        }
        else {
            Box(modifier = Modifier
                .background(color = MaterialTheme.colorScheme.surfaceContainer)
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateStartPadding(layoutDirection),
                    end = paddingValues.calculateEndPadding(layoutDirection)
                )) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ButtonGroup(
                        modifier = Modifier.fillMaxWidth(if (width < 840.dp) 1f else .7f)
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        expandedRatio = .1f,
                        overflowIndicator = {}
                    ) {
                        appTypes.entries.forEachIndexed { index, type ->
                            val checked = selectType == type.key
                            customItem(
                                buttonGroupContent = {
                                    ToggleButton (
                                        shapes = when (index) {
                                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                            appTypes.size - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                        },
                                        checked = checked,
                                        colors = ToggleButtonDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.background,
                                            contentColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        onCheckedChange = {
                                            selectType = type.key
                                            haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                                        },
                                        interactionSource = interactionSources[index],
                                        modifier =
                                            Modifier.weight(1f).animateWidth(
                                                interactionSource = interactionSources[index],
                                                compressionLimit = contentPadding.calculateEndPadding(layoutDirection),
                                            )
                                    ) {
                                        Text(text = buildString {
                                            append(stringResource(appCountInfo[index].name))
                                            append(" (${appCountInfo[index].value})")
                                        },
                                            fontSize = 14.nonScaledSp,
                                            maxLines = 1,
                                            modifier = Modifier.basicMarquee()
                                        )
                                    }
                                },
                                menuContent = {}
                            )
                        }
                    }
                    AnimatedContent(
                        targetState = filteredApps.isNotEmpty(),
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        }
                    ) { exist ->
                        if (exist) {
                            LazyVerticalStaggeredGrid(
                                state = listState,
                                columns = StaggeredGridCells.Fixed(1),
                                modifier = Modifier
                                    .background(color = MaterialTheme.colorScheme.surfaceContainer)
                                    .fillMaxHeight()
                                    .fillMaxWidth(if (width < 840.dp) 1f else .7f)
                                    .padding(horizontal = 20.dp)
                                    .clip(
                                        shape = RoundedCornerShape(
                                            topStart = 24.dp,
                                            topEnd = 24.dp
                                        )
                                    ),
                                contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding()), //fix edge to edge
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                items(filteredApps) { app ->
                                    IndividualLine(
                                        title = app.name,
                                        info = buildString {
                                            append(app.packageName.take(25))
                                            append("...\n\n")
                                            append(stringResource(R.string.version))
                                            append(" ")
                                            append(app.versionName)
                                        },
                                        featureTagText = stringResource(R.string.disabled),
                                        showFeatureTag = !app.status,
                                        icon = app.icon,
                                        canLongPress = longPressCopy,
                                        copyTitle = copyTitle,
                                        isFirst = filteredApps.first() == app,
                                        isLast = filteredApps.last() == app,
                                        onClick = {
                                            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data =
                                                    Uri.fromParts("package", app.packageName, null)
                                            })
                                        }
                                    )
                                }
                                staggeredHeader {
                                    Spacer(modifier = Modifier.padding(20.dp))
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(240.dp)
                                        .clip(MaterialShapes.Cookie12Sided.toShape())
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceBright,
                                            shape = MaterialShapes.Cookie12Sided.toShape()
                                        )
                                ) {
                                    Text(
                                        text = stringResource(R.string.no_apps_found),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
                AnimatedVisibility(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    visible = showSearchBar,
                    enter = fadeIn(tween(500)) + slideInVertically(initialOffsetY = { up -> up }, animationSpec = tween(500)),
                    exit = fadeOut(tween(500)) + slideOutVertically(targetOffsetY = { down -> down }, animationSpec = tween(500))
                    ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { newVal ->
                            searchQuery = newVal
                        },
                        modifier = Modifier
                            .onFocusChanged { focus -> isFocused = focus.isFocused }
                            .fillMaxWidth(widthFraction)
                            .padding(bottom = paddingValues.calculateBottomPadding())
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .shadow(elevation = 2.dp, shape = RoundedCornerShape(28.dp))
                            .animateContentSize(tween(120))
                        ,
                        placeholder = {
                            Text(stringResource(R.string.find_app),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false)
                        },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.outline_search_24),
                                contentDescription = "search"
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = ImageVector.vectorResource(R.drawable.cancel_24px),
                                        contentDescription = "clear"
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceDim
                        )
                    )
                }
            }
        }
    }
}