package ru.axas.heronic.main

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.BottomNavBar
import ru.axas.heronic.base.compose_items.IconButton
import ru.axas.heronic.base.extensions.asVector
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.base.utils.navigation.NavigationActionsBar
import ru.axas.heronic.models.local.DataSingleLive
import ru.axas.heronic.models.local.GlobalDada
import ru.axas.heronic.models.local.GlobalDataObserver
import ru.axas.heronic.models.local.LevelDestinationBar
import ru.axas.heronic.screens.about_dev.AboutDeveloperScreen
import ru.axas.heronic.screens.authorization.AuthorizationScreen
import ru.axas.heronic.screens.calendar.CalendarScreen
import ru.axas.heronic.screens.common.AuthTokenViewModel
import ru.axas.heronic.screens.community.CommunityScreen
import ru.axas.heronic.screens.idea.edit.NewIdeaScreen
import ru.axas.heronic.screens.main_home.MainHomeScreen
import ru.axas.heronic.screens.main_home.notification.NotificationScreen
import ru.axas.heronic.screens.meeting.create.NewMeetingScreen
import ru.axas.heronic.screens.meeting.detail.MeetingScreen
import ru.axas.heronic.screens.profile.detail.ProfileScreen
import ru.axas.heronic.screens.profile.edit.EditProfileScreen
import ru.axas.heronic.screens.profile.settings.SettingsScreen
import ru.axas.heronic.screens.registration.RegistrationScreen
import ru.axas.heronic.screens.splash.SplashScreen
import ru.axas.heronic.screens.verification.VerificationScreen
import ru.axas.heronic.ui.theme.AppTheme

enum class AppGraph {
    ROOT_GRAPH,
    MAIN_GRAPH
}

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    val snackBarHost = remember { SnackbarHostState() }
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var globalData by remember { mutableStateOf(GlobalDada.value ?: DataSingleLive()) }
    val snackbarText by rememberState { MutableSharedFlow<String?>() }
    var startDestination by rememberState { SplashScreen.route }
    val authTokenViewModel = hiltViewModelApp<AuthTokenViewModel>()
    val authTokenViewState by authTokenViewModel.viewState.collectAsState()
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
        if (!text.isNullOrEmpty()) {
            logE(text)
            snackBarHost.showSnackbar(
                message = text,
                duration = SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(Unit) {
        snackbarText.collectLatest { text ->
            if (!text.isNullOrEmpty()) {
                logE(text)
                snackBarHost.showSnackbar(
                    message = text,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }


    Scaffold(
        modifier = Modifier
//            .background(AppTheme.colors.backgroundPrimary)
//            .systemBarsPadding()
            .fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        bottomBar = {
            if (authTokenViewState.token.isNullOrBlank().not()) {
                BottomNavigationBar(navController)
            }
        },
        snackbarHost = {
            SnackbarHost(
                modifier = Modifier
                    .padding(16.dp)
                    .imePadding(),
                hostState = snackBarHost
            ) { snackbarData ->
                CustomSnackBar(
                    message = snackbarData.visuals.message,
                    onDismiss = { snackbarData.dismiss() }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            navController = navController,
            startDestination = SplashScreen.route,
            route = AppGraph.ROOT_GRAPH.name
        ) {
            SplashScreen(this, navController).addScreen()
            AuthorizationScreen(this, navController).addScreen()
            RegistrationScreen(this, navController).addScreen()

            navigation(
                startDestination = MainHomeScreen.route,
                route = AppGraph.MAIN_GRAPH.name
            ) {
                MainHomeScreen(this, navController).addScreen()
                ProfileScreen(this, navController).addScreen()
                EditProfileScreen(this, navController).addScreen()
                AboutDeveloperScreen(this, navController).addScreen()
                SettingsScreen(
                    this,
                    navController
                ) { scope.launch { snackbarText.emit(it) } }.addScreen()
                NotificationScreen(this, navController).addScreen()
                CalendarScreen(this, navController).addScreen()
                VerificationScreen(this, navController).addScreen()
                NewMeetingScreen(this, navController).addScreen()
                NewIdeaScreen(this, navController).addScreen()
                CommunityScreen(this, navController).addScreen()
                MeetingScreen(this, navController).addScreen()
            }
        }
    }
}

@Composable
fun CustomSnackBar(
    message: String,
    onDismiss: () -> Unit,
    containerColor: Color = AppTheme.colors.pink50,
    contentColor: Color = AppTheme.colors.textPrimary,
) {
    Snackbar(
        containerColor = containerColor,
        contentColor = contentColor,
        dismissAction = {
            IconButton(
                imageVector = R.drawable.ic_cross.asVector(),
                tint = AppTheme.colors.onPink100,
                hasRipple = true,
                contentPadding = PaddingValues(8.dp),
                onClick = onDismiss
            )
        }
    ) {
        Text(text = message)
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val navigationActions = remember(navController) { NavigationActionsBar(navController) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val selectedDestination = navBackStackEntry?.destination?.route ?: return

//    if (selectedDestination == SplashScreen.route) return

    val isCheck = LIST_BAR.any { it.route?.split(".")?.get(4) == selectedDestination.split(".")[4] }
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
    // Главный
    LevelDestinationBar(
        route = MainHomeScreen.route,
        iconIdOn = R.drawable.ic_heronic_logo,
        iconText = "home"
    ),
    // Календарь
    LevelDestinationBar(
        route = CalendarScreen.route,
        iconIdOn = R.drawable.ic_calendar,
        iconText = "calendar"
    ),
    // Поиск (сообщество)
    LevelDestinationBar(
        route = CommunityScreen.route,
        iconIdOn = R.drawable.ic_search,
        iconText = "search"
    ),
    // Профиль
    LevelDestinationBar(
        route = ProfileScreen.defaultRoute,
        iconIdOn = R.drawable.ic_profile,
        iconText = "profile"
    )
)