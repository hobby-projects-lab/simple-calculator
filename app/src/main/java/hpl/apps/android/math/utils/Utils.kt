package hpl.apps.android.math.utils

import android.util.Log
import androidx.compose.ui.graphics.vector.ImageVector
import hpl.apps.android.math.BuildConfig
import java.math.BigDecimal

interface MeasurementUnit {
    val id: Int
    val symbol: String
    val fromBase: (BigDecimal) -> BigDecimal
    val toBase: (BigDecimal) -> BigDecimal
}

data class Dimension (
    val id: Int,
    val icon: ImageVector,
    val units: Map<Int, MeasurementUnit>,
    val baseUnits: Pair<MeasurementUnit, MeasurementUnit>
)

data class CalculationData(
    val expression: String,
    val cursorPosition: Int,
    val preview: String,
    val degreeMode: Boolean
)

data class ConversionData(
    val dimension: Dimension,
    val expression: String,
    val cursorPosition: Int,
    val selectedUnit1: MeasurementUnit,
    val selectedUnit2: MeasurementUnit,
    val result: String
)

data class Settings(
    val cursorBlinking: Boolean,
    val decimalPlaces: Int,
    val maxHistorySize: Int,
    val errorsInHistory: Boolean
)


private const val TAG = "AppLog"
fun log(message: String?){
    if(BuildConfig.DEBUG){
        Log.d(TAG, message?: "Oops")
    }
}