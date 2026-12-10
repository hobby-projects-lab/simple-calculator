package hpl.apps.android.math.ui.components.button

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.ui.graphics.vector.ImageVector
import hpl.apps.android.math.R
import hpl.apps.android.math.ui.GetData


private val functions = GetData.functions()
private  val constants = GetData.constants()
private val operators = GetData.operators()
private val symbols = GetData.symbols()
private val sciNotation = GetData.sciNotation()
private const val INTERNAL_DECIMAL_SEPARATOR = "${GetData.INTERNAL_DECIMAL_SEPARATOR}"

interface MathButtonClass

enum class VectorButtonClass(
    val icon: ImageVector,
    @StringRes val descriptionId: Int?
): MathButtonClass{
    BACKSPACE(icon = Icons.AutoMirrored.Filled.Backspace, R.string.backspace)
}

enum class TextButtonClass(
    val text: String = "",
    val buttonText: String? = null,
    val displayText: String? = null
): MathButtonClass{
    ZERO("0"),
    ONE("1"),
    TWO("2"),
    THREE("3"),
    FOUR("4"),
    FIVE("5"),
    SIX("6"),
    SEVEN("7"),
    EIGHT("8"),
    NINE("9"),
    DECIMAL_POINT(INTERNAL_DECIMAL_SEPARATOR),
    SIGN(buttonText = "+/-", displayText = "-"),
    SWITCH_TO_FUNC("f(x)"),
    SWITCH_TO_FUNC_INV("f⁻¹(x)"),
    SWITCH_TO_OTHER_MATH("!π√"),
    SWITCH_TO_NUM("123"),
    RAD("rad"),
    DEG("deg"),
    CURSOR_BACK(">"),
    QUICK_CURSOR_BACK(">>"),
    CURSOR_FORWARD("<"),
    QUICK_CURSOR_FORWARD("<<"),
    OPEN_PARENTHESIS("${symbols.OPEN_PARENTHESIS}"),
    CLOSE_PARENTHESIS("${symbols.CLOSE_PARENTHESIS}"),
    SQRT("√"),
    POW(buttonText = "xʸ", displayText = "${operators.POW}"),
    FACT("${operators.FACT}"),
    MOD("mod"),
    PI("π"),
    E(constants.E),
    CLEAR("C"),
    DIV("${operators.DIV}"),
    MUL("×"),
    SUB("${operators.SUB}"),
    ADD("${operators.ADD}"),
    PERCENT("%"),
    EQUAL("="),
    INV(buttonText = "1${operators.DIV}x", displayText = "1${operators.DIV}${symbols.OPEN_PARENTHESIS}"),
    ABS(buttonText = "|x|", displayText = "${functions.ABS}${symbols.OPEN_PARENTHESIS}"),
    COS(buttonText = functions.COS, displayText = "${functions.COS}${symbols.OPEN_PARENTHESIS}"),
    SIN(buttonText = functions.SIN, displayText = "${functions.SIN}${symbols.OPEN_PARENTHESIS}"),
    TAN(buttonText = functions.TAN, displayText = "${functions.TAN}${symbols.OPEN_PARENTHESIS}"),
    LN(buttonText = functions.LN, displayText = "${functions.LN}${symbols.OPEN_PARENTHESIS}"),
    LOG(buttonText = functions.LOG, displayText = "${functions.LOG}${symbols.OPEN_PARENTHESIS}"),
    LOG2(buttonText = "${functions.LOG}₂", displayText = "${functions.LOG}${symbols.OPEN_BRACKET}2${symbols.CLOSE_BRACKET}${symbols.OPEN_PARENTHESIS}"),
    LOG_X(buttonText = "${functions.LOG}ₓ", displayText = "${functions.LOG}${symbols.OPEN_BRACKET}${symbols.CLOSE_BRACKET}${symbols.OPEN_PARENTHESIS}"),
    COSH(buttonText = functions.COSH, displayText = "${functions.COSH}${symbols.OPEN_PARENTHESIS}"),
    SINH(buttonText = functions.SINH, displayText = "${functions.SINH}${symbols.OPEN_PARENTHESIS}"),
    TANH(buttonText = functions.TANH, displayText = "${functions.TANH}${symbols.OPEN_PARENTHESIS}"),
    ARCCOS(buttonText = functions.ARCCOS, displayText = "${functions.ARCCOS}${symbols.OPEN_PARENTHESIS}"),
    ARCSIN(buttonText = functions.ARCSIN, displayText = "${functions.ARCSIN}${symbols.OPEN_PARENTHESIS}"),
    ARCTAN(buttonText = functions.ARCTAN, displayText = "${functions.ARCTAN}${symbols.OPEN_PARENTHESIS}"),
    EXP(buttonText = "${constants.E}ˣ", displayText = "${constants.E}${operators.POW}${symbols.OPEN_PARENTHESIS}"),
    POW10(buttonText = "10ˣ", displayText = "10${operators.POW}${symbols.OPEN_PARENTHESIS}"),
    POW2(buttonText = "2ˣ", displayText = "2${operators.POW}${symbols.OPEN_PARENTHESIS}"),
    SCI_NOTATION(text = "${sciNotation.SCI_NOTATION}"),
    ARCCOSH(buttonText = functions.ARCCOSH, displayText = "${functions.ARCCOSH}${symbols.OPEN_PARENTHESIS}"),
    ARCSINH(buttonText = functions.ARCSINH, displayText = "${functions.ARCSINH}${symbols.OPEN_PARENTHESIS}"),
    ARCTANH(buttonText = functions.ARCTANH, displayText = "${functions.ARCTANH}${symbols.OPEN_PARENTHESIS}"),
    ROOT_3(buttonText = "³√", displayText = "${symbols.OPEN_BRACKET}3${symbols.CLOSE_BRACKET}√"),
    ROOT(buttonText = "ˣ√", displayText = "${symbols.OPEN_BRACKET}${symbols.CLOSE_BRACKET}√"),
    SQUARE(buttonText = "x²", displayText = "${operators.POW}2")
}