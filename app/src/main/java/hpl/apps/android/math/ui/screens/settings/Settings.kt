package hpl.apps.android.math.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalCursorBlinkEnabled
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import hpl.apps.android.math.R
import hpl.apps.android.math.ui.screens.utils.DISABLED_ALPHA


@Composable
private fun getValueOrLoading(value: String, loading: Boolean): String = if(loading) stringResource(R.string.loading) else value
@Composable
private fun getBooleanValue(boolean: Boolean) = if(boolean) stringResource(R.string.yes) else stringResource(R.string.no)

@Composable
private fun SettingsLabel(@StringRes id: Int){
    Text(
        text = stringResource(id),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.settings_screen_padding))
    )
    Spacer(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.settings_screen_padding)))
    HorizontalDivider(color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun SettingsItem(
    @StringRes id: Int,
    value: String,
    selectSetting: (Int)-> Unit,
    modifier: Modifier = Modifier,
    @StringRes descriptionId: Int? = null
){
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable{ selectSetting(id) }
                .padding(dimensionResource(R.dimen.settings_item_padding))
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if(descriptionId != null){
                    Spacer(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.settings_item_padding)))
                    Text(
                        text = stringResource(descriptionId),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(DISABLED_ALPHA)
                    )
                }
            }
            Spacer(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.settings_item_padding)))
            OutlinedButton(
                onClick = { selectSetting(id) },
                border = BorderStroke(dimensionResource(R.dimen.settings_item_value_border_width), MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = value,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        HorizontalDivider()
    }
}

@Composable
fun Settings(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
){
    val settings by viewModel.settings.collectAsState()
    val loading by viewModel.loading.collectAsState()

    val scrollState = rememberScrollState()

    var selected: Int? by rememberSaveable { mutableStateOf(null) }
    val selectSetting = {id: Int -> selected = id}
    val unselectSetting = { selected = null }

    CompositionLocalProvider(LocalCursorBlinkEnabled provides settings.cursorBlinking) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .padding(
                        vertical = dimensionResource(R.dimen.heading_vert_padding),
                        horizontal = dimensionResource(R.dimen.heading_horiz_padding)
                    )
            )
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                SettingsLabel(R.string.appearance)
                SettingsItem(
                    id = R.string.enable_cursor_blinking,
                    value = getValueOrLoading(getBooleanValue(settings.cursorBlinking), loading),
                    selectSetting = { selectSetting(it) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.settings_screen_section_divider_padding)))
                SettingsLabel(R.string.calculation)
                SettingsItem(
                    id = R.string.decimal_places,
                    value = getValueOrLoading(settings.decimalPlaces.toString(), loading),
                    selectSetting = { selectSetting(it) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.settings_screen_section_divider_padding)))
                SettingsLabel(R.string.history)
                SettingsItem(
                    id = R.string.history_size,
                    descriptionId = R.string.history_size_description,
                    value = getValueOrLoading(settings.maxHistorySize.toString(), loading),
                    selectSetting = { selectSetting(it) },
                    modifier = Modifier.fillMaxWidth()
                )
                SettingsItem(
                    id = R.string.save_errors_in_history,
                    value = getValueOrLoading(getBooleanValue(settings.errorsInHistory), loading),
                    selectSetting = { selectSetting(it) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        when (selected) {
            R.string.enable_cursor_blinking -> {
                viewModel.setCursorBlinking(!settings.cursorBlinking)
                unselectSetting()
            }

            R.string.decimal_places -> DecimalPlacesDialog(
                onDismiss = { unselectSetting() },
                setValue = { viewModel.setDecimalPlaces(it) }
            )

            R.string.history_size -> HistorySizeDialog(
                onDismiss = { unselectSetting() },
                setValue = { viewModel.setHistorySize(it) }
            )

            R.string.save_errors_in_history -> {
                viewModel.setErrorsInHistory(!settings.errorsInHistory)
                unselectSetting()
            }
        }
    }
}