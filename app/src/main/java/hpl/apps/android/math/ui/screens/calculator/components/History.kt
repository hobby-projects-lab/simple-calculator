package hpl.apps.android.math.ui.screens.calculator.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import hpl.apps.android.math.R
import hpl.apps.android.math.ui.screens.calculator.CalculatorLocalizer
import hpl.apps.android.math.ui.screens.calculator.CalculatorViewModel
import hpl.apps.android.math.ui.theme.CalculatorTypography
import kotlin.math.min

@Composable
fun CalculatorHistory(
    viewModel: CalculatorViewModel,
    localizer: CalculatorLocalizer,
    close: ()-> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val lazyListState = rememberLazyListState()

    val history by viewModel.history.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val maxHistorySize = settings.maxHistorySize


    if(history.isEmpty()){
        Text(text = stringResource(R.string.history_is_empty))
    }else{
        LazyColumn(
            modifier = modifier,
            state = lazyListState,
            horizontalAlignment = Alignment.End
        ) {
            items(
                min(history.size, maxHistorySize),
                key = { it }
            ) {
                Text(
                    text = localizer.localizeExpression(history[it]),
                    style = CalculatorTypography.history,
                    maxLines = 1,
                    overflow = TextOverflow.StartEllipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.setExpression(context, history[it])
                            close()
                        }
                        .padding(vertical = dimensionResource(R.dimen.calculator_history_item_vert_padding), horizontal = dimensionResource(R.dimen.calculator_history_item_horiz_padding))
                )
            }
        }
    }
}