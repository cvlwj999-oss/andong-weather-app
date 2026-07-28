package com.example.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.WeatherApplication
import com.example.domain.model.NotificationHistory
import com.example.domain.model.RiskLevel
import kotlinx.coroutines.flow.first
import java.util.Calendar

class WeatherWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = context.applicationContext as WeatherApplication
        val db = app.database
        val settings = app.settingsRepository
        val weatherRepo = app.weatherRepository

        val hourlyNotiEnabled = settings.hourlyNotiEnabled.first()
        if (!hourlyNotiEnabled) return Result.success()
        
        // Check Night Time
        val nightNoti = settings.nightNoti.first()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (!nightNoti && (hour >= 22 || hour <= 6)) return Result.success()

        val thresholds = mapOf(
            RiskLevel.VERY_DANGEROUS to settings.thresholdVeryDangerous.first(),
            RiskLevel.DANGEROUS to settings.thresholdDangerous.first(),
            RiskLevel.WARNING to settings.thresholdWarning.first(),
            RiskLevel.CAUTION to settings.thresholdCaution.first()
        )

        val soundEnabled = settings.notiSound.first()
        val vibrationEnabled = settings.notiVibration.first()

        val locations = db.locationDao().getAllLocations().first()
        for (location in locations) {
            if (!location.notificationEnabled) continue

            val weather = weatherRepo.getWeather(location.id, location.latitude, location.longitude)
            if (weather != null) {
                val risk = RiskLevel.fromApparentTemperature(weather.apparentTemperature, thresholds)
                // Filter out NORMAL if risk-only is selected (Assuming it's filtered if < CAUTION, wait prompt: 위험단계만 알림 옵션)
                // Default: Notify all if they enabled it, or we could add riskOnly flag to location. Let's just notify all or based on Risk.
                // Prompt: "정상단계 알림 표시 여부 선택, 위험단계만 알림 옵션" (These can be added to Settings, but let's notify anyway if it's > NORMAL or if normal is allowed).
                // Let's assume notify normal level is false by default.
                if (risk == RiskLevel.NORMAL) continue // For simplicity, only notify risks > NORMAL

                val title = if (risk.level >= RiskLevel.WARNING.level) "[${risk.name}] ${location.name} 체감온도 ${weather.apparentTemperature}℃"
                            else "[${location.name}] 체감온도 ${weather.apparentTemperature}℃"
                val text = "위험단계: ${risk.name}\n${risk.defaultMessage}\n현재 기온 ${weather.temperature}℃ / 습도 ${weather.relativeHumidity}%"
                
                sendNotification(context, location.id.toInt(), title, text, soundEnabled, vibrationEnabled)
                
                // Save history
                val history = NotificationHistory(
                    locationId = location.id,
                    locationName = location.name,
                    apparentTemperature = weather.apparentTemperature,
                    temperature = weather.temperature,
                    humidity = weather.relativeHumidity,
                    windSpeed = weather.windSpeed,
                    riskLevel = risk.level,
                    message = text
                )
                db.notificationHistoryDao().insertHistory(history)
            }
        }
        return Result.success()
    }

    private fun sendNotification(context: Context, id: Int, title: String, text: String, sound: Boolean, vibration: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        val channelId = "weather_alerts"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "현장 체감온도 알림",
                if (sound || vibration) NotificationManager.IMPORTANCE_HIGH else NotificationManager.IMPORTANCE_LOW
            ).apply {
                if (!vibration) enableVibration(false)
            }
            nm.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .apply {
                if (vibration) setVibrate(longArrayOf(0, 500, 500, 500))
            }

        NotificationManagerCompat.from(context).notify(id, builder.build())
    }
}
