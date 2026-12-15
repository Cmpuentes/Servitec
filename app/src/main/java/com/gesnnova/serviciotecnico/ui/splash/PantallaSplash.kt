package com.gesnnova.serviciotecnico.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.gesnnova.serviciotecnico.R

@Composable
fun PantallaSplash(
    onTerminar: ()-> Unit
){
    val composicion by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.helpdesk))
    val progreso by animateLottieCompositionAsState(composicion, iterations = 1)

    LaunchedEffect (progreso){
        if (progreso == 1f) onTerminar()
    }

    Box (
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ){
        LottieAnimation(
            composition = composicion,
            progress = { progreso },
            modifier = Modifier.size(220.dp)
        )
    }
}