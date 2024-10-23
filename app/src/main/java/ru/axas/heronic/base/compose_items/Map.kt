package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.local.GlobalDada
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun MapAddress(
    modifier: Modifier = Modifier,
    markerAddressDetail: String,
    onLatLng: (LatLng) -> Unit,
    onNext: () -> Unit,
    onBackClick: () -> Unit = {},
) {
    var coordinates by remember { mutableStateOf(LatLng(45.03, 38.98)) }
    val cameraPositionState = rememberCameraPositionState()
    var zoom: Float by rememberState { 18f }
    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = Unit) {
        GlobalDada.value?.currentPosition?.let { coordinates = it }
        cameraPositionState.position = CameraPosition.fromLatLngZoom(coordinates, zoom)
    }

    LaunchedEffect(key1 = cameraPositionState.isMoving) {
        onLatLng(
            LatLng(
                cameraPositionState.position.target.latitude,
                cameraPositionState.position.target.longitude,
            )
        )
    }

    val uiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                myLocationButtonEnabled = false,
                zoomControlsEnabled = false
            )
        )
    }

    val properties by remember {
        mutableStateOf(
            MapProperties(
                isMyLocationEnabled = true
            )
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = modifier.fillMaxWidth(),
            cameraPositionState = cameraPositionState,
            uiSettings = uiSettings,
            properties = properties
        ) {
            Marker(
                state = MarkerState(
                    position = cameraPositionState.position.target
                )
            )
        }
        Box(
            modifier = modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Color.Transparent),
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color.Transparent),
            ) {
                //Кнопка назад
                Box(
                    modifier = Modifier
                        .padding(
                            start = dimensionResource(R.dimen.default_padding),
                            top = dimensionResource(R.dimen.default_padding),
                        )
                        .size(56.dp)
                        .clip(ThemeHeronic.shape.mediumAll)
                        .background(ThemeHeronic.colors.primary)
                        .clickable(onClick = onBackClick)
                ) {
                    Icon(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(dimensionResource(R.dimen.default_padding))
                            .rotate(180f),
                        painter = painterResource(R.drawable.ic_arrow),
                        contentDescription = ""
                    )
                }

                //Адрес
                Box(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding))
                        .height(56.dp)
                        .clip(ThemeHeronic.shape.mediumAll)
                        .background(ThemeHeronic.colors.primary)
                ) {
                    Text(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                        text = markerAddressDetail,
                        style = ThemeHeronic.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(modifier = Modifier.align(Alignment.CenterEnd)) {
            Box(
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.small_def_padding))
                    .size(dimensionResource(R.dimen.map_contorls_size))
                    .clip(ThemeHeronic.shape.mapControlsAll)
                    .background(ThemeHeronic.colors.primary)
                    .clickable(onClick = {
                        scope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.zoomIn(),
                                1000
                            )
                        }
                    })
            ) {
                Icon(
                    modifier = Modifier
                        .rotate(45f)
                        .align(Alignment.Center)
                        .size(16.dp),
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = "",
                    tint = ThemeHeronic.colors.onPrimary
                )
            }

            Box(
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.small_def_padding))
                    .size(dimensionResource(R.dimen.map_contorls_size))
                    .clip(ThemeHeronic.shape.mapControlsAll)
                    .background(ThemeHeronic.colors.primary)
                    .clickable(onClick = {
                        scope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.zoomOut(),
                                1000
                            )
                        }
                    })
            ) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(20.dp),
                    painter = painterResource(R.drawable.ic_minus),
                    contentDescription = "",
                    tint = ThemeHeronic.colors.onPrimary
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = dimensionResource(R.dimen.small_def_padding),
                    bottom = dimensionResource(R.dimen.default_padding) * 6
                )
                .size(dimensionResource(R.dimen.map_contorls_size))
                .clip(ThemeHeronic.shape.mapControlsAll)
                .background(ThemeHeronic.colors.primary)
                .clickable(onClick = {
//                    coordinates = LatLng(LocationServices.getFusedLocationProviderClient(context).lastLocation.result.latitude, LocationServices.getFusedLocationProviderClient(context).lastLocation.result.latitude)
//                    scope.launch {
//                        cameraPositionState.animate(
//                            CameraUpdateFactory.newCameraPosition(
//                                CameraPosition.fromLatLngZoom(
//                                    coordinates,
//                                    cameraPositionState.position.zoom
//                                )
//                            ),
//                            1000
//                        )
//                    }
                })
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(20.dp),
                painter = painterResource(R.drawable.ic_location),
                contentDescription = "",
                tint = ThemeHeronic.colors.onPrimary
            )
        }

        ButtonApp(
            text = stringResource(R.string.button_ready),
            onClick = onNext,
            contentColor = ThemeHeronic.colors.primary,
            backgroundColor = ThemeHeronic.colors.secondary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.default_padding))
        )
    }
}

@Composable
fun ItemInterMap(
    modifier: Modifier = Modifier,
    textPlaceholder: String = "",
    placeholderColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    shape: CornerBasedShape = ThemeHeronic.shape.smallAll,
    textValue: TextFieldValue,
    onClick: () -> Unit,
    style: TextStyle = ThemeHeronic.typography.bodyLarge,
    backgroundColor: Color = ThemeHeronic.colors.primary
) {
    OutlinedTextFieldApp(
        modifier = modifier,
        value = textValue,
        onValueChange = {},
        readOnly = true,
        onClickContainer = onClick,
        placeholder = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = textPlaceholder,
                    color = placeholderColor,
                    style = style
                )
            }
        },
        minLinesForeHeight = 2,
        containerColor = backgroundColor,
        trailingIcon = {
            Box(modifier = Modifier.clip(CircleShape)) {
                Icon(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.date_trailing_size))
                        .align(Alignment.Center),
                    painter = painterResource(R.drawable.ic_arrow),
                    contentDescription = "",
                    tint = ThemeHeronic.colors.onPrimaryVariant
                )
            }
        },
        isPlaceholderCollapse = false,
        singleLine = true,
        shape = shape,
        textStyle = style,
        borderColor = ThemeHeronic.colors.primary,
        noActiveBorderColor = ThemeHeronic.colors.primary.copy(.0f),
        sizeStrokeWidthLoaderHomeScreen = dimensionResource(R.dimen.line_height)
    )
}

// TODO
@Composable
fun NewMeetingItemInterMap(
    modifier: Modifier = Modifier,
    textPlaceholder: String = "",
    placeholderColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    shape: CornerBasedShape = ThemeHeronic.shape.smallAll,
    value: String,
    onClick: () -> Unit,
    style: TextStyle = ThemeHeronic.typography.bodyLarge,
    backgroundColor: Color = ThemeHeronic.colors.primary
) {
    OutlinedTextFieldApp(
        modifier = modifier,
        value = TextFieldValue(value),
        onValueChange = {},
        readOnly = true,
        onClickContainer = onClick,
        placeholder = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = textPlaceholder,
                    color = placeholderColor,
                    style = style
                )
            }
        },
        minLinesForeHeight = 2,
        containerColor = backgroundColor,
        trailingIcon = {
            Box(modifier = Modifier.clip(CircleShape)) {
                Icon(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.date_trailing_size))
                        .align(Alignment.Center),
                    painter = painterResource(R.drawable.ic_arrow),
                    contentDescription = "",
                    tint = ThemeHeronic.colors.onPrimaryVariant
                )
            }
        },
        isPlaceholderCollapse = false,
        singleLine = true,
        shape = shape,
        textStyle = style,
        borderColor = ThemeHeronic.colors.primary,
        noActiveBorderColor = ThemeHeronic.colors.primary.copy(.0f),
        sizeStrokeWidthLoaderHomeScreen = dimensionResource(R.dimen.line_height)
    )
}