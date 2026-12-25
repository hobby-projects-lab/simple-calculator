package hpl.apps.android.math.data

import com.notkamui.keval.kevalBigDecimalOrNull
import hpl.apps.android.math.utils.MeasurementUnit
import kotlinx.coroutines.currentCoroutineContext
import java.math.BigDecimal
import java.math.MathContext

object ExpressionHandler {
    private const val ALLOWED_TRAILING_OPERATORS = "${Operator.ADD}"+
            "${Operator.SUB}"+
            "${Operator.MUL}"+
            "${Operator.DIV}"+
            "${Operator.POW}"

    private const val PERCENT_TIMES = "${Operator.PERCENT}${Operator.SUPER_MUL}"
    private const val TIMES_SQRT = "${Operator.SUPER_MUL}${Operator.SQRT}"
    private const val ROOT_OF = "${Symbol.CLOSE_PARENTHESIS}${Operator.ROOT}"

    private fun isLeftOperand(c: Char): Boolean{
        return c.isLetterOrDigit() || c == Symbol.CLOSE_PARENTHESIS || c == Symbol.CLOSE_BRACKET
    }
    private fun isRightOperand(c: Char): Boolean{
        return c.isLetterOrDigit() || c == Symbol.OPEN_PARENTHESIS || c == Symbol.OPEN_BRACKET
    }

    private fun process(expression: String): String{
        var processedExpression = expression

        while(processedExpression.isNotEmpty() && ALLOWED_TRAILING_OPERATORS.contains(processedExpression.last())){
            processedExpression = processedExpression.dropLast(1)
        }

        val parenthesesBalance = processedExpression.count{it == Symbol.OPEN_PARENTHESIS} - processedExpression.count{it == Symbol.CLOSE_PARENTHESIS}
        if(parenthesesBalance > 0){
            processedExpression += "${Symbol.CLOSE_PARENTHESIS}".repeat(parenthesesBalance)
        }else if(parenthesesBalance < 0){
            processedExpression = "${"${Symbol.OPEN_PARENTHESIS}".repeat(-parenthesesBalance)}$processedExpression"
        }

        val l1 = processedExpression.length-1

        var i = 0
        var i1: Int
        var ip1: Int
        var c: Char
        processedExpression = buildString {
            while (i<processedExpression.length){
                c = processedExpression[i]
                i1 = i-1
                ip1 = i+1
                when {
                    c == Symbol.OPEN_BRACKET -> {
                        append(Symbol.OPEN_PARENTHESIS)
                        i++
                    }
                    c == Symbol.CLOSE_BRACKET -> {
                        when{
                            (i<l1 && processedExpression[ip1] == Symbol.OPEN_PARENTHESIS)->{
                                append(Symbol.FUNC_ARGUMENT_SEPARATOR)
                                i += 2
                            }

                            (i<l1 && processedExpression[ip1] == Operator.SQRT)->{
                                append(ROOT_OF)
                                i += 2
                            }

                            else->{
                                append(Symbol.CLOSE_PARENTHESIS)
                                i++
                            }
                        }
                    }
                    c == Operator.PERCENT && i<l1 && isRightOperand(processedExpression[ip1]) -> {
                        append(PERCENT_TIMES)
                        i++
                    }
                    c == Operator.SQRT && i>0 && isLeftOperand(processedExpression[i1]) -> {
                        append(TIMES_SQRT)
                        i++
                    }
                    c.isLetter() && (i == 0 || !processedExpression[i1].isLetter()) && (i == l1 || !processedExpression[ip1].isLetter()) -> {
                        append("$c${Symbol.OPEN_PARENTHESIS}${Symbol.CLOSE_PARENTHESIS}")
                        i++
                    }
                    else -> {
                        append(c)
                        i++
                    }
                }
            }
        }

        return processedExpression
    }


    suspend fun evaluate(expression: String, decimalPlaces: Int, degreeMode: Boolean): String?{
        val processedExpression = process(expression)
        val result = try{
            val keval = (if(degreeMode) evaluator_degree_mode else evaluator).compile(processedExpression)
            compute(decimalPlaces) { keval.eval() }
        }catch (_: Exception){ null }
        return result?.clean()
    }

    suspend fun convert(numberAsString: String, decimalPlaces: Int, from: MeasurementUnit, to: MeasurementUnit): String?{
        val number = numberAsString.kevalBigDecimalOrNull() ?: return null
        val result = try {
            compute(decimalPlaces) { to.fromBase(from.toBase(number)) }
        }catch (_: Exception){
            null
        }
        return result?.clean()
    }

}

private suspend fun compute(decimalPlaces: Int, func: ()-> BigDecimal): BigDecimal{
    KevalType.setCoroutineContext(currentCoroutineContext())

    var internalPrecision1 = UserPreferencesRepository.getInternalPrecision(decimalPlaces)
    var internalPrecision2: Int

    KevalType.setMathContext(MathContext(internalPrecision1, UserPreferencesRepository.roundingMode))

    var result1 = func().setScale(decimalPlaces, UserPreferencesRepository.roundingMode)
    var result2: BigDecimal
    while (KevalType.isCoroutineContextActive()){
        if(UserPreferencesRepository.isMaxInternalPrecision(internalPrecision1)) CalculatorException.limitReached()
        internalPrecision2 = UserPreferencesRepository.increaseInternalPrecision(internalPrecision1)
        KevalType.setMathContext(MathContext(internalPrecision2, UserPreferencesRepository.roundingMode))

        result2 = func().setScale(decimalPlaces, UserPreferencesRepository.roundingMode)
        if(result1 == result2) break
        result1 = result2
        internalPrecision1 = internalPrecision2
    }
    if(!UserPreferencesRepository.isInRange(result1)) CalculatorException.resultTooLarge()
    return result1
}


private fun BigDecimal.clean(): String {
    val x = this.stripTrailingZeros()
    return if(UserPreferencesRepository.isInSmallRange(x) || UserPreferencesRepository.isInLargeRange(x)) x.toString() else x.toPlainString()
}