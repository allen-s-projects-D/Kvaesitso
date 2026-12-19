package io.github.allen_s_projects_d.milauncher.ui.settings.unitconverter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import io.github.allen_s_projects_d.milauncher.ui.R
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.Preference
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceCategory
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceScreen
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.SwitchPreference
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalBackStack
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.CurrencySettingsRoute
import kotlinx.serialization.Serializable

@Serializable
data object UnitConverterSettingsRoute: NavKey

@Composable
fun UnitConverterSettingsScreen() {
    val viewModel: UnitConverterSettingsScreenVM = viewModel()
    val backStack = LocalBackStack.current

    PreferenceScreen(
        title = stringResource(R.string.preference_search_unitconverter),
        helpUrl = "https://kvaesitso.mm20.de/docs/user-guide/search/unit-converter"
    ) {
        item {
            PreferenceCategory {
                val unitConverter by viewModel.unitConverter.collectAsState()
                SwitchPreference(
                    title = stringResource(R.string.preference_search_unitconverter),
                    summary = stringResource(R.string.preference_search_unitconverter_summary),
                    value = unitConverter == true,
                    onValueChanged = {
                        viewModel.setUnitConverter(it)
                    }
                )
                val currencyConverter by viewModel.currencyConverter.collectAsState()
                SwitchPreference(
                    title = stringResource(R.string.preference_search_currencyconverter),
                    summary = stringResource(R.string.preference_search_currencyconverter_summary),
                    enabled = unitConverter != false,
                    value = currencyConverter == true,
                    onValueChanged = {
                        viewModel.setCurrencyConverter(it)
                    }
                )
            }
        }
        item {
            PreferenceCategory {
                Preference(
                    title = stringResource(R.string.preference_search_supportedunits),
                    icon = R.drawable.help_24px,
                    onClick = {
                        backStack.add(UnitConverterHelpSettingsRoute)
                    }
                )
                Preference(
                    title = stringResource(R.string.preference_currency_settings),
                    icon = R.drawable.open_in_new_24px,
                    onClick = {
                        backStack.add(CurrencySettingsRoute)
                    }
                )
            }
        }

    }
}
