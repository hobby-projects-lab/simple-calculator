package hpl.apps.android.math.ui.screens.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalCursorBlinkEnabled
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat.getString
import hpl.apps.android.math.R
import hpl.apps.android.math.ui.theme.CalculatorTypography
import kotlinx.coroutines.awaitCancellation


const val DISABLED_ALPHA = 0.5f

fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("text copied to clipboard", text)
    clipboard.setPrimaryClip(clip)

    Toast.makeText(context, getString(context, R.string.copied), Toast.LENGTH_SHORT).show()
}

@Composable
fun InputField(
    state: TextFieldState,
    cursorBlinking: Boolean?,
    onValueChange: (String, Int) -> Unit,
    modifier: Modifier = Modifier
){
    if(cursorBlinking == null) return
    CompositionLocalProvider(LocalCursorBlinkEnabled provides cursorBlinking) {
        InterceptPlatformTextInput(
            interceptor = {_, _ ->
                awaitCancellation()
            }
        ) {
            val focusRequester = remember { FocusRequester() }
            BasicTextField(
                state = state,
                inputTransformation = InputTransformation {
                    if(this.length == state.text.length) onValueChange(this.toString(), this.selection.start)
                    revertAllChanges()
                },
                textStyle = CalculatorTypography.input.copy(color = MaterialTheme.colorScheme.onSurface),
                lineLimits = TextFieldLineLimits.SingleLine,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
                modifier = modifier.focusRequester(focusRequester)
            )
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
        }
    }
}

@Composable
fun SettingsInputField(
    value: String,
    onValueChange: (String)-> Unit,
    cursorBlinking: Boolean?,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
){
    if(cursorBlinking == null) return
    CompositionLocalProvider(LocalCursorBlinkEnabled provides cursorBlinking) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = modifier
        )
    }
}

@Composable
fun GenericDialog(
    @StringRes id: Int,
    onDismissRequest: ()-> Unit,
    content: @Composable ()-> Unit,
    footer: @Composable (()-> Unit)-> Unit
){
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .clip(MaterialTheme.shapes.medium)
                .background(color = MaterialTheme.colorScheme.background)
                .padding(
                    horizontal = dimensionResource(R.dimen.generic_dialog_horiz_padding),
                    vertical = dimensionResource(R.dimen.generic_dialog_vert_padding),
                )
        ) {
            Text(
                text = stringResource(id),
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.generic_dialog_vert_padding))
            )
            HorizontalDivider()
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(vertical = dimensionResource(R.dimen.generic_dialog_vert_padding))
            ){
                content()
            }
            HorizontalDivider()
            Spacer(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.generic_dialog_vert_padding)))
            footer(onDismissRequest)
            Spacer(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.generic_dialog_vert_padding)))
        }
    }
}


@Composable
fun IconItem(
    icon: ImageVector,
    onClick: ()-> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    description: String? = null,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer
){
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .wrapContentSize()
            .padding(dimensionResource(R.dimen.box_item_padding))
    ){
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .size(dimensionResource(R.dimen.box_item_size))
                .clip(MaterialTheme.shapes.medium)
                .background(color = backgroundColor)
                .clickable{
                    onClick()
                }
                .padding(dimensionResource(R.dimen.box_item_padding))
        ) {
            Icon(
                icon,
                description,
                tint = color
            )
            if(label != null){
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.box_item_vert_spacing)))
                Text(
                    text = label,
                    style = textStyle,
                    textAlign = TextAlign.Center,
                    color = color
                )
            }
        }
    }
}

@Composable
fun FlexGrid(
    modifier: Modifier = Modifier,
    content: @Composable ()-> Unit
){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        FlowRow(modifier = Modifier.verticalScroll(rememberScrollState())){
            content()
        }
    }
}