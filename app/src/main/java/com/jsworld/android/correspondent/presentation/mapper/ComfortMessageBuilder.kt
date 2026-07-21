package com.jsworld.android.correspondent.presentation.mapper

import com.jsworld.android.correspondent.domain.model.ComfortAssessment
import com.jsworld.android.correspondent.domain.model.ComfortFactor
import com.jsworld.android.correspondent.domain.model.ComfortFactorType
import com.jsworld.android.correspondent.domain.model.ComfortSeverity
import com.jsworld.android.correspondent.domain.model.ThermalLevel

// 체감 판정을 화면에 보여줄 한국어 문구로 변환한다.
object ComfortMessageBuilder {

    fun thermalHeadline(level: ThermalLevel): String = when (level) {
        ThermalLevel.VERY_HOT -> "오늘은 무더워요"
        ThermalLevel.HOT -> "더운 날씨예요"
        ThermalLevel.WARM -> "따뜻한 날씨예요"
        ThermalLevel.MILD -> "활동하기 쾌적해요"
        ThermalLevel.COOL -> "선선한 날씨예요"
        ThermalLevel.CHILLY -> "쌀쌀한 날씨예요"
        ThermalLevel.COLD -> "추운 날씨예요"
        ThermalLevel.VERY_COLD -> "강추위가 있어요"
    }

    fun notice(factor: ComfortFactor): String = when (factor.type) {
        ComfortFactorType.SNOW -> "눈 소식이 있어 미끄럼과 보온에 주의하세요"
        ComfortFactorType.RAIN -> "비 소식이 있어 우산을 챙기면 좋아요"
        ComfortFactorType.STRONG_WIND ->
            if (factor.severity == ComfortSeverity.STRONG) "바람이 강해 체감이 크게 낮아요"
            else "바람이 있어 체감이 조금 낮아요"
        ComfortFactorType.LARGE_DIURNAL ->
            "일교차가 ${factor.detail ?: 0}°로 커서 아침저녁이 쌀쌀해요"
        ComfortFactorType.HUMID_STICKY ->
            if (factor.severity == ComfortSeverity.STRONG) "습도가 높아 매우 후텁지근해요"
            else "습도가 높아 다소 후텁지근해요"
        ComfortFactorType.STRONG_SUN -> "햇볕이 강해 자외선에 주의하세요"
    }

    // 말풍선용 대화체
    private fun thermalTalk(level: ThermalLevel): String = when (level) {
        ThermalLevel.VERY_HOT -> "오늘은 푹푹 찌는 무더위예요"
        ThermalLevel.HOT -> "오늘은 꽤 더워요"
        ThermalLevel.WARM -> "오늘은 포근하고 따뜻해요"
        ThermalLevel.MILD -> "딱 활동하기 좋은 날이에요"
        ThermalLevel.COOL -> "공기가 선선해요"
        ThermalLevel.CHILLY -> "제법 쌀쌀해요"
        ThermalLevel.COLD -> "오늘은 춥게 느껴질 거예요"
        ThermalLevel.VERY_COLD -> "칼바람 부는 강추위예요"
    }

    private fun factorTalk(factor: ComfortFactor): String = when (factor.type) {
        ComfortFactorType.SNOW -> "눈이 올 수 있으니 미끄러지지 않게 조심하세요"
        ComfortFactorType.RAIN -> "비 소식이 있으니 우산 꼭 챙기세요"
        ComfortFactorType.STRONG_WIND ->
            if (factor.severity == ComfortSeverity.STRONG) "바람이 세게 불어서 체감은 더 낮을 거예요"
            else "바람이 조금 불어서 살짝 더 서늘하게 느껴질 수 있어요"
        ComfortFactorType.LARGE_DIURNAL ->
            "낮과 아침저녁 기온 차가 ${factor.detail ?: 0}도나 되니 겉옷 하나 챙기면 든든해요"
        ComfortFactorType.HUMID_STICKY ->
            if (factor.severity == ComfortSeverity.STRONG) "습도가 높아 끈적끈적하고 후텁지근할 거예요"
            else "습도가 좀 있어서 살짝 후텁지근해요"
        ComfortFactorType.STRONG_SUN -> "햇볕이 강하니 자외선도 신경 쓰세요"
    }

    private fun outfitTalk(factor: ComfortFactor): String = when (factor.type) {
        ComfortFactorType.SNOW -> "방수되는 신발 신고 따뜻하게 챙겨 입어요"
        ComfortFactorType.RAIN -> "젖어도 괜찮은 옷에 우산까지 준비하면 좋아요"
        ComfortFactorType.STRONG_WIND -> "바람막이 하나 걸치면 딱 좋겠어요"
        ComfortFactorType.LARGE_DIURNAL -> "벗고 입기 편한 겉옷을 추천할게요"
        ComfortFactorType.HUMID_STICKY -> "통풍 잘 되는 시원한 소재로 입어보세요"
        ComfortFactorType.STRONG_SUN -> "모자나 선글라스도 챙기면 좋아요"
    }

    private fun thermalOutfitTalk(level: ThermalLevel): String = when (level) {
        ThermalLevel.VERY_HOT -> "시원하고 가벼운 옷차림을 추천할게요"
        ThermalLevel.HOT -> "가볍게 입으면 딱 좋아요"
        ThermalLevel.WARM -> "얇은 겉옷 하나면 충분해요"
        ThermalLevel.MILD -> "가볍게 걸칠 옷 하나 있으면 좋아요"
        ThermalLevel.COOL -> "니트나 가디건이 잘 어울려요"
        ThermalLevel.CHILLY -> "겉옷 꼭 챙기세요"
        ThermalLevel.COLD -> "따뜻한 외투로 챙겨 입어요"
        ThermalLevel.VERY_COLD -> "두꺼운 외투로 단단히 챙겨 입으세요"
    }

    // 체감 + 대표 요인 한 문장
    fun headline(assessment: ComfortAssessment): String {
        val lead = thermalTalk(assessment.thermalLevel)
        val top = assessment.factors.firstOrNull() ?: return "$lead."
        return "$lead. ${factorTalk(top)}"
    }

    // 대표 요인 하나의 옷차림 제안, 없으면 체감 기준
    fun subMessage(assessment: ComfortAssessment): String {
        val top = assessment.factors.firstOrNull()
        return if (top != null) outfitTalk(top)
        else thermalOutfitTalk(assessment.thermalLevel)
    }

    fun factorNotices(assessment: ComfortAssessment, limit: Int = 2): List<String> =
        assessment.factors.take(limit).map { notice(it) }
}
