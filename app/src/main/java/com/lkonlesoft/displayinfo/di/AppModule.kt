package com.lkonlesoft.displayinfo.di

import com.lkonlesoft.displayinfo.helper.SettingsManager
import com.lkonlesoft.displayinfo.utils.AndroidUtils
import com.lkonlesoft.displayinfo.utils.BatteryUtils
import com.lkonlesoft.displayinfo.utils.BluetoothUtils
import com.lkonlesoft.displayinfo.utils.CameraUtils
import com.lkonlesoft.displayinfo.utils.DisplayUtils
import com.lkonlesoft.displayinfo.utils.MediaUtils
import com.lkonlesoft.displayinfo.utils.NetworkUtils
import com.lkonlesoft.displayinfo.utils.PackageUtils
import com.lkonlesoft.displayinfo.utils.SensorUtils
import com.lkonlesoft.displayinfo.utils.SocUtils
import com.lkonlesoft.displayinfo.utils.StorageUtils
import com.lkonlesoft.displayinfo.utils.SystemUtils
import com.lkonlesoft.displayinfo.viewmodel.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { SettingsManager.getInstance(androidContext()) }
    viewModelOf(::SettingsViewModel)

    singleOf(::AndroidUtils)
    singleOf(::PackageUtils)
    singleOf(::BluetoothUtils)
    singleOf(::CameraUtils)
    singleOf(::MediaUtils)
    singleOf(::NetworkUtils)
    singleOf(::DisplayUtils)
    singleOf(::BatteryUtils)
    singleOf(::SensorUtils)
    singleOf(::SocUtils)
    singleOf(::StorageUtils)
    singleOf(::SystemUtils)
}