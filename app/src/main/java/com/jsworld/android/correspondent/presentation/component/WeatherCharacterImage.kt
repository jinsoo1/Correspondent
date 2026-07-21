package com.jsworld.android.correspondent.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState

@Composable
fun WeatherCharacterImage(
    characterType: CharacterType,
    weatherState: WeatherCharacterState,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(
            id = getWeatherCharacterImageRes(
                characterType = characterType,
                weatherState = weatherState
            )
        ),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}