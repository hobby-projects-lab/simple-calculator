package hpl.apps.android.math.ui

import android.content.Context
import android.widget.Toast
import hpl.apps.android.math.data.CalculatorException
import hpl.apps.android.math.data.Constant
import hpl.apps.android.math.data.ExpressionHandler
import hpl.apps.android.math.data.MathFunction
import hpl.apps.android.math.data.Operator
import hpl.apps.android.math.data.SciNotation
import hpl.apps.android.math.data.Symbol
import hpl.apps.android.math.data.UserPreferencesRepository
import hpl.apps.android.math.data.units.dimensions
import hpl.apps.android.math.utils.CalculationData
import hpl.apps.android.math.utils.ConversionData
import hpl.apps.android.math.utils.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object GetData {
    fun operators(): Operator {
        return Operator
    }

    fun functions(): MathFunction {
        return MathFunction
    }

    fun constants(): Constant {
        return Constant
    }

    fun sciNotation(): SciNotation = SciNotation

    fun symbols(): Symbol = Symbol

    fun expressionHandler(): ExpressionHandler = ExpressionHandler

    fun errorMessage(context: Context) {
        val message = context.getString(CalculatorException.id, CalculatorException.parameter)
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        CalculatorException.reset()
    }

    val dimensionUnisMap = dimensions

    fun <T>setPreference(
        value: T,
        scope: CoroutineScope,
        dispatcher: CoroutineDispatcher,
        setter: suspend (T)-> Unit
    ) {
        scope.launch {
            withContext(dispatcher){ setter(value) }
        }
    }

    private var cachedSettings: Settings? = null
    suspend fun getSettings(source: Flow<Settings>): Settings{
        return if(cachedSettings == null){
            val settings = source.first()
            cachedSettings = settings
            settings
        }else{
            cachedSettings!!
        }
    }
    fun setSettings(
        value: Settings,
        scope: CoroutineScope,
        dispatcher: CoroutineDispatcher,
        setter: suspend (Settings)-> Unit
    ){
        cachedSettings = value
        setPreference(
            value,
            scope,
            dispatcher
        ){
            setter(it)
        }
    }
    val emptySettings = Settings(
        cursorBlinking = true,
        decimalPlaces = 0,
        maxHistorySize = 0,
        errorsInHistory = false
    )

    val emptyCalculationData = CalculationData(
        expression = "",
        cursorPosition = 0,
        preview = "",
        false
    )

    val emptyConversionData = ConversionData(
        dimension = dimensionUnisMap.values.first(),
        expression = "",
        cursorPosition = 0,
        selectedUnit1 = dimensionUnisMap.values.first().baseUnits.first,
        selectedUnit2 = dimensionUnisMap.values.first().baseUnits.second,
        result = ""
    )

    const val MAX_DECIMAL_PLACES = UserPreferencesRepository.MAX_DECIMAL_PLACES
    const val MIN_DECIMAL_PLACES = UserPreferencesRepository.MIN_DECIMAL_PLACES
    const val MIN_MAX_HISTORY_SIZE = UserPreferencesRepository.MIN_MAX_HISTORY_SIZE
    const val MAX_MAX_HISTORY_SIZE = UserPreferencesRepository.MAX_MAX_HISTORY_SIZE
    const val INTERNAL_DECIMAL_SEPARATOR = Symbol.DECIMAL_POINT
    val decimalRegex = Regex("${Operator.SUB}?\\d*\\.?\\d+")

}