package com.lkonlesoft.displayinfo.`object`

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.lkonlesoft.displayinfo.R
import com.lkonlesoft.displayinfo.ui.theme.AndroidColor
import com.lkonlesoft.displayinfo.ui.theme.AppsColor
import com.lkonlesoft.displayinfo.ui.theme.BatteryColor
import com.lkonlesoft.displayinfo.ui.theme.CameraColor
import com.lkonlesoft.displayinfo.ui.theme.ConnectivityColor
import com.lkonlesoft.displayinfo.ui.theme.DisplayColor
import com.lkonlesoft.displayinfo.ui.theme.MemoryColor
import com.lkonlesoft.displayinfo.ui.theme.NetworkColor
import com.lkonlesoft.displayinfo.ui.theme.Pink80
import com.lkonlesoft.displayinfo.ui.theme.SensorsColor
import com.lkonlesoft.displayinfo.ui.theme.SoCColor
import com.lkonlesoft.displayinfo.ui.theme.StorageColor
import com.lkonlesoft.displayinfo.ui.theme.SystemColor

sealed class NavigationItem (
    @param:StringRes val name: Int,
    val route: String,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int,
    val color: Color = Color.Transparent){
    data object Home: NavigationItem(name = R.string.home, route = "home", R.drawable.home_24px, R.drawable.filled_home_24px)
    data object Test: NavigationItem(name = R.string.tests, route = "tests", R.drawable.troubleshoot_24px, R.drawable.troubleshoot_24px)
    data object Monitors: NavigationItem(name = R.string.monitors, route = "monitors", R.drawable.monitoring_24px, R.drawable.monitoring_24px)
    data object About: NavigationItem(name = R.string.about, route = "about", R.drawable.outline_info_24, R.drawable.outline_info_24)
    data object System: NavigationItem(name = R.string.system, route = "system", R.drawable.manufacturing_24px, R.drawable.manufacturing_24px,
        SystemColor
    )
    data object Android: NavigationItem(name = R.string.android, route = "android", R.drawable.outline_android_24, R.drawable.outline_android_24,
        AndroidColor
    )
    data object Display: NavigationItem(name = R.string.display, route = "display", R.drawable.mobile_text_24px, R.drawable.mobile_text_24px,
        DisplayColor
    )
    data object Battery: NavigationItem(name = R.string.battery, route = "battery", R.drawable.battery_android_4_24px, R.drawable.battery_android_4_24px,
        BatteryColor
    )
    data object Memory: NavigationItem(name = R.string.memory, route = "memory", R.drawable.memory_24px, R.drawable.memory_24px,
        MemoryColor
    )
    data object Storage: NavigationItem(name = R.string.storage, route = "storage", R.drawable.outline_storage_24, R.drawable.outline_storage_24,
        StorageColor
    )
    data object Network: NavigationItem(name = R.string.network, route = "network", R.drawable.android_cell_4_bar_24px, R.drawable.android_cell_4_bar_24px,
        NetworkColor
    )
    data object SOC: NavigationItem(name = R.string.soc, route = "soc", R.drawable.developer_board_24px, R.drawable.developer_board_24px,
        SoCColor
    )
    data object Camera: NavigationItem(name = R.string.camera, route = "camera", R.drawable.camera_24px, R.drawable.camera_24px,
        CameraColor
    )
    data object Connectivity: NavigationItem(name = R.string.connectivity, route = "connectivity", R.drawable.bluetooth_connected_24px, R.drawable.bluetooth_connected_24px,
        ConnectivityColor
    )
    data object Settings: NavigationItem(name = R.string.settings, route = "settings", R.drawable.rounded_settings_24, R.drawable.settings_24px)
    data object Apps: NavigationItem(name = R.string.apps, route = "apps", R.drawable.outline_apps_24, R.drawable.outline_apps_24,
        AppsColor
    )
    data object Media: NavigationItem(name = R.string.media, route = "media", R.drawable.slideshow_24px, R.drawable.slideshow_24px,
        Pink80
    )
    data object Sensors: NavigationItem(name = R.string.sensors, route = "sensors", R.drawable.sensors_24px, R.drawable.sensors_24px,
        SensorsColor
    )

    //Tests

    data object ColorTest: NavigationItem(name = R.string.color_test_title, route = "colorTest", R.drawable.colors_24px, R.drawable.colors_24px)
    data object TouchTest: NavigationItem(name = R.string.touch_test_title, route = "touchTest", R.drawable.touch_app_24px, R.drawable.touch_app_24px)
    data object FlashlightTest: NavigationItem(name = R.string.flashlight_test_title, route = "flashlightTest", R.drawable.flashlight_on_24px, R.drawable.flashlight_on_24px)
    data object VibrationTest: NavigationItem(name = R.string.vibration_test_title, route = "vibrationTest", R.drawable.mobile_vibrate_24px, R.drawable.mobile_vibrate_24px)
    data object LightSensorTest: NavigationItem(name = R.string.light_sensor_test_title, route = "lightSensorTest", R.drawable.lightbulb_24px, R.drawable.lightbulb_24px)
    data object ProximityTest: NavigationItem(name = R.string.proximity_test_title, route = "proximityTest", R.drawable.radar_24px, R.drawable.radar_24px)
    data object AccelerometerTest: NavigationItem(name = R.string.accelerometer_test_title, route = "accelerometerTest", R.drawable.mobile_rotate_24px, R.drawable.mobile_rotate_24px)
    data object GpsTest: NavigationItem(name = R.string.gps_test_title, route = "gpsTest", R.drawable.location_on, R.drawable.location_on)

    //Monitors
    data object CPUMonitor: NavigationItem(name = R.string.cpu_usage, route = "cpuMonitor", R.drawable.developer_board_24px, R.drawable.developer_board_24px)
    data object NetworkMonitor: NavigationItem(name = R.string.network_monitor, route = "networkMonitor", R.drawable.network_check_24px, R.drawable.network_check_24px)
    data object MemoryMonitor: NavigationItem(name = R.string.memory_monitor, route = "memoryMonitor", R.drawable.memory_24px, R.drawable.memory_24px)
    data object BatteryMonitor: NavigationItem(name = R.string.battery_monitor, route = "batteryMonitor", R.drawable.battery_android_4_24px, R.drawable.battery_android_4_24px)

    //extra
    data object ConnectivityFeatures: NavigationItem(name = R.string.features, route = "connectivityFeatures",R.drawable.bluetooth_connected_24px, R.drawable.bluetooth_connected_24px)
    data object ConnectedDevices: NavigationItem(name = R.string.connected_devices, route = "connectedDevices", R.drawable.devices_other, R.drawable.devices_other)

}
