package hpl.apps.android.math.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hpl.apps.android.math.CalculatorApplication
import hpl.apps.android.math.data.UserPreferencesRepository
import hpl.apps.android.math.ui.GetData
import hpl.apps.android.math.utils.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val defaultDispatcher: CoroutineDispatcher
): ViewModel(){
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _settings = MutableStateFlow(GetData.emptySettings)
    private fun setSettings(value: Settings){
        _settings.value = value
        GetData.setSettings(
            value,
            viewModelScope,
            defaultDispatcher
        ){
            userPreferencesRepository.saveSettings(it)
        }
    }
    val settings = _settings.asStateFlow()

    fun setCursorBlinking(value: Boolean) = setSettings(_settings.value.copy(cursorBlinking = value))
    fun setDecimalPlaces(value: Int) = setSettings(_settings.value.copy(decimalPlaces = value))
    fun setHistorySize(value: Int) = setSettings(_settings.value.copy(maxHistorySize = value))
    fun setErrorsInHistory(value: Boolean) = setSettings(_settings.value.copy(errorsInHistory = value))

    init {
        _loading.value = true
        viewModelScope.launch {
            _settings.value = GetData.getSettings(userPreferencesRepository.settings)
            _loading.value = false
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as CalculatorApplication)
                SettingsViewModel(application.userPreferencesRepository, Dispatchers.Default)
            }
        }
    }
}