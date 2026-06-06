package com.example.worktimetracker.sync

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import com.google.api.services.sheets.v4.SheetsScopes
import com.example.worktimetracker.data.WorkEntry
import com.example.worktimetracker.ui.theme.*

@Composable
fun SyncScreen(
    viewModel: SyncViewModel,
    allEntries: List<WorkEntry>,
    onDismiss: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    // Лаунчер для Google Sign-In
    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.result
                account.email?.let { viewModel.onSignedIn(it) }
            } catch (e: Exception) {
                // Ошибка входа
            }
        }
    }

    fun startSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(
                Scope(SheetsScopes.SPREADSHEETS),
                Scope(DriveScopes.DRIVE_FILE)
            )
            .build()
        val client = GoogleSignIn.getClient(context, gso)
        signInLauncher.launch(client.signInIntent)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Sync,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Синхронизация", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                if (!state.isSignedIn) {
                    // Не авторизован
                    Text(
                        "Войдите через Google чтобы синхронизировать данные между устройствами.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Button(
                        onClick = { startSignIn() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4))
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Войти через Google")
                    }
                } else {
                    // Авторизован
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = AccentBlue,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Google аккаунт", fontSize = 11.sp, color = TextSecondary)
                                Text(state.accountName, fontSize = 13.sp, color = TextPrimary)
                            }
                        }
                    }

                    // Статус синхронизации
                    if (state.lastSyncTime.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = GreenHours,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(state.lastSyncTime, fontSize = 12.sp, color = GreenHours)
                        }
                    }

                    // Ссылка на таблицу
                    if (state.spreadsheetUrl.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW,
                                    Uri.parse(state.spreadsheetUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, tint = AccentBlue)
                            Spacer(Modifier.width(6.dp))
                            Text("Открыть таблицу в браузере", color = AccentBlue, fontSize = 13.sp)
                        }
                    }

                    // Ошибка
                    if (state.error != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF3A1A1A)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                state.error!!,
                                color = Color(0xFFFF453A),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Кнопка синхронизации
                    Button(
                        onClick = { viewModel.syncNow(allEntries) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) {
                        if (state.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Синхронизация...")
                        } else {
                            Icon(Icons.Default.Sync, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Синхронизировать (${allEntries.size} записей)")
                        }
                    }

                    // Выход
                    TextButton(
                        onClick = { viewModel.signOut() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Выйти из аккаунта", color = Color(0xFFFF453A), fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = AccentBlue)
            }
        }
    )
}
