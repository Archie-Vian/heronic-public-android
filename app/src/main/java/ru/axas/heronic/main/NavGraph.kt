package ru.axas.heronic.main


import android.content.res.Resources
import android.os.Message
import android.provider.ContactsContract.Profile
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.BottomNavBar
import ru.axas.heronic.base.utils.logD
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.NavigationActionsBar
import ru.axas.heronic.models.local.DataSingleLive
import ru.axas.heronic.models.local.GlobalDada
import ru.axas.heronic.models.local.GlobalDataObserver
import ru.axas.heronic.models.local.LevelDestinationBar
import ru.axas.heronic.models.local.gDNavHeight
import ru.axas.heronic.screens.about_dev.AboutDeveloperScreen
import ru.axas.heronic.screens.authorization.AuthorizationScreen
import ru.axas.heronic.screens.calendar_screen.CalendarScreen
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import ru.axas.heronic.screens.filters_screen.FiltersScreen
import ru.axas.heronic.screens.main_home.MainHomeScreen
import ru.axas.heronic.screens.main_home.notifications.NotificationScreen
import ru.axas.heronic.screens.new_meeting_screen.NewMeetingScreen
import ru.axas.heronic.screens.profile_screen.ProfileScreen
import ru.axas.heronic.screens.profile_screen.settings_screen.SettingsScreen
import ru.axas.heronic.screens.registration.RegistrationScreen
import ru.axas.heronic.screens.splash.Splash
import ru.axas.heronic.screens.verification_screen.VerificationScreen
import ru.axas.heronic.ui.theme.ThemeHeronic

enum class GraphApp {
    ROOT_GRAPH,
    MAIN_GRAPH
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
){

    val snackBarHost = remember { SnackbarHostState() }

    val context = LocalContext.current.applicationContext
    val des = LocalDensity.current
    val scope = rememberCoroutineScope()
    var globalData by remember { mutableStateOf(GlobalDada.value ?: DataSingleLive()) }
    GlobalDataObserver {
        globalData = it
    }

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

    LaunchedEffect(globalData.messageSnack) {
        val text = globalData.messageSnack.value
        if (!text.isNullOrEmpty()){
            logE(text)
            snackBarHost.showSnackbar(
                message = text,
                duration = SnackbarDuration.Long
            )
        }
    }

    Box(
        modifier = Modifier
            .systemBarsPadding()
            .background(ThemeHeronic.colors.primary)
            .fillMaxSize()
    ){
        NavHost(
            modifier = Modifier.fillMaxSize(),
            navController = navController,
            startDestination = Splash.rote,
            route = GraphApp.ROOT_GRAPH.name
        ){
            Splash(this, navController).addRoute()
            AuthorizationScreen(this, navController).addRoute()
            RegistrationScreen(this, navController).addRoute()


            navigation(
                startDestination = MainHomeScreen.rote,
                route = GraphApp.MAIN_GRAPH.name
            ){
                MainHomeScreen(this, navController).addRoute()
                FiltersScreen(this, navController).addRoute()
                ProfileScreen(this, navController).addRoute()
                EditProfileScreen(this, navController).addRoute()
                AboutDeveloperScreen(this, navController).addRoute()
                SettingsScreen(this, navController).addRoute()
                NotificationScreen(this, navController).addRoute()
                CalendarScreen(this, navController).addRoute()
                VerificationScreen(this, navController).addRoute()
                NewMeetingScreen(this, navController).addRoute()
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
            }
        }

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            SnackbarHost(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = dimensionResource(R.dimen.default_padding))
                    .padding(bottom = dimensionResource(R.dimen.nav_bottom_bar_height)),
                hostState = snackBarHost
            ){ snackbarData ->  
                CustomSnackBar(message = snackbarData.visuals.message)
            }
        }

        Box(
            modifier = Modifier
                .animateContentSize()
                .onSizeChanged { intSize ->
                    scope.launch {
                        val newHeight = with(des) { intSize.height.toDp() }
                        gDNavHeight(newHeight)
                    }
                }
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            BottomNavigationBar(navController = navController)
        }

    }
}


@Composable
fun CustomSnackBar(
    message: String,
    containerColor: Color = ThemeHeronic.colors.onPrimary.copy(alpha = .8f),
    contentColor: Color = ThemeHeronic.colors.primary
){
    Snackbar(
        containerColor = containerColor,
        contentColor = contentColor
    ){
        Text(text = message)
    }
}

@Composable
fun BottomNavigationBar(
    navController: NavHostController
) {
    val navigationActions = remember(navController) { NavigationActionsBar(navController) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val selectedDestination = navBackStackEntry?.destination?.route ?: return
    val isCheck = LIST_BAR.any { it.route?.split(".")?.get(4)  == selectedDestination.split(".")[4] }
    var globalData by remember { mutableStateOf(GlobalDada.value ?: DataSingleLive()) }
    GlobalDataObserver { globalData = it }

    BottomNavBar(
        visible = isCheck,
        selectedDestination = selectedDestination,
        listMenuBar = LIST_BAR
    ) { replyDestination ->
        navigationActions.navigateTo(replyDestination)
    }
}


val LIST_BAR = listOf(
    //Главный
    LevelDestinationBar(
        route = MainHomeScreen.rote,
        iconIdOn = R.drawable.ic_heronic_logo,
        iconText = "home"
    ),
    //Календарь
    LevelDestinationBar(
        route = CalendarScreen.rote,
        iconIdOn = R.drawable.ic_calendar,
        iconText = "calendar"
    ),
    //Поиск
    LevelDestinationBar(
        route = null,
        iconIdOn = R.drawable.ic_search,
        iconText = "search"
    ),
    //Профиль
    LevelDestinationBar(
        route = ProfileScreen.rote,
        iconIdOn = R.drawable.ic_profile,
        iconText = "profile"
    )
)















