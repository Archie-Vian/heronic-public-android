package ru.axas.heronic.screens.main_home.maps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerInfoWindow
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.utils.PermissionsModule
import ru.axas.heronic.base.compose_items.utils.getLocationDevice
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.local.GlobalDada
import ru.axas.heronic.models.local.gDCurrentPosition
import ru.axas.heronic.models.local.gDSetGeo


@Composable
fun MapsScreen(
    meetingsList: List<Meeting>
){
    val context = LocalContext.current

    PermissionsModule.SetLocation(
        address = { address ->
            gDSetGeo(address)
        }
    ).let {
        getLocationDevice(context = context, localGeo = {
            gDCurrentPosition(LatLng(it.first, it.second))
        })
    }

    var coordinates by remember { mutableStateOf(LatLng(45.03, 38.98)) }
    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(key1 = Unit) {
        GlobalDada.value?.currentPosition?.let { coordinates = it }
        cameraPositionState.position = CameraPosition.fromLatLngZoom(coordinates, 16f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {

        GoogleMap(
            cameraPositionState = cameraPositionState
        ){
            meetingsList.forEach { meeting ->
                if (meeting.latitude != null && meeting.longitude != null) {
                    MarkerInfoWindow(
                        state = MarkerState(position = LatLng(meeting.latitude, meeting.longitude)),
                        icon = BitmapDescriptorFactory.fromResource(R.drawable.ic_marker)
                    ){
                        Column(
                            modifier = Modifier
                                .background(Color.Transparent),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = meeting.author?.nickname ?: "")
                            Text(text = meeting.description ?: "")
                        }
                    }
                }

            }

        }

    }



}


