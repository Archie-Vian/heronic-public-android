package ru.axas.heronic.main


import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.screens.authorization.AuthorizationScreen
import ru.axas.heronic.ui.theme.ThemeHeronic

enum class GraphApp {
    ROOT_GRAPH,
    MAIN_GRAPH
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
){

    val context = LocalContext.current.applicationContext
    val des = LocalDensity.current
    val scope = rememberCoroutineScope()

//    PermissionsModule.SetLocation(
//        address = { address ->
//            gDSetGeo(address)
//        }
//    ).let {
//        getLocationDevice(context = context, localGeo = {
//            gDCurrentPosition(LatLng(it.first, it.second))
//        })
//    }
//
//    PermissionsModule.launchPermissionScheduleExactAlarms(response = {})


    Box(
        modifier = Modifier
            .systemBarsPadding()
            .background(ThemeHeronic.colors.primary)
            .fillMaxSize()
    ){
        NavHost(
            modifier = Modifier.fillMaxSize(),
            navController = navController,
            startDestination = AuthorizationScreen.rote,
            route = GraphApp.ROOT_GRAPH.name
        ){
//            Splash(this, navController).addRoute()
            AuthorizationScreen(this, navController).addRoute()
//            RegistrationAccount(this, navController).addRoute()

//            navigation(
//                startDestination = MainHome.rote,
//                route = GraphApp.MAIN_GRAPH.name
//            ){
//                MainHome(this, navController).addRoute()
//                MainProfile(this, navController).addRoute()
//                MainEventsScreen(this, navController).addRoute()
//
//                //Child Screens
//                SettingsPort(this, navController).addRoute()
//                UpdateUser(this, navController).addRoute()
//                AboutTheDeveloper(this, navController).addRoute()
//                AboutTheAppAuthor(this, navController).addRoute()
//                AboutApp(this, navController).addRoute()
//                ProjectSupport(this, navController).addRoute()
//                NewPost(this, navController).addRoute()
//                Chat(this, navController).addRoute()
//                NotificationProfile(this, navController).addRoute()
//                AboutEventScreen(this, navController).addRoute()
//                CreateEventScreen(this, navController).addRoute()
//                AboutUser(this, navController).addRoute()
//            }
        }


    }
}
