package com.lkonlesoft.displayinfo.view.monitors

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.utils.MemorySnapshot
import com.lkonlesoft.displayinfo.utils.StorageUtils
import com.lkonlesoft.displayinfo.view.components.GeneralStatRow
import com.lkonlesoft.displayinfo.view.components.LiveChart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MemoryMonitorScreen(
    storageUtils: StorageUtils = koinInject(),
    paddingValues: PaddingValues
) {
    val layoutDirection = LocalLayoutDirection.current
    var snapshot by remember { mutableStateOf<MemorySnapshot?>(null) }
    var refreshInterval by remember { mutableLongStateOf(1000L) }
    var usageHistory by remember { mutableStateOf(listOf<Float>()) }

    LaunchedEffect(refreshInterval) {
        while (true) {
            withContext(Dispatchers.IO) {
                val current = storageUtils.getMemorySnapshot()
                snapshot = current
                val updated = usageHistory.toMutableList()
                updated.add(current.usagePercent)
                if (updated.size > 30) updated.removeAt(0)
                usageHistory = updated
            }
            delay(refreshInterval.milliseconds)
        }
    }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(320.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = paddingValues.calculateTopPadding(),
                start = paddingValues.calculateStartPadding(layoutDirection),
                end = paddingValues.calculateEndPadding(layoutDirection)
            )
            .padding(horizontal = 20.dp)
            .clip(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding()),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalItemSpacing = 16.dp
    ) {
        item {
            Card(
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = refreshInterval == 500L,
                            onClick = { refreshInterval = 500L },
                            label = { Text("0.5s") }
                        )
                        FilterChip(
                            selected = refreshInterval == 1000L,
                            onClick = { refreshInterval = 1000L },
                            label = { Text("1s") }
                        )
                        FilterChip(
                            selected = refreshInterval == 2000L,
                            onClick = { refreshInterval = 2000L },
                            label = { Text("2s") }
                        )
                    }
                }
            }
        }


        // RAM Usage Overview Card
        item {
            Card(
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.memory_24px),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(R.string.memory),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${(snapshot?.usagePercent ?: 0f).toInt()}%",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { ((snapshot?.usagePercent ?: 0f) / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    snapshot?.let { mem ->
                        GeneralStatRow(stringResource(R.string.used_ram), "${mem.usedMb} MB")
                        GeneralStatRow(stringResource(R.string.available_ram), "${mem.availableMb} MB")
                        GeneralStatRow(stringResource(R.string.total_ram), "${mem.totalMb} MB")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LiveChart(
                        dataPoints = usageHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        lineColor = MaterialTheme.colorScheme.primary,
                        fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    )
                }
            }
        }

        // Additional Memory Details Card
        item {
            Card(
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    snapshot?.let { mem ->
                        GeneralStatRow(
                            stringResource(R.string.low_memory),
                            if (mem.lowMemory) stringResource(R.string.yes) else stringResource(R.string.no)
                        )
                        GeneralStatRow(
                            stringResource(R.string.memory_threshold),
                            "${mem.thresholdMb} MB"
                        )
                        if (mem.cachedMb >= 0L) {
                            GeneralStatRow(
                                stringResource(R.string.cached),
                                "${mem.cachedMb} MB"
                            )
                        }
                        if (mem.swapTotalMb >= 0L && mem.swapUsedMb >= 0L) {
                            GeneralStatRow(
                                stringResource(R.string.swap),
                                "${mem.swapUsedMb} / ${mem.swapTotalMb} MB"
                            )
                        }
                    }
                }
            }
        }
    }
}
