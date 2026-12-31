package com.lkonlesoft.displayinfo.view

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.lkonlesoft.displayinfo.`object`.NavigationItem
import com.lkonlesoft.displayinfo.view.module.AndroidScreen
import com.lkonlesoft.displayinfo.view.module.AppsScreen
import com.lkonlesoft.displayinfo.view.module.BatteryScreen
import com.lkonlesoft.displayinfo.view.module.CameraInfoScreen
import com.lkonlesoft.displayinfo.view.module.ConnectivityScreen
import com.lkonlesoft.displayinfo.view.module.DisplayScreen
import com.lkonlesoft.displayinfo.view.module.HardwareScreen
import com.lkonlesoft.displayinfo.view.module.MediaScreen
import com.lkonlesoft.displayinfo.view.module.MemoryScreen
import com.lkonlesoft.displayinfo.view.module.MonitorsScreen
import com.lkonlesoft.displayinfo.view.module.NetworkScreen
import com.lkonlesoft.displayinfo.view.module.SensorsScreen
import com.lkonlesoft.displayinfo.view.module.StorageScreen
import com.lkonlesoft.displayinfo.view.module.SystemScreen
import com.lkonlesoft.displayinfo.view.module.TestScreen
import com.lkonlesoft.displayinfo.view.monitors.BatteryMonitorScreen
import com.lkonlesoft.displayinfo.view.monitors.CpuMonitorScreen
import com.lkonlesoft.displayinfo.view.monitors.MemoryMonitorScreen
import com.lkonlesoft.displayinfo.view.monitors.NetworkMonitorScreen
import com.lkonlesoft.displayinfo.view.test.AccelerometerTestScreen
import com.lkonlesoft.displayinfo.view.test.ColorTestScreen
import com.lkonlesoft.displayinfo.view.test.FlashlightTestScreen
import com.lkonlesoft.displayinfo.view.test.GpsTestScreen
import com.lkonlesoft.displayinfo.view.test.LightSensorTestScreen
import com.lkonlesoft.displayinfo.view.test.ProximityTestScreen
import com.lkonlesoft.displayinfo.view.test.TouchTestScreen
import com.lkonlesoft.displayinfo.view.test.VibrationTestScreen
import com.lkonlesoft.displayinfo.viewmodel.SettingsViewModel

@Composable
fun MainNavigation(
    modifier: Modifier,
    settings: SettingsViewModel,
    navController: NavHostController,
    currentRoute: String?,
    paddingValues: PaddingValues
) {
    val longPressCopy by settings.longPressCopy.collectAsStateWithLifecycle()
    val copyTitle by settings.copyTitle.collectAsStateWithLifecycle()
    val showNotice by settings.showNotice.collectAsStateWithLifecycle()
    NavHost(
        modifier = modifier.background(color = MaterialTheme.colorScheme.surfaceContainer),
        navController = navController,
        startDestination = NavigationItem.Home.route,
        predictivePopExitTransition = {
            slideOutOfContainer(targetOffset = { -it },
                towards = AnimatedContentTransitionScope.SlideDirection.Left) +
                    ExitTransition.KeepUntilTransitionsFinished
        },
        predictivePopEnterTransition = {
            scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(220, delayMillis = 100)
            ) + slideIntoContainer(initialOffset = { it }, towards = AnimatedContentTransitionScope.SlideDirection.Right)
        },
        enterTransition = {
            fadeIn(
                animationSpec = tween(220, delayMillis = 100)
            ) + scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(220, delayMillis = 100)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(100))
        },
        popEnterTransition = {
            fadeIn(
                animationSpec = tween(220, delayMillis = 100)
            ) + scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(220, delayMillis = 100)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(100))
        }
    ) {
        composable(
            route = NavigationItem.Settings.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Settings.route}"
                }
            )) {
            SettingsScreen(
                settings = settings,
                paddingValues = paddingValues,
                onAboutClick = {
                    navController.navigate(NavigationItem.About.route)
                }
            )
        }
        composable(
            route = NavigationItem.About.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.About.route}"
                }
            )) {
            AboutScreen(paddingValues = paddingValues)
        }

        composable(
            route = NavigationItem.Home.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Home.route}"
                }
            )) {
            val currentView by settings.currentView.collectAsStateWithLifecycle()
            HomeScreen(
                navController = navController,
                currentRoute = currentRoute,
                currentView = currentView,
                paddingValues = paddingValues
            )
        }
        composable(
            route = NavigationItem.System.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.System.route}"
                }
            )) {
            SystemScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle
            )
        }
        composable(
            route = NavigationItem.Android.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Android.route}"
                }
            )) {
            AndroidScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle
            )
        }
        composable(
            route = NavigationItem.SOC.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.SOC.route}"
                }
            )) {
            HardwareScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle,
                showNotice = showNotice,
                onMonitorsClick = {
                    navController.navigate(NavigationItem.CPUMonitor.route)
                }
            )
        }
        composable(
            route = NavigationItem.Display.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Display.route}"
                }
            )) {
            DisplayScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle
            )
        }
        composable(
            route = NavigationItem.Battery.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Battery.route}"
                }
            )) {
            BatteryScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle,
                showNotice = showNotice,
                onBatteryMonitorClick = {
                    navController.navigate(NavigationItem.BatteryMonitor.route)
                }
            )
        }
        composable(
            route = NavigationItem.Memory.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Memory.route}"
                }
            )) {
            MemoryScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle,
                onMemoryMonitorClick = {
                    navController.navigate(NavigationItem.MemoryMonitor.route)
                }
            )
        }
        composable(
            route = NavigationItem.Storage.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Storage.route}"
                })
        ) {
            StorageScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle
            )
        }
        composable(
            route = NavigationItem.Network.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Network.route}"
                }
            )) {
            NetworkScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle,
                onNetworkMonitorClick = {
                    navController.navigate(NavigationItem.NetworkMonitor.route)
                }
            )
        }
        composable(
            route = NavigationItem.Camera.route, deepLinks = listOf(
            navDeepLink {
                uriPattern = "si://info/${NavigationItem.Camera.route}"
            }
        )) {
            CameraInfoScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle,
                showNotice = showNotice
            )
        }
        composable(
            route = NavigationItem.Connectivity.route, deepLinks = listOf(
            navDeepLink {
                uriPattern = "si://info/${NavigationItem.Connectivity.route}"
            }
        )) {
            ConnectivityScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle
            )
        }
        composable(
            route = NavigationItem.Media.route, deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Media.route}"
                }
            )) {
            MediaScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle,
                showNotice = showNotice
            )
        }
        composable(
            route = NavigationItem.Apps.route, deepLinks = listOf(
            navDeepLink {
                uriPattern = "si://info/${NavigationItem.Apps.route}"
            }
        )) {
            AppsScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle
            )
        }
        composable(
            route = NavigationItem.Sensors.route, deepLinks = listOf(
            navDeepLink {
                uriPattern = "si://info/${NavigationItem.Sensors.route}"
            }
        )) {
            SensorsScreen(
                paddingValues = paddingValues,
                longPressCopy = longPressCopy,
                copyTitle = copyTitle
            )
        }
        composable(
            route = NavigationItem.Test.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Test.route}"
                }
            )) {
            TestScreen(
                navController = navController,
                currentRoute = currentRoute,
                paddingValues = paddingValues
            )
        }
        composable(
            route = NavigationItem.ColorTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.ColorTest.route}"
                }
            )) {
            ColorTestScreen {
                navController.navigateUp()
            }
        }
        composable(
            route = NavigationItem.TouchTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.TouchTest.route}"
                }
            )) {
            TouchTestScreen {
                navController.navigateUp()
            }
        }
        composable(
            route = NavigationItem.FlashlightTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.FlashlightTest.route}"
                }
            )) {
            FlashlightTestScreen (paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.VibrationTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.VibrationTest.route}"
                }
            )) {
            VibrationTestScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.LightSensorTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.LightSensorTest.route}"
                }
            )) {
            LightSensorTestScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.ProximityTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.ProximityTest.route}"
                }
            )) {
            ProximityTestScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.AccelerometerTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.AccelerometerTest.route}"
                }
            )) {
            AccelerometerTestScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.GpsTest.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.GpsTest.route}"
                }
            )) {
            GpsTestScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.Monitors.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.Monitors.route}"
                }
            )) {
            MonitorsScreen(navController = navController, currentRoute = currentRoute, paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.CPUMonitor.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.CPUMonitor.route}"
                }
            )) {
            CpuMonitorScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.NetworkMonitor.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.NetworkMonitor.route}"
                }
            )) {
            NetworkMonitorScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.MemoryMonitor.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.MemoryMonitor.route}"
                }
            )) {
            MemoryMonitorScreen(paddingValues = paddingValues)
        }
        composable(
            route = NavigationItem.BatteryMonitor.route,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "si://info/${NavigationItem.BatteryMonitor.route}"
                }
            )) {
            BatteryMonitorScreen(paddingValues = paddingValues)
        }
    }
}
