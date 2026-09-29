package com.nps.authenticator.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.PersistableBundle
import androidx.biometric.BiometricManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nps.authenticator.data.Account
import com.nps.authenticator.data.AccountRepository
import com.nps.authenticator.data.BackupCodec
import com.nps.authenticator.otp.Base32
import com.nps.authenticator.otp.OtpAlgo
import com.nps.authenticator.otp.OtpAuthUri
import com.nps.authenticator.otp.OtpType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Screen {
    data object Home : Screen
    data object Add : Screen
    data object Trash : Screen
    data object Settings : Screen
    data class Detail(val id: String) : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    val repo = AccountRepository(app)
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var screen by mutableStateOf<Screen>(Screen.Home)
        private set
    var tab by mutableIntStateOf(0)
    var toast by mutableStateOf<String?>(null)

    var lockEnabled by mutableStateOf(prefs.getBoolean("lock", false))
        private set
    var locked by mutableStateOf(lockEnabled)
    var secure by mutableStateOf(prefs.getBoolean("secure", true))
        private set

    fun go(s: Screen) {
        screen = s
    }

    fun back() {
        screen = Screen.Home
    }

    // ---------- Ajout ----------

    /** Retourne true si le texte a été compris (même si le compte existait déjà). */
    fun addFromText(raw: String): Boolean = try {
        val added = OtpAuthUri.parse(raw).count { repo.add(it) }
        toast = when (added) {
            0 -> "Ce compte existe déjà"
            1 -> "Compte ajouté"
            else -> "$added comptes ajoutés"
        }
        true
    } catch (e: Exception) {
        toast = "Code non reconnu : ${e.message ?: "format invalide"}"
        false
    }

    fun addManual(
        issuer: String,
        name: String,
        secret: String,
        type: OtpType,
        algo: OtpAlgo,
        digits: Int,
        period: Int,
    ): Boolean = try {
        Base32.decode(secret)
        val ok = repo.add(
            Account(
                id = Account.newId(),
                issuer = issuer.trim(),
                name = name.trim(),
                secret = Base32.normalize(secret),
                type = type,
                algo = algo,
                digits = digits,
                period = period,
            ),
        )
        toast = if (ok) "Compte ajouté" else "Ce compte existe déjà"
        true
    } catch (e: Exception) {
        toast = e.message ?: "Clé secrète invalide"
        false
    }

    // ---------- Presse-papiers ----------

    fun copy(code: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("code", code)
        clip.description.extras = PersistableBundle().apply {
            putBoolean("android.content.extra.IS_SENSITIVE", true)
        }
        cm.setPrimaryClip(clip)
        toast = "Code copié"
    }

    // ---------- Réglages ----------

    fun setLock(on: Boolean) {
        if (on) {
            val allowed = BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
            val ok = BiometricManager.from(getApplication<Application>()).canAuthenticate(allowed) ==
                BiometricManager.BIOMETRIC_SUCCESS
            if (!ok) {
                toast = "Configurez d'abord un verrouillage d'écran ou une empreinte sur l'appareil"
                return
            }
        }
        lockEnabled = on
        prefs.edit().putBoolean("lock", on).apply()
    }

    fun updateSecure(on: Boolean) {
        secure = on
        prefs.edit().putBoolean("secure", on).apply()
    }

    // ---------- Sauvegarde chiffrée ----------

    fun exportTo(uri: Uri, password: CharArray) {
        val list = repo.accounts.value.filter { it.deletedAt == null }
        viewModelScope.launch {
            try {
                val bytes = withContext(Dispatchers.Default) { BackupCodec.export(list, password) }
                withContext(Dispatchers.IO) {
                    val out = getApplication<Application>().contentResolver.openOutputStream(uri, "wt")
                        ?: throw IllegalStateException("Impossible d'écrire le fichier")
                    out.use { it.write(bytes) }
                }
                toast = "Sauvegarde exportée (${list.size} comptes)"
            } catch (e: Exception) {
                toast = "Échec de l'export : ${e.message}"
            } finally {
                password.fill('\u0000')
            }
        }
    }

    fun importFrom(uri: Uri, password: CharArray) {
        viewModelScope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    val input = getApplication<Application>().contentResolver.openInputStream(uri)
                        ?: throw IllegalStateException("Fichier illisible")
                    input.use { it.readBytes() }
                }
                val list = withContext(Dispatchers.Default) { BackupCodec.import(bytes, password) }
                val n = repo.merge(list)
                toast = if (n == 0) "Aucun nouveau compte (déjà présents)" else "$n compte(s) importé(s)"
            } catch (e: Exception) {
                toast = "Import impossible : mot de passe incorrect ou fichier invalide"
            } finally {
                password.fill('\u0000')
            }
        }
    }
}
