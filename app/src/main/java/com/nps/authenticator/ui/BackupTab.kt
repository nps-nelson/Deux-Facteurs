package com.nps.authenticator.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupTab(vm: AppViewModel, modifier: Modifier = Modifier) {
    val all by vm.repo.accounts.collectAsState()
    val activeCount = all.count { it.deletedAt == null }
    val trashCount = all.count { it.deletedAt != null }

    var exportDialog by remember { mutableStateOf(false) }
    var pendingPassword by remember { mutableStateOf<CharArray?>(null) }
    var importUri by remember { mutableStateOf<Uri?>(null) }

    val create = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        val pwd = pendingPassword
        pendingPassword = null
        if (uri != null && pwd != null) vm.exportTo(uri, pwd) else pwd?.fill('\u0000')
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importUri = uri
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BackupCard(
            title = "Récemment supprimé",
            desc = if (trashCount == 0) "Les comptes supprimés sont conservés 90 jours."
            else "$trashCount compte(s) — conservés 90 jours après suppression.",
            accent = Color(0xFFFF6B6B),
        ) { vm.go(Screen.Trash) }

        BackupCard(
            title = "Exporter les comptes",
            desc = "Fichier chiffré par mot de passe ($activeCount compte(s)). Gardez-le en lieu sûr.",
            accent = MaterialTheme.colorScheme.primary,
        ) {
            if (activeCount == 0) vm.toast = "Aucun compte à exporter" else exportDialog = true
        }

        BackupCard(
            title = "Importer les comptes",
            desc = "Restaurer un fichier .npsbak exporté précédemment.",
            accent = Color(0xFFFFB74D),
        ) { open.launch(arrayOf("*/*")) }
    }

    if (exportDialog) {
        PasswordDialog(
            title = "Mot de passe de la sauvegarde",
            confirm = true,
            onDismiss = { exportDialog = false },
            onOk = { pwd ->
                exportDialog = false
                pendingPassword = pwd
                val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                create.launch("nps-authenticator-$date.npsbak")
            },
        )
    }
    importUri?.let { uri ->
        PasswordDialog(
            title = "Mot de passe de la sauvegarde",
            confirm = false,
            onDismiss = { importUri = null },
            onOk = { pwd ->
                importUri = null
                vm.importFrom(uri, pwd)
            },
        )
    }
}

@Composable
private fun BackupCard(title: String, desc: String, accent: Color, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = accent, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            Text(desc, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        }
    }
}
