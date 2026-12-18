package com.t4.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.t4.app.data.Api
import com.t4.app.data.Car
import com.t4.app.ui.components.LoadState
import com.t4.app.ui.components.ScreenScaffold
import java.text.NumberFormat
import java.util.Locale

/** `LazyColumn` only composes visible rows, matching the FlashList demo in the Expo app. */
@Composable
fun CarsScreen(api: Api, onBack: () -> Unit) {
    var state by remember { mutableStateOf<LoadState<List<Car>>>(LoadState.Loading) }
    var refreshing by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadKey) {
        state = LoadState.run { api.cars() }
        refreshing = false
    }

    ScreenScaffold("Cars", onBack) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            when (val s = state) {
                LoadState.Loading -> CircularProgressIndicator()
                is LoadState.Failed -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text("Couldn’t load cars", style = MaterialTheme.typography.titleMedium)
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { state = LoadState.Loading; reloadKey++ }) { Text("Try Again") }
                }
                is LoadState.Loaded -> if (s.value.isEmpty()) {
                    Text("No cars found.")
                } else {
                    PullToRefreshBox(
                        isRefreshing = refreshing,
                        onRefresh = { refreshing = true; reloadKey++ },
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(s.value, key = Car::id) { car ->
                                CarRow(car)
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

private val currency = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
private val number = NumberFormat.getIntegerInstance()

@Composable
private fun CarRow(car: Car) {
    ListItem(
        supportingContent = {
            Text("${car.year} · ${car.color} · ${number.format(car.mileage)} mi · ${car.fuelType} · ${car.transmission}")
        },
        trailingContent = { Text(currency.format(car.price), fontWeight = FontWeight.SemiBold) },
    ) {
        Text("${car.make} ${car.model}", fontWeight = FontWeight.SemiBold)
    }
}
