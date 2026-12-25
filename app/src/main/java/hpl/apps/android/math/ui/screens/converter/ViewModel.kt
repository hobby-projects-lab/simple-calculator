package hpl.apps.android.math.ui.screens.converter

import android.content.Context
import androidx.core.content.ContextCompat.getString
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hpl.apps.android.math.CalculatorApplication
import hpl.apps.android.math.R
import hpl.apps.android.math.data.UserPreferencesRepository
import hpl.apps.android.math.ui.GetData
import hpl.apps.android.math.ui.components.button.MathButtonClass
import hpl.apps.android.math.ui.components.button.TextButtonClass
import hpl.apps.android.math.ui.components.button.VectorButtonClass
import hpl.apps.android.math.utils.ConversionData
import hpl.apps.android.math.utils.Dimension
import hpl.apps.android.math.utils.MeasurementUnit
import hpl.apps.android.math.utils.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


data class ConverterLocalizerData(
    val expressionChanged: Boolean,
    val resultChanged: Boolean
)
class ConverterViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val defaultDispatcher: CoroutineDispatcher
): ViewModel(){
    private val _settings = MutableStateFlow(GetData.emptySettings)
    val settings = _settings.asStateFlow()
    private fun setSettings(value: Settings) {
        _settings.value = value
    }

    val dimensions = GetData.dimensionUnisMap

    private val _localizerData = MutableStateFlow(ConverterLocalizerData(expressionChanged = true, resultChanged = true))
    val localizerData = _localizerData.asStateFlow()

    private val _conversionData = MutableStateFlow(GetData.emptyConversionData)
    val conversionData = _conversionData.asStateFlow()
    private fun setConversionData(
        save: Boolean,
        dimension: Dimension? = null,
        expression: String? = null,
        cursorPosition: Int? = null,
        selectedUnit1: MeasurementUnit? = null,
        selectedUnit2: MeasurementUnit? = null,
        result: String? = null
    ){
        _localizerData.value = _localizerData.value.copy(
            expressionChanged = expression != null,
            resultChanged = result != null
        )
        _conversionData.value = _conversionData.value.copy(
            dimension = dimension?: _conversionData.value.dimension,
            expression = expression?: _conversionData.value.expression,
            cursorPosition = cursorPosition?: _conversionData.value.cursorPosition,
            selectedUnit1 = selectedUnit1?: _conversionData.value.selectedUnit1,
            selectedUnit2 = selectedUnit2?: _conversionData.value.selectedUnit2,
            result = result?: _conversionData.value.result
        )
        if(save){
            GetData.setPreference(
                _conversionData.value,
                viewModelScope,
                defaultDispatcher
            ){
                userPreferencesRepository.saveConversionData(
                    it.copy(
                        cursorPosition = it.expression.length,
                        result = ""
                    )
                )
            }
        }
    }

    fun setUnit(unit: MeasurementUnit, second: Boolean, context: Context){
        val unit1 = if(second) _conversionData.value.selectedUnit1 else unit
        val unit2 = if(second) unit else _conversionData.value.selectedUnit2
        startNewJob(
            context,
            _conversionData.value.copy(
                selectedUnit1 = unit1,
                selectedUnit2 = unit2
            )
        ) {
            convert(
                _conversionData.value.expression,
                unit1,
                unit2,
                context
            )?: ""
        }
    }

    private fun getMinCursorPosition(): Int = if(_conversionData.value.expression.startsWith(TextButtonClass.SIGN.displayText?: TextButtonClass.SIGN.text)) 1 else 0
    fun setCursorPosition(value: Int){
        val minCursorPosition = getMinCursorPosition()
        if(value in minCursorPosition.._conversionData.value.expression.length){
            setConversionData(false, cursorPosition = value)
        }
    }

    private fun clearConversionData(){
        setConversionData(
            true,
            dimension = _conversionData.value.dimension,
            expression = GetData.emptyConversionData.expression,
            cursorPosition = GetData.emptyConversionData.cursorPosition,
            selectedUnit1 = _conversionData.value.selectedUnit1,
            selectedUnit2 = _conversionData.value.selectedUnit2,
            result = GetData.emptyConversionData.result
        )
    }

    fun reset(dimension: Dimension, context: Context){
        viewModelScope.launch {
            setSettings(GetData.getSettings(userPreferencesRepository.settings))
            when {
                dimension != _conversionData.value.dimension -> {
                    setConversionData(
                        true,
                        dimension,
                        GetData.emptyConversionData.expression,
                        GetData.emptyConversionData.cursorPosition,
                        dimension.baseUnits.first,
                        dimension.baseUnits.second,
                        GetData.emptyConversionData.result
                    )
                }
                else -> {
                    if(_conversionData.value.expression.isNotEmpty()){
                        startNewJob(
                            context,
                            _conversionData.value
                        ) {
                            convert(
                                _conversionData.value.expression,
                                _conversionData.value.selectedUnit1,
                                _conversionData.value.selectedUnit2,
                                context
                            ) ?: ""
                        }
                    }
                }
            }
        }
    }

    private val _convert = GetData.expressionHandler()::convert
    private suspend fun convert(
        numberAsString: String,
        from: MeasurementUnit,
        to: MeasurementUnit,
        context: Context
    ): String?{
        val result = withContext(defaultDispatcher) {
            if(numberAsString.isNotEmpty() && numberAsString.matches(GetData.decimalRegex)) {
                _convert(
                    numberAsString,
                    _settings.value.decimalPlaces,
                    from,
                    to
                )
            }else{ "" }
        }
        if(result == null) GetData.errorMessage(context)
        return result
    }

    fun handleSwap(context: Context){
        val selectedUnit1 = _conversionData.value.selectedUnit2
        val selectedUnit2 = _conversionData.value.selectedUnit1
        startNewJob(
            context,
            _conversionData.value.copy(
                selectedUnit1 = selectedUnit1,
                selectedUnit2 = selectedUnit2
            )
        ){
            convert(
                _conversionData.value.expression,
                selectedUnit1,
                selectedUnit2,
                context
            )?: ""
        }
    }

    fun handleClick(button: MathButtonClass, from: MeasurementUnit, to: MeasurementUnit, context: Context){
        when(button){
            VectorButtonClass.BACKSPACE ->{
                val minCursorPosition = getMinCursorPosition()
                if(_conversionData.value.cursorPosition>minCursorPosition) {
                    val newExpression = _conversionData.value.expression.removeRange(
                        _conversionData.value.cursorPosition - 1..<_conversionData.value.cursorPosition
                    )
                    val newCursorPosition = _conversionData.value.cursorPosition -1
                    startNewJob(
                        context,
                        _conversionData.value.copy(
                            expression = newExpression,
                            cursorPosition = newCursorPosition
                        )
                    ){
                        convert(newExpression, from, to, context)?: ""
                    }
                }
            }
            TextButtonClass.CLEAR ->{
                clearConversionData()
                cancelJob()
            }
            TextButtonClass.CURSOR_FORWARD ->{
                val minCursorPosition = if(_conversionData.value.expression.startsWith(TextButtonClass.SIGN.displayText?: TextButtonClass.SIGN.text)) 1 else 0
                setConversionData(
                    false,
                    cursorPosition = maxOf(
                        minCursorPosition,
                        _conversionData.value.cursorPosition-1
                    )
                )
            }
            TextButtonClass.CURSOR_BACK ->{
                setConversionData(
                    false,
                    cursorPosition = minOf(
                        _conversionData.value.expression.length,
                        _conversionData.value.cursorPosition+1
                    )
                )
            }
            TextButtonClass.QUICK_CURSOR_FORWARD ->{
                val minCursorPosition = if(_conversionData.value.expression.startsWith(TextButtonClass.SIGN.displayText?: TextButtonClass.SIGN.text)) 1 else 0
                setConversionData(
                    false,
                    cursorPosition = minCursorPosition
                )
            }
            TextButtonClass.QUICK_CURSOR_BACK ->{
                setConversionData(
                    false,
                    cursorPosition = _conversionData.value.expression.length
                )
            }

            TextButtonClass.SIGN ->{
                var newCursorPosition: Int
                val newExpression = if(_conversionData.value.expression.startsWith(TextButtonClass.SIGN.displayText?: TextButtonClass.SIGN.text)){
                    newCursorPosition = _conversionData.value.cursorPosition-1
                    _conversionData.value.expression.removeRange(0..<1)
                }else{
                    newCursorPosition = _conversionData.value.cursorPosition+1
                    (TextButtonClass.SIGN.displayText?: TextButtonClass.SIGN.text)+_conversionData.value.expression
                }
                startNewJob(
                    context,
                    _conversionData.value.copy(
                        expression = newExpression,
                        cursorPosition = newCursorPosition
                    )
                ){
                    convert(newExpression, from, to, context)?: ""
                }
            }
            else -> {
                if(button is TextButtonClass){
                    val prefix = _conversionData.value.expression.substring(0, _conversionData.value.cursorPosition)
                    val extraString = button.displayText?:button.text
                    val newExpression = prefix + extraString+
                            _conversionData.value.expression.substring(_conversionData.value.cursorPosition)
                    val newCursorPosition = _conversionData.value.cursorPosition+extraString.length
                    startNewJob(
                        context,
                        _conversionData.value.copy(
                            expression = newExpression,
                            cursorPosition = newCursorPosition
                        )
                    ){
                        convert(newExpression, from, to, context)?: ""
                    }
                }
            }
        }
    }


    private lateinit var job: Job
    private fun cancelJob(){ if(this@ConverterViewModel::job.isInitialized) job.cancel() }
    private fun startNewJob(context: Context, loadingState: ConversionData, callBack: suspend ()-> String){
        setConversionData(
            true,
            loadingState.dimension,
            loadingState.expression,
            loadingState.cursorPosition,
            loadingState.selectedUnit1,
            loadingState.selectedUnit2,
            getString(context, R.string.computing)
        )
        cancelJob()
        job = viewModelScope.launch{
            val jobResult = callBack()
            setConversionData(
                true,
                _conversionData.value.dimension,
                _conversionData.value.expression,
                _conversionData.value.cursorPosition,
                _conversionData.value.selectedUnit1,
                _conversionData.value.selectedUnit2,
                jobResult
            )
        }
    }

    var initialized = false
        private set
    init{
        viewModelScope.launch {
            val data = userPreferencesRepository.conversionData.first()
            setConversionData(
                false,
                data.dimension,
                data.expression,
                data.cursorPosition,
                data.selectedUnit1,
                data.selectedUnit2,
                data.result
            )
            setSettings(GetData.getSettings(userPreferencesRepository.settings))
            initialized = true
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as CalculatorApplication)
                ConverterViewModel(application.userPreferencesRepository, Dispatchers.Default)
            }
        }
    }
}