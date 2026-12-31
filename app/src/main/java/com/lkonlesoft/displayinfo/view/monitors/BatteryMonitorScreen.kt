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
import com.lkonlesoft.displayinfo.utils.BatteryUtils
import com.lkonlesoft.displayinfo.utils.ChargingState
import com.lkonlesoft.displayinfo.view.components.GeneralStatRow
import com.lkonlesoft.displayinfo.view.components.LiveChart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.util.Locale
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun BatteryMonitorScreen(
    batteryUtils: BatteryUtils = koinInject(),
    paddingValues: PaddingValues
) {
    val layoutDirection = LocalLayoutDirection.current
    var state by remember { mutableStateOf<ChargingState?>(null) }
    var thermalStatus by remember { mutableStateOf("") }
    var refreshInterval by remember { mutableLongStateOf(1000L) }
    val rawCurrentHistory = remember { mutableListOf<Float>() }
    val rawTempHistory = remember { mutableListOf<Float>() }
    var currentHistory by remember { mutableStateOf(listOf<Float>()) }
    var tempHistory by remember { mutableStateOf(listOf<Float>()) }

    LaunchedEffect(refreshInterval) {
        while (true) {
            withContext(Dispatchers.IO) {
                val currentState = batteryUtils.getChargingState()
                val currentThermal = batteryUtils.getThermalStatusString()
                state = currentState
                thermalStatus = currentThermal

                val absCurrent = abs(currentState.currentMa).toFloat()
                rawCurrentHistory.add(absCurrent)
                if (rawCurrentHistory.size > 30) rawCurrentHistory.removeAt(0)
                val maxCurrent = maxOf(500f, (rawCurrentHistory.maxOrNull() ?: 500f) * 1.1f)
                currentHistory = rawCurrentHistory.map { ((it / maxCurrent) * 100f).coerceIn(0f, 100f) }

                val tempVal = if (currentState.tempC > 0f) currentState.tempC else 0f
                rawTempHistory.add(tempVal)
                if (rawTempHistory.size > 30) rawTempHistory.removeAt(0)
                val minTemp = (rawTempHistory.minOrNull() ?: 0f) - 2f
                val maxTemp = (rawTempHistory.maxOrNull() ?: 60f) + 2f
                val tempRange = (maxTemp - minTemp).coerceAtLeast(4f)
                tempHistory = rawTempHistory.map { (((it - minTemp) / tempRange) * 100f).coerceIn(0f, 100f) }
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

        // Power & Current Card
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
                                imageVector = ImageVector.vectorResource(R.drawable.battery_android_4_24px),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(R.string.power),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${state?.currentMa ?: 0} mA",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    state?.let { s ->
                        GeneralStatRow(
                            stringResource(R.string.power),
                            String.format(Locale.US, "%.2f W", s.wattage)
                        )
                        GeneralStatRow(
                            stringResource(R.string.voltage),
                            if (s.voltageV > 0f) String.format(Locale.US, "%.2f V", s.voltageV) else stringResource(R.string.n_a)
                        )
                        GeneralStatRow(stringResource(R.string.status), s.statusStr)
                        GeneralStatRow(stringResource(R.string.plug_type), s.plugType)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LiveChart(
                        dataPoints = currentHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        lineColor = MaterialTheme.colorScheme.primary,
                        fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    )
                }
            }
        }

        // Temperature & Thermal Card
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
                                imageVector = ImageVector.vectorResource(R.drawable.thermometer),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(R.string.temperature),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if ((state?.tempC ?: -1f) > 0f) "${state?.tempC} °C" else stringResource(R.string.n_a),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    state?.let { s ->
                        GeneralStatRow(stringResource(R.string.battery_level), "${s.level}%")
                        GeneralStatRow(stringResource(R.string.thermal_status), thermalStatus)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LiveChart(
                        dataPoints = tempHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        lineColor = MaterialTheme.colorScheme.secondary,
                        fillColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                    )
                }
            }
        }
    }
}
