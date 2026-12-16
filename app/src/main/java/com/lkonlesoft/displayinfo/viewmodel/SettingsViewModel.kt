package com.lkonlesoft.displayinfo.viewmodel

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lkonlesoft.displayinfo.helper.SettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsManager: SettingsManager) : ViewModel() {

    private val _typographyType = MutableStateFlow(0)
    val typographyType = _typographyType.asStateFlow()

    private val _currentView = MutableStateFlow(0)
    val currentView = _currentView.asStateFlow()

    private val _appColor = MutableStateFlow(0)
    val appColor = _appColor.asStateFlow()

    private val _useDynamicColors = MutableStateFlow(true)
    val useDynamicColors = _useDynamicColors.asStateFlow()

    private val _showTabName = MutableStateFlow(true)
    val showTabName = _showTabName.asStateFlow()

    private val _longPressCopy = MutableStateFlow(true)
    val longPressCopy = _longPressCopy.asStateFlow()

    private val _showNotice = MutableStateFlow(true)
    val showNotice = _showNotice.asStateFlow()

    private val _copyTitle = MutableStateFlow(true)
    val copyTitle = _copyTitle.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _typographyType.emit(settingsManager.getSettingsInt("typographyType"))
            _currentView.emit(settingsManager.getSettingsInt("currentView"))
            _useDynamicColors.emit(settingsManager.getSettingLogic("useDynamicColors"))
            _showTabName.emit(settingsManager.getSettingLogic("showTabName"))
            val appColor = settingsManager.getSettingsInt("appColor")
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && appColor == 0){
                _appColor.emit(2)
            }
            else {
                _appColor.emit(appColor)
            }
            _longPressCopy.emit(settingsManager.getSettingLogic("longPressCopy"))
            _copyTitle.emit(settingsManager.getSettingLogic("copyTitle"))
            _showNotice.emit(settingsManager.getSettingLogic("showNotice"))
        }
    }

    fun setCurrentView(currentView: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsManager.saveSettingsInt("currentView", currentView)
            _currentView.value = currentView
        }
    }

    fun setTypographyType(typographyType: Int) {
        viewModelScope.launch (Dispatchers.IO) {
            settingsManager.saveSettingsInt("typographyType", typographyType)
            _typographyType.value = typographyType
        }
    }

    fun setCopyTitle(copyTitle: Boolean) {
        viewModelScope.launch (Dispatchers.IO) {
            settingsManager.saveSettingLogic("copyTitle", copyTitle)
            _copyTitle.value = copyTitle
        }
    }

    fun setAppColor(color: Int) {
        viewModelScope.launch (Dispatchers.IO) {
            settingsManager.saveSettingsInt("appColor", color)
            _appColor.value = color
        }
    }

    fun setUseDynamicColors(useDynamicColors: Boolean) {
        viewModelScope.launch (Dispatchers.IO) {
            settingsManager.saveSettingLogic("useDynamicColors", useDynamicColors)
            _useDynamicColors.value = useDynamicColors
        }
    }

    fun setShowTabName(showTabName: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsManager.saveSettingLogic("showTabName", showTabName)
            _showTabName.value = showTabName
        }
    }

    fun setLongPressCopy(longPressCopy: Boolean) {
        viewModelScope.launch (Dispatchers.IO) {
            settingsManager.saveSettingLogic("longPressCopy", longPressCopy)
            _longPressCopy.value = longPressCopy
        }
    }

    fun setShowNotice(showNotice: Boolean) {
        viewModelScope.launch (Dispatchers.IO) {
            settingsManager.saveSettingLogic("showNotice", showNotice)
            _showNotice.value = showNotice
        }
    }
}
