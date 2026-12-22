package com.example.pw10

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.pw10.ui.LevelSelector
import com.example.pw10.ui.RestLevel1
import com.example.pw10.ui.RestLevel2
import com.example.pw10.ui.RestLevel3

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var selectedLevel by remember { mutableStateOf(ComplexityLevel.BASIC) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column {
                        LevelSelector(selected = selectedLevel, onSelect = { selectedLevel = it })
                        when (selectedLevel) {
                            ComplexityLevel.BASIC -> RestLevel1()
                            ComplexityLevel.MEDIUM -> RestLevel2()
                            ComplexityLevel.ADVANCED -> RestLevel3()
                        }
                    }
                }
            }
        }
    }
}