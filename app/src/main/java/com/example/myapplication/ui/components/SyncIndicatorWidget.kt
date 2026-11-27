package com.example.myapplication.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.myapplication.data.sync.SyncManager
import com.example.myapplication.ui.utils.FeedbackMessages
import kotlinx.coroutines.launch

enum class SyncState {
    OFFLINE, SYNCING, SYNCED
}

@Composable
fun rememberNetworkStatus(): Boolean {
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(isNetworkConnected(context)) }

    DisposableEffect(context) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isConnected = true
                SyncManager.requestSync(context)
            }
            override fun onLost(network: Network) {
                isConnected = false
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)
        onDispose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }
    return isConnected
}

fun isNetworkConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun rememberSyncState(isConnected: Boolean): SyncState {
    val context = LocalContext.current
    var syncState by remember { mutableStateOf(SyncState.SYNCED) }

    if (!isConnected) return SyncState.OFFLINE

    DisposableEffect(context) {
        val workManager = WorkManager.getInstance(context)
        val liveData = workManager.getWorkInfosForUniqueWorkLiveData("agritrack_sync_work")
        val observer = Observer<List<WorkInfo>> { workInfos ->
            val workInfo = workInfos?.firstOrNull()
            if (workInfo != null) {
                syncState = when (workInfo.state) {
                    WorkInfo.State.RUNNING -> SyncState.SYNCING
                    else -> SyncState.SYNCED
                }
            }
        }
        liveData.observeForever(observer)
        onDispose {
            liveData.removeObserver(observer)
        }
    }
    return syncState
}

@Composable
fun SyncIndicatorHeader(
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val isConnected = rememberNetworkStatus()
    val syncState = rememberSyncState(isConnected)
    val scope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            when (syncState) {
                SyncState.OFFLINE -> {
                    Icon(imageVector = Icons.Default.CloudOff, contentDescription = "Offline", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Text(text = "Offline", fontSize = 11.sp, color = Color.Gray)
                }
                SyncState.SYNCING -> {
                    CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp)
                    Text(text = "Syncing...", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
                SyncState.SYNCED -> {
                    Icon(imageVector = Icons.Default.CloudDone, contentDescription = "All data synced", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                    Text(text = "All data synced", fontSize = 11.sp, color = Color(0xFF2E7D32))
                }
            }
        }

        Box {
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(36.dp)) {
                Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Menu", modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                DropdownMenuItem(
                    text = { Text("Sync now") },
                    onClick = {
                        showMenu = false
                        if (isConnected) {
                            SyncManager.requestSync(context)
                            scope.launch {
                                snackbarHostState.showSnackbar(FeedbackMessages.SYNC_STARTED)
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar(FeedbackMessages.SYNC_OFFLINE_NOTICE)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PendingSyncMarker() {
    Icon(
        imageVector = Icons.Default.Cloud,
        contentDescription = "Pending sync",
        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
        modifier = Modifier.size(14.dp)
    )
}
