package com.lkonlesoft.displayinfo.view.module

import android.hardware.Sensor
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.utils.SensorUtils
import com.lkonlesoft.displayinfo.view.components.CardDashboard
import com.lkonlesoft.displayinfo.view.components.GeneralDialogPopup
import com.lkonlesoft.displayinfo.view.components.GeneralStatRow
import com.lkonlesoft.displayinfo.view.components.HeaderForDashboard
import com.lkonlesoft.displayinfo.view.components.IndividualLine
import com.lkonlesoft.displayinfo.view.components.staggeredHeader
import kotlinx.coroutines.launch

@Composable
fun SensorsDashboard(onClick: () -> Unit) {
    val context = LocalContext.current
    val sensorCount = remember { SensorUtils(context).getSensorCount() }

    CardDashboard(
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            HeaderForDashboard(
                title = stringResource(R.string.sensors),
                icon = R.drawable.sensors_24px
            )
            Spacer(modifier = Modifier.height(12.dp))
            GeneralStatRow(
                stringResource(R.string.sensor_count),
                sensorCount.toString()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SensorsScreen(longPressCopy: Boolean, copyTitle: Boolean, paddingValues: PaddingValues) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val layoutDirection = LocalLayoutDirection.current
    val sensorUtils = remember { SensorUtils(context) }
    val sensorList = remember { sensorUtils.getSensorList() }
    val detailsSheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden))
    var showDetailsSheet by rememberSaveable { mutableStateOf(false) }
    var selectedSensor: Sensor? by remember { mutableStateOf(null) }
    val isLargeScreen = LocalWindowInfo.current.containerDpSize.width > 600.dp
    val dismissAction: () -> Unit = {
        if (!isLargeScreen) {
            coroutineScope.launch {
                detailsSheetState.hide()
            }.invokeOnCompletion { showDetailsSheet = false }
        }
        else
            showDetailsSheet = false
        selectedSensor = null
    }
    val detailsContent: @Composable () -> Unit = {
        selectedSensor?.let {
            Column(modifier = Modifier.padding(vertical = 20.dp, horizontal = 20.dp).navigationBarsPadding()) {
                val details = remember { sensorUtils.getSensorDetails(selectedSensor!!) }
                details.forEachIndexed { index, it ->
                    val isFirst = index == 0
                    val isLast = index == details.lastIndex
                    IndividualLine(
                        title = stringResource(it.name),
                        info = "${it.value}${it.extra}",
                        canLongPress = longPressCopy,
                        copyTitle = copyTitle,
                        isFirst = isFirst,
                        isLast = isLast
                    )
                }
            }
        }
    }
    val sheetContent: @Composable () -> Unit = {
        if (!isLargeScreen) {
            ModalBottomSheet(
                sheetState = detailsSheetState,
                contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
                onDismissRequest = dismissAction
            ) {
                detailsContent()
            }
        }
        else {
            GeneralDialogPopup(
                content = detailsContent,
                onDismiss = dismissAction
            )
        }
    }
    AnimatedContent(
        targetState = sensorList.isEmpty(),
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        }
    ) { empty ->
        if (empty) {
            Box(modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center) {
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
                        text = stringResource(R.string.no_sensors_found),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        else {
            Column(modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally) {
                LazyVerticalStaggeredGrid (
                    columns = StaggeredGridCells.Fixed(1),
                    modifier = Modifier
                        .fillMaxWidth(if (!isLargeScreen) 1f else .7f)
                        .padding(horizontal = 20.dp)
                        .padding(top = paddingValues.calculateTopPadding(),
                            start = paddingValues.calculateStartPadding(layoutDirection),
                            end = paddingValues.calculateEndPadding(layoutDirection))
                        .clip(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding()),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(sensorList) { sensor ->
                        val isFirst = sensor == sensorList.first()
                        val isLast = sensor == sensorList.last()
                        IndividualLine(
                            title = sensor.name,
                            info = sensor.vendor,
                            canLongPress = longPressCopy,
                            copyTitle = copyTitle,
                            isFirst = isFirst,
                            isLast = isLast,
                            onClick = {
                                selectedSensor = sensor
                                showDetailsSheet = true
                            }
                        )
                    }
                    staggeredHeader {
                        Spacer(modifier = Modifier.padding(20.dp))
                    }
                }
            }
        }
    }
    if (showDetailsSheet) {
        sheetContent()
    }
}
