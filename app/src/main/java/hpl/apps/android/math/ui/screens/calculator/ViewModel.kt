package hpl.apps.android.math.ui.screens.calculator

import android.content.Context
import androidx.compose.runtime.mutableIntStateOf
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
import hpl.apps.android.math.utils.CalculationData
import hpl.apps.android.math.utils.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min

class CalculatorKeyPadSwitch{
    val num = 0
    val func = 1
    val funcInv = 2
    val other = 3
    val controller = mutableIntStateOf(num)
    fun switchNum(){ controller.intValue = num }
    fun switchFunc(){ controller.intValue = func }
    fun switchFuncInv(){ controller.intValue = funcInv }
    fun switchOther(){ controller.intValue = other }
}

data class CalculatorLocalizerData(
    val expressionChanged: Boolean,
    val previewChanged: Boolean
)

class CalculatorViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val defaultDispatcher: CoroutineDispatcher
): ViewModel(){
    val keyPadSwitch = CalculatorKeyPadSwitch()

    private val _settings = MutableStateFlow(GetData.emptySettings)
    val settings = _settings.asStateFlow()
    private fun setSettings(value: Settings){
        _settings.value = value
    }

    private val _localizerData = MutableStateFlow(CalculatorLocalizerData(expressionChanged = true, previewChanged = true))
    val localizerData = _localizerData.asStateFlow()

    private val _calculationData = MutableStateFlow(GetData.emptyCalculationData)
    private fun setCalculationData(
        save: Boolean,
        expression: String? = null,
        cursorPosition: Int? = null,
        preview: String? = null
    ){
        _localizerData.value = _localizerData.value.copy(
            expressionChanged = expression != null,
            previewChanged = preview != null
        )
        _calculationData.value = _calculationData.value.copy(
            expression = expression?: _calculationData.value.expression,
            cursorPosition = cursorPosition?: _calculationData.value.cursorPosition,
            preview = preview?: _calculationData.value.preview
        )
        if(save){
            GetData.setPreference(
                _calculationData.value,
                viewModelScope,
                defaultDispatcher
            ){
                userPreferencesRepository.saveCalculationData(
                    it.copy(
                        cursorPosition = it.expression.length,
                        preview = ""
                    )
                )
            }
        }
    }
    val calculationData = _calculationData.asStateFlow()

    private val _degreeMode = MutableStateFlow(false)
    fun setDegreeMode(value: Boolean) {
        _degreeMode.value = value
        GetData.setPreference(
            value,
            viewModelScope,
            defaultDispatcher
        ){
            userPreferencesRepository.saveDegreeMode(it)
        }
    }
    val degreeMode = _degreeMode.asStateFlow()

    private val _history = MutableStateFlow(listOf<String>())
    val history = _history.asStateFlow()
    private fun initializeHistory(value: List<String>){
        _history.value = value
    }
    private fun addItemToHistory(value: String, isError: Boolean){
        if(!isError||_settings.value.errorsInHistory){
            val newHistory = (listOf(value)+_history.value).subList(0, min(_settings.value.maxHistorySize, _history.value.size+1))
            _history.value = newHistory
            GetData.setPreference(
                newHistory,
                viewModelScope,
                defaultDispatcher
            ){
                userPreferencesRepository.saveHistory(it)
            }
        }
    }
    fun clearHistory(){
        val newHistory = listOf<String>()
        _history.value = newHistory
        GetData.setPreference(
            newHistory,
            viewModelScope,
            defaultDispatcher
        ){
            userPreferencesRepository.saveHistory(it)
        }
    }


    private val evaluate = GetData.expressionHandler()::evaluate
    private val errorMessage = GetData::errorMessage
    private val operators = GetData.operators()
    private val constants = GetData.constants()
    private val symbols = GetData.symbols()
    private val functions = GetData.functions()
    private val sciNotation = GetData.sciNotation()

    private val percent = (TextButtonClass.PERCENT.displayText?: TextButtonClass.PERCENT.text)[0]
    private val mul = (TextButtonClass.MUL.displayText?: TextButtonClass.MUL.text)[0]
    private val div = (TextButtonClass.DIV.displayText?: TextButtonClass.DIV.text)[0]
    private val sqrt = (TextButtonClass.SQRT.displayText?: TextButtonClass.SQRT.text)[0]
    private val pi = (TextButtonClass.PI.displayText?: TextButtonClass.PI.text)[0]

    private val mod0 = (TextButtonClass.MOD.displayText?: TextButtonClass.MOD.text)[0]
    private val mod1 = (TextButtonClass.MOD.displayText?: TextButtonClass.MOD.text)[1]
    private val mod2 = (TextButtonClass.MOD.displayText?: TextButtonClass.MOD.text)[2]

    private val logX0 = (TextButtonClass.LOG_X.displayText?: TextButtonClass.LOG_X.text)[0]
    private val logX1 = (TextButtonClass.LOG_X.displayText?: TextButtonClass.LOG_X.text)[1]
    private val logX2 = (TextButtonClass.LOG_X.displayText?: TextButtonClass.LOG_X.text)[2]
    private val logX3 = (TextButtonClass.LOG_X.displayText?: TextButtonClass.LOG_X.text)[3]
    private fun processExpression(expression: String): String{
        val l2 = expression.length-2
        val l3 = expression.length-3

        var i = 0
        var c: Char
        return buildString{
            while (i<expression.length){
                c = expression[i]
                when{
                    c == percent -> {
                        append(operators.PERCENT)
                        i++
                    }
                    c == mul -> {
                        append(operators.MUL)
                        i++
                    }
                    c == div -> {
                        append(operators.DIV)
                        i++
                    }
                    c == sqrt -> {
                        append(operators.SQRT)
                        i++
                    }
                    c == pi -> {
                        append(constants.PI)
                        i++
                    }
                    c == sciNotation.SCI_NOTATION ->{
                        append(sciNotation.SCI_NOTATION_VALUE)
                        i++
                    }
                    i<l2 &&
                            c == mod0 &&
                            expression[i+1] == mod1 &&
                            expression[i+2] == mod2 -> {
                        append(operators.MOD)
                        i += 3
                    }
                    i<l3 &&
                            c == logX0 &&
                            expression[i+1] == logX1 &&
                            expression[i+2] == logX2 &&
                            expression[i+3] == logX3 -> {
                        append(functions.LOG_X)
                        i += 3
                    }
                    else -> {
                        append(c)
                        i++
                    }
                }
            }
        }
    }
    private suspend fun evaluateProcessedExpression(processedExpression: String): String? = withContext(defaultDispatcher) {
            evaluate(
                processedExpression,
                _settings.value.decimalPlaces,
                _degreeMode.value
            )
        }
    private suspend fun evaluateExpression(expression: String): String?{
        return evaluateProcessedExpression(processExpression(expression))
    }

    private val nonValidExpressionEndings = setOf(
        operators.MOD,
        operators.DIV,
        operators.MUL,
        operators.SQRT,
        sciNotation.SCI_NOTATION,
        operators.ADD,
        operators.POW,
        operators.SUB,
        symbols.OPEN_PARENTHESIS,
        symbols.OPEN_BRACKET
    )
    private val nonValidExpressionBeginnings = setOf(
        operators.MOD,
        operators.DIV,
        operators.MUL,
        sciNotation.SCI_NOTATION,
        operators.POW,
        operators.FACT,
        operators.PERCENT,
        symbols.CLOSE_PARENTHESIS,
        symbols.CLOSE_BRACKET
    )
    private suspend fun previewResult(expression: String): String?{
        var unnecessary = expression.isEmpty() || expression.matches(GetData.decimalRegex)
        if(unnecessary) return null
        val processedExpression = processExpression(expression)
        unnecessary = processedExpression.first() in nonValidExpressionBeginnings || processedExpression.last() in nonValidExpressionEndings
        if(unnecessary) return null
        return evaluateProcessedExpression(processedExpression)
    }

    fun setExpression(context: Context, newExpression: String){
        startNewJob(
            context,
            true,
            GetData.emptyCalculationData.copy(
                expression = newExpression,
                cursorPosition = newExpression.length
            )
        ) {
            previewResult(newExpression)?: ""
        }
    }

    fun handleClick(button: MathButtonClass, context: Context){
        when(button){
            TextButtonClass.EQUAL ->{
                if(_calculationData.value.expression.isNotEmpty()){
                    val currentCalculationData = _calculationData.value
                    startNewJob(
                        context,
                        false,
                        GetData.emptyCalculationData
                    ){
                        val result = currentCalculationData.preview.ifEmpty {
                            evaluateExpression(currentCalculationData.expression)
                        }
                        val isError = result == null
                        if(isError) errorMessage(context)
                        addItemToHistory(currentCalculationData.expression, isError)
                        if(isError) currentCalculationData.expression else result
                    }
                }
            }
            VectorButtonClass.BACKSPACE ->{
                if(_calculationData.value.cursorPosition>0) {
                    val newExpression = _calculationData.value.expression.removeRange(
                        _calculationData.value.cursorPosition - 1..<_calculationData.value.cursorPosition
                    )
                    val newCursorPosition = _calculationData.value.cursorPosition-1
                    startNewJob(
                        context,
                        true,
                        _calculationData.value.copy(
                            expression = newExpression,
                            cursorPosition = newCursorPosition
                        )
                    ) {
                        previewResult(newExpression)?: ""
                    }
                }
            }
            TextButtonClass.CLEAR ->{
                setCalculationData(
                    true,
                    GetData.emptyCalculationData.expression,
                    GetData.emptyCalculationData.cursorPosition,
                    GetData.emptyCalculationData.preview
                )
                cancelJob()
            }
            TextButtonClass.CURSOR_FORWARD ->{
                setCalculationData(
                    false,
                    cursorPosition = maxOf(
                        0,
                        _calculationData.value.cursorPosition-1
                    )
                )
            }
            TextButtonClass.CURSOR_BACK ->{
                setCalculationData(
                    false,
                    cursorPosition = minOf(
                        _calculationData.value.expression.length,
                        _calculationData.value.cursorPosition+1
                    )
                )
            }
            TextButtonClass.QUICK_CURSOR_FORWARD ->{
                setCalculationData(
                    false,
                    cursorPosition = 0
                )
            }
            TextButtonClass.QUICK_CURSOR_BACK ->{
                setCalculationData(
                    false,
                    cursorPosition = _calculationData.value.expression.length
                )
            }
            TextButtonClass.DEG ->{
                setDegreeMode(!_degreeMode.value)
                if(_calculationData.value.expression.isNotEmpty()) {
                    startNewJob(
                        context,
                        true,
                        _calculationData.value
                    ){
                        previewResult(_calculationData.value.expression)?: ""
                    }
                }
            }
            TextButtonClass.RAD ->{
                setDegreeMode(!_degreeMode.value)
                if(_calculationData.value.expression.isNotEmpty()) {
                    startNewJob(
                        context,
                        true,
                        _calculationData.value
                    ){
                        previewResult(_calculationData.value.expression)?: ""
                    }
                }
            }
            else -> {
                if(button is TextButtonClass){
                    val prefix = _calculationData.value.expression.substring(0, _calculationData.value.cursorPosition)
                    val extraString = if(button == TextButtonClass.DECIMAL_POINT && (prefix.isEmpty()||!prefix.last().isDigit())) {
                        (TextButtonClass.ZERO.displayText?:TextButtonClass.ZERO.text)+(button.displayText?:button.text)
                    }else{
                        button.displayText?:button.text
                    }
                    val newExpression = prefix+
                            extraString+
                            _calculationData.value.expression.substring(_calculationData.value.cursorPosition)
                    val newCursorPosition = _calculationData.value.cursorPosition+extraString.length
                    startNewJob(
                        context,
                        true,
                        _calculationData.value.copy(
                            expression = newExpression,
                            cursorPosition = newCursorPosition
                        )
                    ){
                        previewResult(newExpression)?: ""
                    }
                }
            }
        }
    }

    fun reset(context: Context){
        if(initRan){
            viewModelScope.launch {
                setSettings(GetData.getSettings(userPreferencesRepository.settings))
                if(_calculationData.value.expression.isNotEmpty()){
                    startNewJob(
                        context,
                        true,
                        _calculationData.value
                    ) {
                        previewResult(_calculationData.value.expression)?: ""
                    }
                }
            }
        }
    }

    private var job: Job
    private fun cancelJob(){ job.cancel() }
    private fun startNewJob(context: Context, isPreview: Boolean,loadingState: CalculationData, callBack: suspend ()-> String){
        setCalculationData(
            false,
            loadingState.expression,
            loadingState.cursorPosition,
            getString(context, R.string.computing)
        )
        cancelJob()
        job = viewModelScope.launch{
            val jobResult = callBack()
            if(isPreview){
                setCalculationData(
                    true,
                    _calculationData.value.expression,
                    _calculationData.value.cursorPosition,
                    jobResult
                )
            }else{
                setCalculationData(
                    true,
                    jobResult,
                    jobResult.length,
                    ""
                )
            }
        }
    }

    private var initRan = false
    init {
        job = viewModelScope.launch {
            val data = userPreferencesRepository.calculationData.first()
            setCalculationData(false, data.expression, data.cursorPosition, data.preview)
            setDegreeMode(userPreferencesRepository.degreeMode.first())
            initializeHistory(userPreferencesRepository.history.first())
            setSettings(GetData.getSettings(userPreferencesRepository.settings))
            if(_calculationData.value.expression.isNotEmpty()){
                val preview = previewResult(_calculationData.value.expression)?: ""
                setCalculationData(
                    true,
                    preview = preview
                )
            }
            initRan = true
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as CalculatorApplication)
                CalculatorViewModel(application.userPreferencesRepository, Dispatchers.Default)
            }
        }
    }
}