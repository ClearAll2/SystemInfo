package com.lkonlesoft.displayinfo.view.module

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.`object`.NavigationItem
import com.lkonlesoft.displayinfo.utils.BluetoothUtils
import com.lkonlesoft.displayinfo.view.components.CardDashboard
import com.lkonlesoft.displayinfo.view.components.ConfirmActionPopup
import com.lkonlesoft.displayinfo.view.components.FloatingNavBarItem
import com.lkonlesoft.displayinfo.view.components.GeneralStatRow
import com.lkonlesoft.displayinfo.view.components.HeaderForDashboard
import com.lkonlesoft.displayinfo.view.components.HeaderLine
import com.lkonlesoft.displayinfo.view.components.IndividualLine
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.milliseconds


@Composable
fun BluetoothDashboard(
    bluetoothUtils: BluetoothUtils = koinInject(),
    intervalMillis: Long = 5000L,
    onClick: () -> Unit) {
    val context = LocalContext.current
    var refreshKey by remember { mutableIntStateOf(0) }
    val hasBluetoothPermission by remember(refreshKey)  {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val infoList = remember(refreshKey) {
        if (hasBluetoothPermission) bluetoothUtils.getStateData() else emptyList()
    }
    // Auto-refresh every 5 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(intervalMillis.milliseconds)
            refreshKey++ // Triggers recomposition
        }
    }
    CardDashboard(
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            HeaderForDashboard(
                title = stringResource(R.string.connectivity),
                icon = R.drawable.bluetooth_connected_24px
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (hasBluetoothPermission) {
                infoList.forEach {
                    GeneralStatRow(
                        label = stringResource(it.name),
                        value = it.value.toString() + it.extra
                    )
                }
            }
            else {
                GeneralStatRow(
                    label = stringResource(R.string.bluetooth),
                    value = stringResource(R.string.require_permission)
                )
            }
        }
    }
}

@Composable
fun ConnectivityScreen(
    bluetoothUtils: BluetoothUtils = koinInject(),
    longPressCopy: Boolean,
    copyTitle: Boolean,
    paddingValues: PaddingValues) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val layoutDirection = LocalLayoutDirection.current
    var refreshKey by remember { mutableIntStateOf(0) }
    var refreshKey2 by remember { mutableIntStateOf(0) }
    var showWarningPopup by remember { mutableStateOf(false) }
    val hasBluetoothPermission = remember(refreshKey)  {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(context, resources.getString(R.string.permission_granted), Toast.LENGTH_SHORT).show()
            refreshKey++
            refreshKey2++
        }
        else {
            showWarningPopup = !showWarningPopup
        }
    }
    val stateInfoList = remember(refreshKey) { if (hasBluetoothPermission) bluetoothUtils.getStateData() else emptyList() }
    val featuresList = remember(refreshKey2) { if (hasBluetoothPermission) bluetoothUtils.getFeatures() else emptyList() }
    val deviceInfoList = remember(refreshKey2) { if (hasBluetoothPermission) bluetoothUtils.getDeviceData() else emptyList() }
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    AnimatedVisibility(visible = showWarningPopup,
        enter = fadeIn(
            animationSpec = tween(220, delayMillis = 100)
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = tween(220, delayMillis = 100)
        ),
        exit = fadeOut(animationSpec = tween(100))
    ) {
        ConfirmActionPopup(
            content = {},
            mainText = stringResource(id = R.string.permission_denied),
            subText = stringResource(id = R.string.permission_denied_details),
            confirmText = stringResource(id = R.string.settings),
            cancelText = stringResource(id = R.string.cancel),
            onDismiss = {
                showWarningPopup = !showWarningPopup
            },
            onClick = {
                showWarningPopup = !showWarningPopup
                context.startActivity(intent)
            }
        )
    }
    LaunchedEffect(Unit) {
        while (true){
            delay(1000L.milliseconds)
            refreshKey++
            if (refreshKey % 10 == 0) //load device data every 10 seconds
                refreshKey2++
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.surfaceContainer)
            .fillMaxSize()
    ) {
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(
                    animationSpec = tween(220, delayMillis = 100)
                ) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(220, delayMillis = 100)
                ) togetherWith fadeOut(animationSpec = tween(100))
            }
        ) { tab ->
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Adaptive(320.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(
                        top = paddingValues.calculateTopPadding(),
                        start = paddingValues.calculateStartPadding(layoutDirection),
                        end = paddingValues.calculateEndPadding(layoutDirection)
                    )
                    .clip(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding() + 80.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (tab == 0) {
                    item {
                        Column {
                            HeaderLine(title = stringResource(R.string.status))
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || hasBluetoothPermission) {
                                stateInfoList.forEachIndexed { index, item ->
                                    IndividualLine(
                                        title = stringResource(item.name),
                                        info = "${item.value}${item.extra}",
                                        canLongPress = longPressCopy,
                                        copyTitle = copyTitle,
                                        isFirst = index == 0,
                                        isLast = index == stateInfoList.lastIndex
                                    )
                                }
                            } else {
                                IndividualLine(
                                    title = stringResource(R.string.bluetooth),
                                    info = stringResource(R.string.require_permission),
                                    onClick = {
                                        permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                    },
                                    canLongPress = longPressCopy,
                                    copyTitle = copyTitle,
                                    isFirst = true,
                                    isLast = true
                                )
                            }
                        }
                    }
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || hasBluetoothPermission) {
                        item {
                            Column {
                                HeaderLine(title = stringResource(R.string.features))
                                featuresList.forEachIndexed { index, item ->
                                    IndividualLine(
                                        title = stringResource(item.name),
                                        info = item.value.toString(),
                                        canLongPress = longPressCopy,
                                        copyTitle = copyTitle,
                                        isFirst = index == 0,
                                        isLast = index == featuresList.lastIndex
                                    )
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(deviceInfoList) { index, device ->
                        Column {
                            HeaderLine(title = "${stringResource(R.string.connected_devices)} #${index + 1}")
                            device.forEachIndexed { itemIndex, item ->
                                IndividualLine(
                                    title = stringResource(item.name),
                                    info = "${item.value}${item.extra}",
                                    canLongPress = longPressCopy,
                                    copyTitle = copyTitle,
                                    isFirst = itemIndex == 0,
                                    isLast = itemIndex == device.lastIndex
                                )
                            }
                        }
                    }
                }
            }
        }
        if (deviceInfoList.isNotEmpty() && (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || hasBluetoothPermission)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.surfaceContainer
                            )
                        )
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalFloatingToolbar(
                    expanded = true,
                    contentPadding = PaddingValues(4.dp),
                    colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                        toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .padding(horizontal = 16.dp)
                        .navigationBarsPadding(),
                    expandedShadowElevation = 4.dp,
                    content = {
                        FloatingNavBarItem(
                            item = NavigationItem.ConnectivityFeatures,
                            isSelected = selectedTab == 0,
                            onClick = { selectedTab = 0 }
                        )
                        FloatingNavBarItem(
                            item = NavigationItem.ConnectedDevices,
                            isSelected = selectedTab == 1,
                            onClick = { selectedTab = 1 }
                        )
                    }
                )
            }
        }
    }
}