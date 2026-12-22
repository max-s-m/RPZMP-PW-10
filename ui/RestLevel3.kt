package com.example.pw10.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw10.viewmodel.RestApiViewModel

@Composable
fun RestLevel3(vm: RestApiViewModel = viewModel()) {
    val summary by vm.summary.collectAsState()
    val feeders by vm.feeders.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val notice by vm.cacheNotice.collectAsState()
    val error by vm.errorMessage.collectAsState()
    val filter by vm.filter.collectAsState()
    val desc by vm.sortByPowerDesc.collectAsState()

    val forecastPeak = vm.calculateForecastPeakMw(feeders)

    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Просунутий REST API: Retry + Кеш", style = MaterialTheme.typography.titleLarge)
            Text(notice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { vm.loadAllWithRetry(simulateTransientFailures = 1) },
                    modifier = Modifier.weight(1f)
                ) { Text("Запит (1 збій + retry)") }
                OutlinedButton(
                    onClick = { vm.loadAllWithRetry(alwaysFail = true) },
                    modifier = Modifier.weight(1f)
                ) { Text("Офлайн-кеш") }
            }

            if (isLoading) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)

            summary?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${it.stationName} (${it.transformer.model})")
                        Text("Прогноз пікового навантаження (+15%): ${String.format("%.2f", forecastPeak)} МВт")
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = filter, onValueChange = { vm.setFilter(it) }, label = { Text("Пошук фідера") }, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { vm.toggleSort() }) { Text(if (desc) "↓ МВт" else "↑ МВт") }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(feeders, key = { it.id }) { feeder ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(feeder.name, style = MaterialTheme.typography.titleSmall)
                                Text("Напруга: ${feeder.voltageKv} кВ • Стан: ${feeder.status}")
                            }
                            Text("${feeder.powerMw} МВт", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}