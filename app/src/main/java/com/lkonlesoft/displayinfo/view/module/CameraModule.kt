package com.lkonlesoft.displayinfo.view.module

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.helper.dc.DeviceInfo
import com.lkonlesoft.displayinfo.utils.CameraUtils
import com.lkonlesoft.displayinfo.view.components.CardDashboard
import com.lkonlesoft.displayinfo.view.components.ConfirmActionPopup
import com.lkonlesoft.displayinfo.view.components.GeneralStatRow
import com.lkonlesoft.displayinfo.view.components.GeneralWarning
import com.lkonlesoft.displayinfo.view.components.HeaderForDashboard
import com.lkonlesoft.displayinfo.view.components.HeaderLine
import com.lkonlesoft.displayinfo.view.components.IndividualLine
import com.lkonlesoft.displayinfo.view.components.staggeredHeader
import org.koin.compose.koinInject


@Composable
fun CameraDashboard(
    cameraUtils: CameraUtils = koinInject(),
    onClick: () -> Unit
) {
    val cameraCount = remember { cameraUtils.getCameraCount() }
    CardDashboard(
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            HeaderForDashboard(
                title = stringResource(R.string.camera),
                icon = R.drawable.camera_24px
            )
            Spacer(modifier = Modifier.height(8.dp))
            GeneralStatRow(
                label = stringResource(cameraCount.name),
                value = cameraCount.value.toString()
            )
        }
    }
}

@Composable
fun CameraInfoScreen(
    cameraUtils: CameraUtils = koinInject(),
    paddingValues: PaddingValues,
    longPressCopy: Boolean,
    copyTitle: Boolean,
    showNotice: Boolean
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    var refreshKey by remember { mutableIntStateOf(0) }
    var showWarningPopup by remember { mutableStateOf(false) }
    val hasCameraPermission = remember(refreshKey) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            refreshKey++
        }
        else {
            showWarningPopup = !showWarningPopup
        }
    }
    var cameraInfoList by remember(refreshKey) { mutableStateOf<List<List<DeviceInfo>>>(emptyList()) }
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    
    LaunchedEffect(refreshKey) {
        cameraInfoList = cameraUtils.getAllData()
    }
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
        if (!hasCameraPermission) {
            item {
                Column {
                    HeaderLine(title = stringResource(R.string.status))
                    IndividualLine(
                        title = stringResource(R.string.camera),
                        info = stringResource(R.string.require_permission),
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        canLongPress = longPressCopy,
                        copyTitle = copyTitle,
                        isFirst = true,
                        isLast = true
                    )
                }
            }
        }
        
        itemsIndexed(cameraInfoList) { index, cameraItemList ->
            Column {
                HeaderLine(title = buildString {
                    append(stringResource(R.string.camera))
                    append(" #${index+1}")
                })
                cameraItemList.forEach {
                    IndividualLine(title = stringResource(it.name),
                        info = it.value.toString() + it.extra,
                        canLongPress = longPressCopy,
                        copyTitle = copyTitle,
                        isFirst = cameraItemList.first() == it,
                        isLast = cameraItemList.last() == it
                    )
                }
            }
        }
        if (showNotice) {
            item {
                GeneralWarning(
                    title = R.string.camera_notice_title,
                    text = R.string.camera_notice
                )
            }
        }
        staggeredHeader {
            Spacer(modifier = Modifier.padding(20.dp))
        }
    }
}