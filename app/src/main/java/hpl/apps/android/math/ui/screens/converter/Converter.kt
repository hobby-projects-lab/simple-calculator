package hpl.apps.android.math.ui.screens.converter

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.ConfigurationCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import hpl.apps.android.math.ui.components.button.MathButtonClass
import hpl.apps.android.math.ui.screens.converter.components.ConverterDisplay
import hpl.apps.android.math.ui.screens.converter.components.ConverterKeyPad
import hpl.apps.android.math.ui.screens.converter.components.DimensionGrid
import hpl.apps.android.math.utils.MeasurementUnit
import java.util.Locale


private enum class ConverterDestinations(val screenName: String){
    GRID("grid"),
    MAIN("main")
}

@Composable
fun Converter(
    modifier: Modifier = Modifier,
    viewModel: ConverterViewModel = viewModel(factory = ConverterViewModel.Factory),
    navController: NavHostController = rememberNavController()
){
    val context = LocalContext.current
    NavHost(
        navController = navController,
        startDestination = ConverterDestinations.GRID.screenName,
        modifier = modifier
    ) {
        composable(route = ConverterDestinations.GRID.screenName) {
            DimensionGrid(
                dimensions = viewModel.dimensions.values,
                setDestination = {
                    viewModel.reset(it, context)
                    navController.navigate(ConverterDestinations.MAIN.screenName)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(route = ConverterDestinations.MAIN.screenName) {
            ConverterScreen(
                viewModel,
                clickHandler = {
                    viewModel.handleClick(
                        it,
                        viewModel.conversionData.value.selectedUnit1,
                        viewModel.conversionData.value.selectedUnit2,
                        context
                    )
                },
                setUnit1 = { viewModel.setUnit(it, false, context) },
                setUnit2 = { viewModel.setUnit(it, true, context) },
                swap = { viewModel.handleSwap(context) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}


@Composable
private fun ConverterScreen(
    viewModel: ConverterViewModel,
    clickHandler: (MathButtonClass) -> Unit,
    setUnit1: (MeasurementUnit) -> Unit,
    setUnit2: (MeasurementUnit) -> Unit,
    swap: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            val localConfiguration = LocalConfiguration.current
            val orientation = remember(localConfiguration){ localConfiguration.orientation }
            val localizer = remember(localConfiguration) {
                ConverterLocalizer(
                    ConfigurationCompat.getLocales(localConfiguration).get(0) ?: Locale.getDefault()
                )
            }

            if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    ConverterKeyPad(
                        clickHandler = clickHandler,
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                    )
                    ConverterDisplay(
                        viewModel = viewModel,
                        localizer = localizer,
                        setUnit1 = setUnit1,
                        setUnit2 = setUnit2,
                        swap = swap,
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                    )
                }
            }else{
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    ConverterDisplay(
                        viewModel = viewModel,
                        localizer = localizer,
                        setUnit1 = setUnit1,
                        setUnit2 = setUnit2,
                        swap = swap,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    ConverterKeyPad(
                        clickHandler = clickHandler,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }
}