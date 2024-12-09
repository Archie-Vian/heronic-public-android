package ru.axas.heronic.data.local

import android.content.Context
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import ru.axas.heronic.BuildConfig
import ru.axas.heronic.base.utils.log.logD
import ru.axas.heronic.models.api.User
import ru.axas.heronic.models.local.LocalAppData
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStorePrefs @Inject constructor(@ApplicationContext val context: Context) {

    private val Context.dataStore by dataStore(
        fileName = "local_data_${BuildConfig.APPLICATION_ID}.json",
        serializer = UserSettingsSerializer(CryptoManager(context))
    )

    inner class TokenData {
        //Токен с сервера
        fun putToken(token: String) = updateLocalData { it.copy(token = token) }
        fun getToken() = getLocalData().token

//        //Токен Firebase
//        fun putTokenFirebase(token: String) = updateLocalData { it.copy(tokenFirebase = token) }
//        fun getTokenFirebase() = getLocalData().tokenFirebase
    }

//    //Переключение уведомлений
//    inner class RefusalOfNotification{
//        fun putFlag(flag: Boolean) = updateLocalData { it.copy(refusalOfNotifications = flag) }
//
//        fun get() = getLocalData().refusalOfNotifications
//    }
//
//    inner class ViewOnBoarding {
//        //OnBoarding или нет
//        fun putTrue() = updateLocalData { it.copy(isViewOnBoarding = true) }
//        fun putFalse() = updateLocalData { it.copy(isViewOnBoarding = false) }
//        fun get() = getLocalData().isViewOnBoarding
//    }
//
//    inner class RefusalOfPolicy {
//        //Отказ от политики
//        fun putTrue() = updateLocalData { it.copy(refusalOfPolicy = true) }
//        fun get() = getLocalData().isViewOnBoarding
//    }

    inner class UserData {
        fun delete() = updateLocalData { it.copy(user = User()) }
        fun get(): User = getLocalData().user ?: User()
        fun update(onUpdate: (User) -> User) {
            updateLocalData { localData ->
                localData.copy(
                    user = onUpdate.invoke(localData.user ?: User())
                )
            }
        }
    }

    fun putHash(newHash: String) = updateLocalData { it.copy(hashCode = newHash) }
    fun getHash() = getLocalData().hashCode

    fun updateLocalData(
        onUpdate: (LocalAppData) -> LocalAppData
    ) = runBlocking {
        context.dataStore.updateData { onUpdate.invoke(it) }
    }

    fun getLocalData(): LocalAppData = runBlocking {
        context.dataStore.data.first()
    }

    fun deleteLocalData() {
        logD("deleteAppSettings")
        updateLocalData { LocalAppData() }
    }
}

class UserSettingsSerializer(
    private val cryptoManager: CryptoManager
) : Serializer<LocalAppData> {

    override val defaultValue: LocalAppData get() = LocalAppData()

    override suspend fun readFrom(input: InputStream): LocalAppData {
        return try {
            val text = input.reader().use { reader -> reader.readText() }
            val decode = cryptoManager.decrypt(text) ?: run { return defaultValue }
            Json.decodeFromString(
                deserializer = LocalAppData.serializer(),
                string = decode
            )
        } catch (e: SerializationException) {
            e.printStackTrace()
            defaultValue
        }
    }

    override suspend fun writeTo(t: LocalAppData, output: OutputStream) {
        try {
            val jsonString = Json.encodeToString(
                serializer = LocalAppData.serializer(),
                value = t
            )
            val encryptBytes = cryptoManager.encrypt(jsonString) ?: return
            output.also {
                it.write(encryptBytes.encodeToByteArray())
            }
        } catch (e: SerializationException) {
            e.printStackTrace()
        }
    }
}