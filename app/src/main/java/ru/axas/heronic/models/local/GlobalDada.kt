package ru.axas.heronic.models.local

import android.location.Address
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
import com.google.android.gms.maps.model.LatLng
import ru.axas.heronic.base.utils.EventProject
import ru.axas.heronic.base.utils.SingleLiveEvent
import ru.axas.heronic.base.utils.logD
//import ru.axas.heronic.base.utils.EventProject
//import ru.axas.heronic.base.utils.SingleLiveEvent
//import ru.axas.heronic.models.api.GettingEvent
//import ru.axas.heronic.models.api.GettingOrderWithWinner
//import ru.axas.heronic.models.api.GettingServerCategory
//import ru.axas.heronic.models.api.GettingUser
//import ru.axas.heronic.models.api.InfoCategory
//import ru.axas.heronic.models.api.forms.creating.CreatingForm

var GlobalDada = SingleLiveEvent<DataSingleLive>()

data class DataSingleLive(
    val isLoad: Boolean = false,
    val messageSnack: EventProject<String?> = EventProject(null),
//    val isVisibleNavBottom: Boolean = false,
//    val isActiveLink: Boolean = false,
//    val geoAddress: String = "",
//    val chooseOrder: GettingOrderWithWinner? = null,
//    val onInfoCategory: InfoCategory? = null,
//    val navHeight: Dp = 0.dp,
//    val profile: GettingUser? = null,
//    val deepLinkData: DeepLink? = null,
//    val currentPosition: LatLng? = LatLng(38.70789, -9.136594),
//    val selectedPosition: LatLng? = null,
//    val userId: Int? = null,
//    val chooseEvent: GettingEvent? = null,
//    val serviceMenu: ServScrNavigate? = null,
//    val formLocal: CreatingForm? = null,
//    val openFormsScreensFrom: OpenFormsScreens? = null,
//    val categoryMock: GettingServerCategory? = null,
)
//
//fun gDDeepLinkToNull() {
//    GlobalDada.value = GlobalDada.value?.copy(deepLinkData = null)
//}
//
//fun gDUpdateUnreadMessage(newValue: Int?){
//    GlobalDada.value = GlobalDada.value?.copy(unreadMessages = newValue)
//}
//
//fun gDUpdateCategoryListMock(newList: GettingServerCategory?) {
//    GlobalDada.value = GlobalDada.value?.copy(categoryMock = newList)
//}
//
//fun gDUpdateOpenFormsScreensFrom(newState: OpenFormsScreens) {
//    GlobalDada.value = GlobalDada.value?.copy(openFormsScreensFrom = newState)
//}
//
//fun gDUpdateSurveyLocal(updateCreatingForm: CreatingForm) {
//    GlobalDada.value = GlobalDada.value?.copy(formLocal = updateCreatingForm)
//}
//
//fun gDNavInfoCategory(category: InfoCategory?) {
//    GlobalDada.value = GlobalDada.value?.copy(onInfoCategory = category)
//        ?: DataSingleLive().copy(onInfoCategory = category)
//}
//
//fun getGDNavInfoCategory(): InfoCategory? {
//    val cat = GlobalDada.value?.onInfoCategory
//    gDNavInfoCategory(null)
//    return cat
//}
//
//fun gDSetGeo(addresses: List<Address>) {
//    val address = addresses.getOrNull(0)?.getAddressLine(0) ?: ""
//    logD("location setGeoLocationAddress $address")
//    GlobalDada.value = GlobalDada.value?.copy(geoAddress = address)
//        ?: DataSingleLive().copy(geoAddress = address)
//}
//
//fun gDNavHeight(navHeight: Dp) {
//    GlobalDada.value = GlobalDada.value?.copy(navHeight = navHeight)
//        ?: DataSingleLive().copy(navHeight = navHeight)
//}
//
//fun gDCurrentPosition(currentPosition: LatLng) {
//    GlobalDada.value = GlobalDada.value?.copy(currentPosition = currentPosition)
//        ?: DataSingleLive().copy(currentPosition = currentPosition)
//}
//
//fun gDSelectedPosition(selectedPosition: LatLng) {
//    GlobalDada.value = GlobalDada.value?.copy(selectedPosition = selectedPosition)
//        ?: DataSingleLive().copy(selectedPosition = selectedPosition)
//}
//
//fun gDCurrentServiceMenu(serviceMenu: ServScrNavigate) {
//    GlobalDada.value = GlobalDada.value?.copy(serviceMenu = serviceMenu)
//        ?: DataSingleLive().copy(serviceMenu = serviceMenu)
//}
//
//fun gDSetGettingOrder(chooseOrder: GettingOrderWithWinner) {
//    GlobalDada.value = GlobalDada.value?.copy(chooseOrder = chooseOrder)
//        ?: DataSingleLive().copy(chooseOrder = chooseOrder)
//}
//
//fun gDSetUserId(userId: Int) {
//    GlobalDada.value = GlobalDada.value?.copy(userId = userId)
//        ?: DataSingleLive().copy(userId = userId)
//}
//
//fun gDSetEvent(event: GettingEvent?) {
//    GlobalDada.value = GlobalDada.value?.copy(chooseEvent = event)
//        ?: DataSingleLive().copy(chooseEvent = event)
//}
//
//
//fun gDSetNewProfile(profile: GettingUser?) {//todo()
//    GlobalDada.value = GlobalDada.value?.copy(profile = profile)
//        ?: DataSingleLive().copy(profile = profile)
//}
//
//fun gDSetVisibleNavBottom(isVisible: Boolean) {
//    GlobalDada.value = GlobalDada.value?.copy(isVisibleNavBottom = isVisible)
//        ?: DataSingleLive().copy(isVisibleNavBottom = isVisible)
//}
//
//fun gDSetActiveLink(isActive: Boolean) {
//    GlobalDada.value = GlobalDada.value?.copy(isActiveLink = isActive)
//        ?: DataSingleLive().copy(isActiveLink = isActive)
//}

fun gDMessage(text: String?) {
    GlobalDada.value =
        GlobalDada.value?.copy(messageSnack = EventProject(text))
            ?: DataSingleLive().copy(messageSnack = EventProject(null))
}

fun gDSetLoader(isLoad: Boolean) {
    GlobalDada.value = GlobalDada.value?.copy(isLoad = isLoad)
        ?: DataSingleLive().copy(isLoad = isLoad)
}

fun gDLoaderStart() {
    GlobalDada.value = GlobalDada.value?.copy(isLoad = true)
        ?: DataSingleLive().copy(isLoad = true)
}

fun gDLoaderStop() {
    GlobalDada.value = GlobalDada.value?.copy(isLoad = false)
        ?: DataSingleLive().copy(isLoad = false)
}

@Composable
fun GlobalDataObserver(observe: (DataSingleLive) -> Unit) {
    DisposableEffect(GlobalDada) {
        val observer = Observer<DataSingleLive> { newValue ->
            observe.invoke(newValue)
        }

        GlobalDada.observeForever(observer)

        onDispose {
            GlobalDada.removeObserver(observer)
        }
    }
}

val LocalGlobalData = staticCompositionLocalOf { DataSingleLive() }


