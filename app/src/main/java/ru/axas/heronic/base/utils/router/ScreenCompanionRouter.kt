package ru.axas.heronic.base.utils.router

import androidx.navigation.NavHostController
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.utils.navigation.addArgs

/** keyName принимает имя класса, в котором компаньон наследует ScreenCompanionRouter */
abstract class ScreenCompanionRouter {
    protected val keyName = "${this::class.getQualifiedName}/"
    open val route = keyName.addArgs()
    open fun route(host: NavHostController?): Unit? = null
}