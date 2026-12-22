package com.example.pw10.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw10.viewmodel.RestApiViewModel

@Composable
fun RestLevel1(vm: RestApiViewModel = viewModel()) {
    val summary by vm.summary.collectAsState()
    val error by vm.errorMessage.collectAsState()
    var failNetwork by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Базовий Retrofit: 1 endpoint", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = failNetwork, onCheckedChange = { failNetwork = it })
            Text("Симулювати помилку мережі")
        }
        Button(onClick = { vm.loadSummaryOnly(failNetwork) }, modifier = Modifier.fillMaxWidth()) {
            Text("Отримати JSON підстанції")
        }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
        summary?.let {
            Text("Об'єкт: ${it.stationName}")
            Text("Трансформатор: ${it.transformer.model}")
            Text("Навантаження: ${it.totalLoadMw} МВт")
        }
    }
}