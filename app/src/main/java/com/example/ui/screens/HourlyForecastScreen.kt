package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

@Composable
fun HourlyForecastScreen(navController: NavController, locationId: Long) {
    Text("시간대별 예보 화면: $locationId")
}
