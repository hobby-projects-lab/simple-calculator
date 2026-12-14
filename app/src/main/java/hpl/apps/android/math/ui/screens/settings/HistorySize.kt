package hpl.apps.android.math.ui.screens.settings

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import hpl.apps.android.math.R
import hpl.apps.android.math.ui.GetData
import hpl.apps.android.math.ui.screens.utils.GenericDialog
import hpl.apps.android.math.ui.screens.utils.SettingsInputField

@Composable
fun HistorySizeDialog(
    onDismiss: ()-> Unit,
    setValue: (Int)-> Unit,
    cursorBlinking: Boolean?
){
    val context = LocalContext.current

    var input by rememberSaveable { mutableStateOf("") }

    val onDone = {
        val x = input.toIntOrNull()
        if (x == null){
            historySizeConstraintsMessage(context)
        }else{
            setValue(x)
            onDismiss()
        }
    }

    GenericDialog(
        id = R.string.history_size,
        onDismissRequest = { onDismiss() },
        content = {
            SettingsInputField(
                value = input,
                onValueChange = {
                    if(it.isEmpty()){
                        input  = it
                    }else{
                        val x = it.toIntOrNull()
                        if (x == null || x < GetData.MIN_MAX_HISTORY_SIZE || x > GetData.MAX_MAX_HISTORY_SIZE){
                            historySizeConstraintsMessage(context)
                        }else{
                            input = it
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    showKeyboardOnFocus = true,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onDone() }
                ),
                cursorBlinking = cursorBlinking,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ){
        Button(onClick = { onDone() }) { Text(text = stringResource(R.string.save)) }
    }
}

private fun historySizeConstraintsMessage(context: Context){
    Toast.makeText(
        context,
        context.getString(
            R.string.history_size_constraints,
            GetData.MIN_MAX_HISTORY_SIZE,
            GetData.MAX_MAX_HISTORY_SIZE
        ),
        Toast.LENGTH_LONG
    ).show()
}