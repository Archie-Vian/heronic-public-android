package ru.axas.heronic.screens.main_home

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.screens.main_home.notifications.NotificationScreen
import javax.inject.Inject

enum class MainHomeContentState {
    VIDEO, MAP, FILTERS;

    companion object {
        private var currentIndex = 0

        private fun current() = entries[currentIndex]

        fun init(): MainHomeContentState {
            return current()
        }

        fun next(): MainHomeContentState {
            if (currentIndex + 1 < entries.size) currentIndex++ else currentIndex = 0
            return current()
        }

        fun prev(): MainHomeContentState {
            if (currentIndex - 1 >= 0) currentIndex-- else currentIndex = entries.size - 1
            return current()
        }

        fun clear() {
            currentIndex = 0
        }
    }
}

data class MainHomeScreenState(
    val prevContentState: MainHomeContentState? = null,
    val currentContentState: MainHomeContentState = MainHomeContentState.init()
)

@HiltViewModel
class MainHomeScreenViewModel @Inject constructor() : BaseViewModel() {

    private val _viewState = MutableStateFlow(MainHomeScreenState())
    val viewState = _viewState.asStateFlow()

//    fun goToFilters() {
//        FiltersScreen.route(navController)
//    }

    fun goToNotification() {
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

//    fun nextState() {
//        _viewState.update {
//            it.copy(contentState = MainHomeContentState.next())
//        }
//    }
//
//    fun prevState() {
//        _viewState.update {
//            it.copy(contentState = MainHomeContentState.prev())
//        }
//    }

    override fun onCleared() {
        MainHomeContentState.clear()
        super.onCleared()
    }
}