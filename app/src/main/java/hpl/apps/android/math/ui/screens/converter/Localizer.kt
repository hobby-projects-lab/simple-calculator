package hpl.apps.android.math.ui.screens.converter

import hpl.apps.android.math.ui.screens.Localizer
import java.util.Locale

class ConverterLocalizer(locale: Locale): Localizer(locale){
    private var localizedExpression = ""
    private var localizedResult = ""

    fun getLocalizedExpression(nonLocalizedExpression: String, expressionChanged: Boolean): String{
        return if(expressionChanged){
            localizedExpression = localizeExpression(nonLocalizedExpression)
            localizedExpression
        }else{
            localizedExpression.ifEmpty {
                localizedExpression = localizeExpression(nonLocalizedExpression)
                localizedExpression
            }
        }
    }
    fun getLocalizedResult(nonLocalizedResult: String, resultChanged: Boolean): String{
        return if(resultChanged){
            localizedResult = localizeExpression(nonLocalizedResult)
            localizedResult
        }else{
            localizedResult.ifEmpty {
                localizedResult = localizeExpression(nonLocalizedResult)
                localizedResult
            }
        }
    }
}