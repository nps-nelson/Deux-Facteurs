package com.nps.authenticator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nps.authenticator.data.Account
import com.nps.authenticator.data.AccountRepository

@Composable
fun TrashScreen(vm: AppViewModel) {
    val all by vm.repo.accounts.collectAsState()
    val trash = remember(all) { all.filter { it.deletedAt != null }.sortedByDescending { it.deletedAt } }
    var confirmEmpty by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Account?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NpsTopBar(
                title = "Récemment supprimé",
                onBack = { vm.back() },
                actions = {
                    if (trash.isNotEmpty()) {
                        TextButton(onClick = { confirmEmpty = true }) { Text("Vider") }
                    }
                },
            )
        },
    ) { pad ->
        if (trash.isEmpty()) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("La corbeille est vide", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(Modifier.padding(pad).fillMaxSize()) {
                item {
                    Text(
                        "Les comptes supprimés sont conservés ${AccountRepository.TRASH_DAYS} jours.",
                        Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
                items(trash, key = { it.id }) { a ->
                    val elapsedDays = (System.currentTimeMillis() - (a.deletedAt ?: 0L)) / 86_400_000L
                    val left = (AccountRepository.TRASH_DAYS - elapsedDays).coerceAtLeast(0)
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(a.title)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(a.title, fontSize = 16.sp)
                            if (a.name.isNotBlank() && a.issuer.isNotBlank()) {
                                Text(a.name, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                            }
                            Text("$left j restants", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            vm.repo.restore(a.id)
                            vm.toast = "Compte restauré"
                        }) { Text("Restaurer") }
                        IconButton(onClick = { toDelete = a }) {
                            Icon(Icons.Default.Delete, "Supprimer définitivement", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    if (confirmEmpty) {
        AlertDialog(
            onDismissRequest = { confirmEmpty = false },
            title = { Text("Vider la corbeille ?") },
            text = { Text("Ces comptes seront supprimés définitivement et ne pourront plus être restaurés.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmEmpty = false
                    vm.repo.emptyTrash()
                }) { Text("Vider", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmEmpty = false }) { Text("Annuler") } },
        )
    }
    toDelete?.let { a ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Supprimer définitivement ?") },
            text = { Text("« ${a.title} » ne pourra plus être restauré.") },
            confirmButton = {
                TextButton(onClick = {
                    toDelete = null
                    vm.repo.deleteForever(a.id)
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Annuler") } },
        )
    }
}
