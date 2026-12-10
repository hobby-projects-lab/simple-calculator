package hpl.apps.android.math.ui.screens.calculator

import hpl.apps.android.math.ui.screens.Localizer
import java.util.Locale

class CalculatorLocalizer(locale: Locale): Localizer(locale){
    private var localizedExpression = ""
    private var localizedPreview = ""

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
    fun getLocalizedPreview(nonLocalizedPreview: String, previewChanged: Boolean): String{
        return if(previewChanged){
            localizedPreview = localizeExpression(nonLocalizedPreview)
            localizedPreview
        }else{
            localizedPreview.ifEmpty {
                localizedPreview = localizeExpression(nonLocalizedPreview)
                localizedPreview
            }
        }
    }
}