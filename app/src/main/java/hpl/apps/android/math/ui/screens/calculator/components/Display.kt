package hpl.apps.android.math.ui.screens.calculator.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.ContextCompat.getString
import hpl.apps.android.math.R
import hpl.apps.android.math.ui.components.button.OptionButton
import hpl.apps.android.math.ui.components.button.TextButtonClass
import hpl.apps.android.math.ui.screens.calculator.CalculatorLocalizer
import hpl.apps.android.math.ui.screens.calculator.CalculatorViewModel
import hpl.apps.android.math.ui.screens.utils.DISABLED_ALPHA
import hpl.apps.android.math.ui.screens.utils.GenericDialog
import hpl.apps.android.math.ui.screens.utils.InputFieldWrapper
import hpl.apps.android.math.ui.screens.utils.copyToClipboard
import hpl.apps.android.math.ui.theme.CalculatorShapes
import hpl.apps.android.math.ui.theme.CalculatorTypography

@Composable
fun CalculatorDisplay(
    viewModel: CalculatorViewModel,
    localizer: CalculatorLocalizer,
    modifier: Modifier = Modifier
){
    val localContext = LocalContext.current

    val state by viewModel.calculationData.collectAsState()
    val localizerData by viewModel.localizerData.collectAsState()
    val settings by viewModel.settings.collectAsState()

    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.calculator_display_field_padding))
    ){
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            val degreeMode by viewModel.degreeMode.collectAsState()
            var displayHistory by rememberSaveable{ mutableStateOf(false) }
            val closeHistory = { displayHistory = false }

            Icon(
                Icons.Filled.History,
                contentDescription = stringResource(R.string.history),
                modifier = Modifier
                    .size(dimensionResource(R.dimen.history_icon_size))
                    .clip(CalculatorShapes.round)
                    .background(color = MaterialTheme.colorScheme.background)
                    .clickable { displayHistory = true }
                    .padding(dimensionResource(R.dimen.history_icon_padding))
            )
            OptionButton(
                button = if (degreeMode) TextButtonClass.DEG else TextButtonClass.RAD,
                onClick = { viewModel.handleClick(it, localContext) },
                textStyle = MaterialTheme.typography.labelMedium
            )
            if(displayHistory){
                GenericDialog(
                    id = R.string.history,
                    onDismissRequest = closeHistory,
                    content = {
                        CalculatorHistory(
                            viewModel = viewModel,
                            localizer = localizer,
                            close = closeHistory
                        )
                    },
                    footer = {onDismiss->
                        Row(
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = dimensionResource(R.dimen.generic_dialog_vert_padding))
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.clearHistory()
                                    Toast.makeText(localContext, getString(localContext, R.string.history_cleared), Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }
                            ) {
                                Text(text = stringResource(R.string.clear))
                            }
                            Button(onClick = onDismiss) { Text(text = stringResource(R.string.close)) }
                        }
                    }
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.calculator_input_field_vert_padding))
        ) {
            val expression = localizer.getLocalizedExpression(state.expression, localizerData.expressionChanged)
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = stringResource(R.string.copy_text),
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable{
                        copyToClipboard(localContext, expression)
                    }
                    .padding(dimensionResource(R.dimen.icon_padding))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.calculator_input_field_horiz_padding)))
            InputFieldWrapper(settings.cursorBlinking) {focusRequester, textFieldState ->
                LaunchedEffect(state.cursorPosition, state.expression) {
                    textFieldState.edit{
                        replace(0, length, expression)
                        selection = TextRange(
                            localizer.findCursorPositionInLocalizedExpression(
                                expression,
                                state.expression.length,
                                state.cursorPosition
                            )
                        )
                    }
                }
                BasicTextField(
                    state = textFieldState,
                    textStyle = CalculatorTypography.input.copy(color = MaterialTheme.colorScheme.onSurface),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        val preview = localizer.getLocalizedPreview(state.preview, localizerData.previewChanged)
        Text(
            text = preview,
            style = CalculatorTypography.inputSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(DISABLED_ALPHA),
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}