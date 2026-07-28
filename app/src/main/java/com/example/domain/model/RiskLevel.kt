package com.example.domain.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class RiskLevel(val level: Int, val defaultThreshold: Double, val defaultMessage: String, val color: Color) {
    NORMAL(0, 0.0, "일반적인 온열질환 예방수칙 준수", Color(0xFF4CAF50)),
    CAUTION(1, 31.0, "충분한 수분 섭취 및 주기적인 휴식 실시", Color(0xFFFFEB3B)),
    WARNING(2, 33.0, "매 2시간 이내 20분 이상 휴식 필요", Color(0xFFFF9800)),
    DANGEROUS(3, 35.0, "무더위시간대 14시부터 17시까지 옥외작업 중지", Color(0xFFE91E63)),
    VERY_DANGEROUS(4, 38.0, "옥외작업 즉시 중지", Color(0xFFF44336));

    companion object {
        fun fromApparentTemperature(temp: Double, thresholds: Map<RiskLevel, Double>? = null): RiskLevel {
            val tVeryDangerous = thresholds?.get(VERY_DANGEROUS) ?: VERY_DANGEROUS.defaultThreshold
            val tDangerous = thresholds?.get(DANGEROUS) ?: DANGEROUS.defaultThreshold
            val tWarning = thresholds?.get(WARNING) ?: WARNING.defaultThreshold
            val tCaution = thresholds?.get(CAUTION) ?: CAUTION.defaultThreshold

            return when {
                temp >= tVeryDangerous -> VERY_DANGEROUS
                temp >= tDangerous -> DANGEROUS
                temp >= tWarning -> WARNING
                temp >= tCaution -> CAUTION
                else -> NORMAL
            }
        }
    }
}
