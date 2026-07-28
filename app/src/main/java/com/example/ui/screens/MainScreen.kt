package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.domain.model.RiskLevel
import com.example.ui.components.MapViewComponent
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val locations by viewModel.locations.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()

    LaunchedEffect(locations) {
        if (selectedLocation == null && locations.isNotEmpty()) {
            viewModel.selectLocation(locations.first())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(SurfaceWhite)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "현장 체감온도 지도",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                
                val sdf = SimpleDateFormat("yyyy.MM.dd (E) HH:mm", Locale.KOREA)
                val currentDate = sdf.format(Date())
                Text(
                    text = currentDate.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { navController.navigate("history") },
                    modifier = Modifier
                        .size(44.dp)
                        .background(BackgroundGray, CircleShape)
                ) {
                    Icon(Icons.Default.List, contentDescription = "이력", tint = TextPrimary)
                }
                IconButton(
                    onClick = { navController.navigate("settings") },
                    modifier = Modifier
                        .size(44.dp)
                        .background(BackgroundGray, CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "설정", tint = TextPrimary)
                }
            }
        }

        // Location Selector Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryContainer)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Dropdown would go here, clicking on name could open it
                Text(
                    text = selectedLocation?.name ?: "위치 선택",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PrimaryBlueDark
                )
            }
            if (selectedLocation?.isDefault == true) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "기본",
                        modifier = Modifier
                            .background(PrimaryBlue, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        color = SurfaceWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Map Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            MapViewComponent(
                modifier = Modifier.fillMaxSize(),
                locations = locations,
                selectedLocation = selectedLocation,
                onLocationSelected = { viewModel.selectLocation(it) },
                onMapLongClick = { /* show add location dialog */ }
            )
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val dotRadius = 1.dp.toPx()
                        val spacing = 20.dp.toPx()
                        val dotColor = Color(0xFF1C1B1F).copy(alpha = 0.1f)
                        var x = 0f
                        while (x < size.width) {
                            var y = 0f
                            while (y < size.height) {
                                drawCircle(color = dotColor, radius = dotRadius, center = androidx.compose.ui.geometry.Offset(x, y))
                                y += spacing
                            }
                            x += spacing
                        }
                    }
            )
            
            // Location Add Button
            Button(
                onClick = { navController.navigate("add_location") },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "추가")
                Spacer(modifier = Modifier.width(8.dp))
                Text("위치 추가", fontWeight = FontWeight.Bold)
            }
        }

        // Footer / Data Grid
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 30.dp, shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = SurfaceWhite
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                val apparentTemp = weatherData?.apparentTemperature ?: 0.0
                val risk = RiskLevel.fromApparentTemperature(apparentTemp)
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "CURRENT HEAT INDEX",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = (-0.5).sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format("%.1f", apparentTemp),
                                fontSize = 72.sp,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary,
                                letterSpacing = (-2).sp,
                                modifier = Modifier.alignByBaseline()
                            )
                            Text(
                                text = "°C",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                modifier = Modifier.alignByBaseline()
                            )
                        }
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        Column(
                            modifier = Modifier
                                .background(risk.color, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("위험단계", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                            Text(risk.name, fontSize = 20.sp, fontWeight = FontWeight.Black, color = SurfaceWhite)
                        }
                        val updateTime = weatherData?.fetchedAt ?: System.currentTimeMillis()
                        val updateSdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                        Text(
                            text = "UPDATE: ${updateSdf.format(Date(updateTime))}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                
                if (risk != RiskLevel.NORMAL) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .background(Color(0xFFFEF2F2), RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFFEE2E2), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(
                                text = risk.defaultMessage.split("\n")[0],
                                color = risk.color,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            if (risk.defaultMessage.contains("\n")) {
                                Text(
                                    text = risk.defaultMessage.substringAfter("\n"),
                                    color = Color(0xFFB91C1C),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
                
                // Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(modifier = Modifier.weight(1f), label = "기온", value = "${weatherData?.temperature ?: "-"}°")
                    StatCard(modifier = Modifier.weight(1f), label = "습도", value = "${weatherData?.relativeHumidity ?: "-"}%")
                    StatCard(modifier = Modifier.weight(1f), label = "풍속", value = "${weatherData?.windSpeed ?: "-"}m/s")
                    StatCard(modifier = Modifier.weight(1f), label = "강수", value = "${weatherData?.precipitation ?: "-"}mm", valueColor = PrimaryBlue)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { selectedLocation?.let { navController.navigate("hourly/${it.id}") } },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BackgroundGray, contentColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("시간대별 예보", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.fetchWeather() },
                        modifier = Modifier.weight(1.5f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("지금 새로고침", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, label: String, value: String, valueColor: Color = TextPrimary) {
    Column(
        modifier = modifier
            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = valueColor
        )
    }
}
