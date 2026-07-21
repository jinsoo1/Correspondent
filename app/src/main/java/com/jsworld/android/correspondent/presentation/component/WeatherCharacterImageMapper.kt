package com.jsworld.android.correspondent.presentation.component

import androidx.annotation.DrawableRes
import com.jsworld.android.correspondent.R
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState


@DrawableRes
fun getWeatherCharacterImageRes(
    characterType: CharacterType,
    weatherState: WeatherCharacterState
): Int {
    return when (characterType) {
        CharacterType.MALE -> {
            when (weatherState) {
                WeatherCharacterState.SUNNY -> R.drawable.male_character_sunny
                WeatherCharacterState.CLOUDY -> R.drawable.male_character_cloudy
                WeatherCharacterState.RAINY -> R.drawable.male_character_rainy
                WeatherCharacterState.SNOWY -> R.drawable.male_character_snowy
                WeatherCharacterState.HOT -> R.drawable.male_character_hot
                WeatherCharacterState.COLD -> R.drawable.male_character_cold
            }
        }

        CharacterType.FEMALE -> {
            when (weatherState) {
                WeatherCharacterState.SUNNY -> R.drawable.female_character_sunny
                WeatherCharacterState.CLOUDY -> R.drawable.female_character_cloudy
                WeatherCharacterState.RAINY -> R.drawable.female_character_rainy
                WeatherCharacterState.SNOWY -> R.drawable.female_character_snowy
                WeatherCharacterState.HOT -> R.drawable.female_character_hot
                WeatherCharacterState.COLD -> R.drawable.female_character_cold
            }
        }
    }
}