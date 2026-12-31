package com.lkonlesoft.displayinfo.view.module

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.helper.dc.DeviceInfo
import com.lkonlesoft.displayinfo.utils.StorageUtils
import com.lkonlesoft.displayinfo.view.components.BigPercentageValue
import com.lkonlesoft.displayinfo.view.components.CardDashboard
import com.lkonlesoft.displayinfo.view.components.GeneralProgressBar
import com.lkonlesoft.displayinfo.view.components.GeneralStatRow
import com.lkonlesoft.displayinfo.view.components.HeaderForDashboard
import com.lkonlesoft.displayinfo.view.components.HeaderLine
import com.lkonlesoft.displayinfo.view.components.IndividualLine
import com.lkonlesoft.displayinfo.view.components.header
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MemoryDashBoard(
    storageUtils: StorageUtils = koinInject(),
    intervalMillis: Long = 5000L,
    onClick: () -> Unit
) {
    var refreshKey by remember { mutableIntStateOf(0) }
    val ramInfoList = remember (refreshKey) { storageUtils.getRAMInfo() }
    val detailsInfo = remember(ramInfoList) { ramInfoList.filter { it.type != 1 } }

    // Auto-refresh every 5 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(intervalMillis.milliseconds)
            refreshKey++ // Triggers recomposition
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
    ) {
        Column(Modifier.padding(16.dp)) {
            HeaderForDashboard(
                title = stringResource(R.string.memory),
                icon = R.drawable.memory_24px
            )
            BigPercentageValue(value = ramInfoList.first().value.toString(), fontSize = 36.sp)
            Spacer(Modifier.height(12.dp))
            GeneralProgressBar(
                (ramInfoList[2].value as Number).toLong(),
                (ramInfoList[3].value as Number).toLong(),
                1
            )
            Spacer(modifier = Modifier.height(12.dp))
            detailsInfo.forEach {
                GeneralStatRow(stringResource(it.name), it.value.toString() + it.extra)
            }
        }
    }
}

@Composable
fun StorageDashboard(
    storageUtils: StorageUtils = koinInject(),
    intervalMillis: Long = 60000L,
    onClick: () -> Unit
) {
    var internalStorageStats by remember { mutableStateOf<List<DeviceInfo>>(emptyList()) }
    val detailsInfo = remember(internalStorageStats) { internalStorageStats.filter { it != internalStorageStats.first() } }
    // Auto-refresh every 60 seconds
    LaunchedEffect(Unit) {
        while (true) {
            withContext(Dispatchers.IO) {
                internalStorageStats = storageUtils.getInternalStorageInfo()
            }
            delay(intervalMillis.milliseconds)
        }
    }

    CardDashboard(
        onClick = onClick
    ) {
        Column(Modifier.padding(16.dp)) {
            HeaderForDashboard(
                title = stringResource(R.string.storage),
                icon = R.drawable.outline_storage_24
            )
            if (internalStorageStats.isNotEmpty()) {
                BigPercentageValue(
                    value = internalStorageStats.first().value.toString(),
                    fontSize = 36.sp
                )
                Spacer(Modifier.height(12.dp))
                GeneralProgressBar(
                    (internalStorageStats[2].value as Number).toLong(),
                    (internalStorageStats[3].value as Number).toLong(),
                    1
                )
                Spacer(modifier = Modifier.height(12.dp))
                detailsInfo.forEach {
                    GeneralStatRow(
                        stringResource(it.name),
                        if (it.type == 0) it.extra else it.value.toString() + it.extra
                    )
                }
            }
        }
    }
}

@Composable
fun MemoryScreen(
    storageUtils: StorageUtils = koinInject(),
    longPressCopy: Boolean,
    copyTitle: Boolean,
    paddingValues: PaddingValues,
    onMemoryMonitorClick: () -> Unit = {}
) {
    val layoutDirection = LocalLayoutDirection.current
    var refreshKey by remember { mutableIntStateOf(0) }
    val ramInfo = remember(refreshKey) { storageUtils.getRAMInfo() }
    val filteredRamInfo = remember(ramInfo) { ramInfo.filter { it != ramInfo.first() } }
    // Auto-refresh every 2 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000L.milliseconds)
            refreshKey++ // Triggers recomposition
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(320.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(start = paddingValues.calculateStartPadding(layoutDirection),
                end = paddingValues.calculateEndPadding(layoutDirection),
                top = paddingValues.calculateTopPadding())
            .clip(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding()),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                BigPercentageValue(value = ramInfo.first().value.toString())
                GeneralProgressBar(
                    (ramInfo[2].value as Number).toLong(), (ramInfo[3].value as Number).toLong(), 1,
                    height = 32.dp,
                    verticalPadding = 15.dp
                )
                filteredRamInfo.forEach {
                    IndividualLine(title = stringResource(it.name),
                        info = it.value.toString() + it.extra,
                        canLongPress = longPressCopy,
                        copyTitle = copyTitle,
                        isFirst = filteredRamInfo.first() == it,
                        isLast = filteredRamInfo.last() == it
                    )
                }
                FilledTonalButton(
                    modifier = Modifier.padding(top = 8.dp),
                    shapes = ButtonDefaults.shapes(),
                    onClick = onMemoryMonitorClick
                ) {
                    Text(stringResource(R.string.memory_monitor))
                    Icon(
                        modifier = Modifier.padding(start = 8.dp),
                        imageVector = ImageVector.vectorResource(R.drawable.open_in_new_24px),
                        contentDescription = null
                    )
                }
            }
        }
        header {
            Spacer(modifier = Modifier.padding(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StorageScreen(
    storageUtils: StorageUtils = koinInject(),
    longPressCopy: Boolean,
    copyTitle: Boolean,
    paddingValues: PaddingValues
) {
    val layoutDirection = LocalLayoutDirection.current
    var isLoading by remember { mutableStateOf(true) }
    var internalStorageStats by remember { mutableStateOf<List<DeviceInfo>>(emptyList()) }
    val detailsInternal = remember(internalStorageStats) { internalStorageStats.filter { it != internalStorageStats.first() } }
    var externalStorageStats by remember { mutableStateOf<List<DeviceInfo>>(emptyList()) }
    val detailsExternal = remember(externalStorageStats) { externalStorageStats.filter { it != externalStorageStats.first() } }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            internalStorageStats = storageUtils.getInternalStorageInfo()
            externalStorageStats = storageUtils.getExternalStorageInfo()
        }
        isLoading = false
    }
    AnimatedContent (targetState = isLoading,
        transitionSpec = { fadeIn() togetherWith fadeOut() }) { loading ->
        if (loading) {
            Box(
                modifier = Modifier.background(color = MaterialTheme.colorScheme.surfaceContainer).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ContainedLoadingIndicator(
                    modifier = Modifier.size(100.dp)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(320.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(
                        start = paddingValues.calculateStartPadding(layoutDirection),
                        end = paddingValues.calculateEndPadding(layoutDirection),
                        top = paddingValues.calculateTopPadding())
                    .clip(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding()),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (detailsInternal.isNotEmpty()) {
                    item {
                        Column {
                            HeaderLine(title = stringResource(R.string.internal_storage))
                            BigPercentageValue(value = internalStorageStats.first().value.toString())
                            GeneralProgressBar(
                                (internalStorageStats[2].value as Number).toLong(),
                                (internalStorageStats[3].value as Number).toLong(),
                                1,
                                height = 32.dp,
                                verticalPadding = 15.dp
                            )
                            detailsInternal.forEach {
                                IndividualLine(
                                    title = stringResource(it.name),
                                    info = if (it.type == 0) it.extra else it.value.toString() + it.extra,
                                    canLongPress = longPressCopy,
                                    copyTitle = copyTitle,
                                    isFirst = detailsInternal.first() == it,
                                    isLast = detailsInternal.last() == it
                                )
                            }
                        }
                    }
                }
                if (externalStorageStats.isNotEmpty()) {
                    item {
                        Column {
                            HeaderLine(title = stringResource(R.string.external_storage))
                            BigPercentageValue(value = externalStorageStats.first().value.toString())
                            GeneralProgressBar(
                                (externalStorageStats[2].value as Number).toLong(),
                                (externalStorageStats[3].value as Number).toLong(),
                                1,
                                height = 32.dp,
                                verticalPadding = 15.dp
                            )
                            detailsExternal.forEach {
                                IndividualLine(
                                    title = stringResource(it.name),
                                    info = if (it.type == 0) it.extra else it.value.toString() + it.extra,
                                    canLongPress = longPressCopy,
                                    copyTitle = copyTitle,
                                    isFirst = detailsExternal.first() == it,
                                    isLast = detailsExternal.last() == it
                                )
                            }
                        }
                    }
                }
                header {
                    Spacer(modifier = Modifier.padding(20.dp))
                }
            }
        }
    }
}
