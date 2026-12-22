package com.example.pw10.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw10.viewmodel.RestApiViewModel

@Composable
fun RestLevel2(vm: RestApiViewModel = viewModel()) {
    val summary by vm.summary.collectAsState()
    val feeders by vm.feeders.collectAsState()
    val filter by vm.filter.collectAsState()
    val desc by vm.sortByPowerDesc.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Середній Retrofit: кілька endpoints", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { vm.loadAllWithRetry() }, modifier = Modifier.fillMaxWidth()) {
            Text("Завантажити зведення та фідери")
        }
        summary?.let {
            Text("${it.stationName} • Темп. масла: ${it.transformer.oilTempC}°C")
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = filter, onValueChange = { vm.setFilter(it) }, label = { Text("Фільтр") }, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { vm.toggleSort() }) { Text(if (desc) "↓ МВт" else "↑ МВт") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(feeders, key = { it.id }) { f ->
                Text("${f.name}: ${f.powerMw} МВт (${f.voltageKv} кВ) [${f.status}]")
            }
        }
    }
}