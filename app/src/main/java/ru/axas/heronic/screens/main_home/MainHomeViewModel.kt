package ru.axas.heronic.screens.main_home

import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.screens.main_home.notification.NotificationScreen
import javax.inject.Inject

enum class MainHomeContentState {
    VIDEO, MAP, FILTERS
}

data class MainHomeScreenState(
    val prevContentState: MainHomeContentState? = null,
    val currentContentState: MainHomeContentState = MainHomeContentState.VIDEO,
    val token: String = ""
)

@HiltViewModel
class MainHomeViewModel @Inject constructor(
    prefs: DataStorePrefs
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(
        MainHomeScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

//    fun goToFilters() {
//        FiltersScreen.route(navController)
//    }

    fun goToNotification(navController: NavHostController) {
        NotificationScreen.route(navController)
    }

    fun goToVideo() {
        _viewState.update {
            it.copy(
                prevContentState = it.currentContentState,
                currentContentState = MainHomeContentState.VIDEO
            )
        }
    }

    fun goToMap() {
        _viewState.update {
            it.copy(
                prevContentState = it.currentContentState,
                currentContentState = MainHomeContentState.MAP
            )
        }
    }

    fun goToFilters() {
        _viewState.update {
            it.copy(
                prevContentState = it.currentContentState,
                currentContentState = MainHomeContentState.FILTERS
            )
        }
    }
}