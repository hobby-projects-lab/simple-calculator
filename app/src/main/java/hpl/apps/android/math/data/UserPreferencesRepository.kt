package hpl.apps.android.math.data

import androidx.compose.ui.util.fastJoinToString
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import hpl.apps.android.math.data.units.dimensions
import hpl.apps.android.math.utils.CalculationData
import hpl.apps.android.math.utils.ConversionData
import hpl.apps.android.math.utils.Settings
import hpl.apps.android.math.utils.log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode


class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private const val DELIMITER = '\n'

        private const val DEFAULT_DECIMAL_PLACES = 20
        const val MAX_DECIMAL_PLACES = 100
        const val MIN_DECIMAL_PLACES = 0

        private const val DEFAULT_MAX_HISTORY_SIZE = 100
        const val MIN_MAX_HISTORY_SIZE = 1
        const val MAX_MAX_HISTORY_SIZE = 1_000

        private const val DEFAULT_ERRORS_IN_HISTORY = false

        private val SETTINGS = stringPreferencesKey("settings")
        private const val DEFAULT_SETTINGS = "true$DELIMITER$DEFAULT_DECIMAL_PLACES$DELIMITER$DEFAULT_MAX_HISTORY_SIZE$DELIMITER$DEFAULT_ERRORS_IN_HISTORY"

        private val CALCULATION_DATA = stringPreferencesKey("calculation data")
        private const val DEFAULT_CALCULATION_DATA = "${DELIMITER}0$DELIMITER${DELIMITER}false"

        private val CONVERSION_DATA = stringPreferencesKey("conversion data")
        private val defaultDimension = dimensions.values.first()
        private val DEFAULT_CONVERSION_DATA = "${defaultDimension.id}$DELIMITER${DELIMITER}0$DELIMITER${defaultDimension.baseUnits.first.id}$DELIMITER${defaultDimension.baseUnits.second.id}$DELIMITER"

        private val HISTORY = stringPreferencesKey("history")
        private const val DEFAULT_HISTORY = ""

        private const val MAX_POWER_OF_TEN = 100
        private val MAX_FACTORIAL_INPUT: BigDecimal = BigDecimal.valueOf(69L, 0)
        private val UPPER_BOUND = BigDecimal.valueOf(1L, -MAX_POWER_OF_TEN)
        private val LOWER_BOUND = BigDecimal.valueOf(-1L, -MAX_POWER_OF_TEN)

        private const val STEP = 100
        private var MAX_INTERNAL_PRECISION = MAX_POWER_OF_TEN+MAX_DECIMAL_PLACES+10*STEP
        fun getInternalPrecision(decimalPlaces: Int): Int = MAX_POWER_OF_TEN+decimalPlaces+STEP
        fun increaseInternalPrecision(currentInternalPrecision: Int): Int{
            val x = currentInternalPrecision+STEP
            return if(x < MAX_INTERNAL_PRECISION) x else MAX_INTERNAL_PRECISION
        }
        fun isMaxInternalPrecision(internalPrecision: Int): Boolean = internalPrecision>=MAX_INTERNAL_PRECISION

        private val smallRange = BigDecimal.valueOf(-1L, 10)..BigDecimal.valueOf(1L, 10)
        private val tinyRange = BigDecimal.valueOf(-1L, MAX_POWER_OF_TEN)..BigDecimal.valueOf(1L, MAX_POWER_OF_TEN)
        private val NEG_TEN_POW_TEN = BigDecimal.valueOf(-1L, -10)
        private val TEN_POW_TEN = BigDecimal.valueOf(1L, -10)
        fun isInRange(value: BigDecimal): Boolean = value > LOWER_BOUND && value < UPPER_BOUND
        fun isInSmallRange(value: BigDecimal): Boolean = value in smallRange
        fun isInTinyRange(value: BigDecimal): Boolean = value in tinyRange
        fun isInLargeRange(value: BigDecimal): Boolean = value <= NEG_TEN_POW_TEN || value >= TEN_POW_TEN
        fun isFactorialInputTooLarge(value: BigDecimal): Boolean = value > MAX_FACTORIAL_INPUT

        val roundingMode = RoundingMode.HALF_UP
    }

    private fun <K, T>getPreference(key: Preferences.Key<K>, defaultValue: K, converter: (K)->T): Flow<T> =
        dataStore.data
        .catch {
            if (it is IOException) {
                log(it.message)
                emit(emptyPreferences())
            } else {
                throw it
            }
        }
        .map { preferences ->
            converter(preferences[key] ?: defaultValue)
        }
    private suspend fun <T, K>savePreference(key: Preferences.Key<K>, value: T, converter: (T)-> K) =
        dataStore.edit { preferences ->
        preferences[key] = converter(value)
    }

    val settings = getPreference(SETTINGS, DEFAULT_SETTINGS){
        val data = it.split(DELIMITER)
        Settings(
            data[0].toBoolean(),
            data[1].toInt(),
            data[2].toInt(),
            data[3].toBoolean(),
        )
    }
    suspend fun saveSettings(value: Settings) = savePreference(SETTINGS, value){
        "${it.cursorBlinking}$DELIMITER${it.decimalPlaces}$DELIMITER${it.maxHistorySize}$DELIMITER${it.errorsInHistory}"
    }

    val history = getPreference(HISTORY, DEFAULT_HISTORY){
        if(it.isEmpty()) listOf() else it.split(DELIMITER, limit = MAX_MAX_HISTORY_SIZE)
    }
    suspend fun saveHistory(value: List<String>) = savePreference(HISTORY, value){
        it.fastJoinToString("$DELIMITER", limit = MAX_MAX_HISTORY_SIZE, truncated = "")
    }

    val calculationData = getPreference(CALCULATION_DATA, DEFAULT_CALCULATION_DATA){
        val data = it.split(DELIMITER)
        CalculationData(
            data[0],
            data[1].toInt(),
            data[2],
            data[3].toBoolean()
        )
    }
    suspend fun saveCalculationData(value: CalculationData) = savePreference(CALCULATION_DATA, value){
        "${value.expression}$DELIMITER${value.cursorPosition}$DELIMITER${value.preview}$DELIMITER${value.degreeMode}"
    }

    val conversionData = getPreference(CONVERSION_DATA, DEFAULT_CONVERSION_DATA){
        val data = it.split(DELIMITER)
        val dimension = dimensions[data[0].toInt()]?: defaultDimension
        ConversionData(
            dimension,
            data[1],
            data[2].toInt(),
            dimension.units[data[3].toInt()]?: dimension.baseUnits.first,
            dimension.units[data[4].toInt()]?: dimension.baseUnits.second,
            data[5]
        )
    }
    suspend fun saveConversionData(value: ConversionData) = savePreference(CONVERSION_DATA, value){
        "${value.dimension.id}$DELIMITER${value.expression}$DELIMITER${value.cursorPosition}$DELIMITER${value.selectedUnit1.id}$DELIMITER${value.selectedUnit2.id}$DELIMITER${value.result}"
    }
}
