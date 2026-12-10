package hpl.apps.android.math.data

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

    private const val ZERO_SUB = "0${Operator.SUB}"
    private const val PERCENT_TIMES = "${Operator.PERCENT}${Operator.MUL}"
    private const val TIMES_SQRT = "${Operator.MUL}${Operator.SQRT}"
    private const val ROOT_OF = "${Symbol.CLOSE_PARENTHESIS}${Operator.ROOT}"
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


        /*
        - Replacing '[' with '(' and '](' with ',' to change sciNotation like
        log[3](9) into log(3,9).
        - Adding 1 as right operand for percent operator
        if a right operand is not present in order to allow sciNotation like 1+3%(7-2)
        - Replacing the scientific notation symbol with its value
        - Adding () to constants identifiers because they are actually functions
        */

        val l1 = processedExpression.length-1

        var i = 0
        var c: Char
        processedExpression = buildString {
            while (i<processedExpression.length){
                c = processedExpression[i]
                when{
                    c == Symbol.OPEN_BRACKET -> {
                        append(Symbol.OPEN_PARENTHESIS)
                        i++
                    }
                    c == Symbol.CLOSE_BRACKET-> {
                        when{
                            (i<l1 && processedExpression[i+1] == Symbol.OPEN_PARENTHESIS)->{
                                append(Symbol.FUNC_ARGUMENT_SEPARATOR)
                                i += 2
                            }
                            (i<l1 && processedExpression[i+1] == Operator.SQRT)->{
                                append(ROOT_OF)
                                i += 2
                            }
                            else->{
                                append(Symbol.CLOSE_PARENTHESIS)
                                i++
                            }
                        }
                    }
                    c == Operator.SUB && (i == 0 || processedExpression[i-1] == Symbol.OPEN_PARENTHESIS || processedExpression[i-1] == Symbol.OPEN_BRACKET || processedExpression[i-1] == Symbol.FUNC_ARGUMENT_SEPARATOR) ->{
                        append(ZERO_SUB)
                        i++
                    }
                    c == Operator.PERCENT && i<l1 && processedExpression[i+1].isLetterOrDigit() -> {
                        append(PERCENT_TIMES)
                        i++
                    }
                    c == Operator.SQRT && i>0 && processedExpression[i-1].isLetterOrDigit() -> {
                        append(TIMES_SQRT)
                        i++
                    }
                    c.isLetter() &&(i == l1 || (!processedExpression[i+1].isLetter()&& processedExpression[i+1] != Symbol.OPEN_PARENTHESIS && processedExpression[i+1] != Symbol.OPEN_BRACKET)) ->{
                        append("${c}${Symbol.OPEN_PARENTHESIS}${Symbol.CLOSE_PARENTHESIS}")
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

    private fun processConverterExpression(expression: String): BigDecimal?{
        val result = try {
            expression.toBigDecimal()
        }catch (_: Exception){
            null
        }
        return result
    }


    suspend fun evaluate(expression: String, decimalPlaces: Int, degreeMode: Boolean): String?{
        val processedExpression = process(expression)
        val result = try{
            compute(decimalPlaces) {
                if(degreeMode) {
                    evaluator_degree_mode.eval(processedExpression)
                }else{
                    evaluator.eval(processedExpression)
                }
            }
        }catch (_: Exception){
            null
        }
        return result?.clean()
    }


    suspend fun convert(numberAsString: String, decimalPlaces: Int, from: MeasurementUnit, to: MeasurementUnit): String?{
        val number = processConverterExpression(numberAsString) ?: return null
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