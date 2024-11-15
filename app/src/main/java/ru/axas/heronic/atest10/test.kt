package ru.axas.heronic.atest10

import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateInt
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@OptIn(ExperimentalTransitionApi::class)
@Preview
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel1 = hiltViewModel()
) {
    Column {
        val transition = updateTransition(
            targetState = homeViewModel.visitorCount.collectAsState().value,
            label = "Visitors"
        )

        val animatedCount = transition.animateInt(
            transitionSpec = { tween(1000) },
            label = "Count"
        ) { state -> state }
        val animatedWidth = transition.animateDp(
            transitionSpec = { tween(1000) },
            label = "Width"
        ) { state -> (state / 500f * 300f).dp }

        val alertTransition = transition.createChildTransition { state ->
            state > 300
        }
        val animatedColor = alertTransition.animateColor(
            transitionSpec = { tween(1000) },
            label = "Color"
        ) { state -> if (state) Color.Red else Color.Blue }

        Text(
            text = "Visitors: ${animatedCount.value}",
            fontSize = 30.sp
        )
        Spacer(
            modifier = Modifier
                .height(40.dp)
                .width(animatedWidth.value)
                .background(animatedColor.value)
        )
    }
}

@HiltViewModel
class HomeViewModel1 @Inject constructor() : ViewModel() {

    val visitorCount = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(2000)
                visitorCount.value = Random.nextInt(100, 500)
            }
        }
    }
}