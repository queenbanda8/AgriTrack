package com.example.myapplication.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.sync.SyncManager
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.AppScreen
import com.example.myapplication.ui.MainTab
import com.example.myapplication.ui.components.isNetworkConnected
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: AgriTrackViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToHelp: () -> Unit
) {
    val profile = viewModel.profile
    val context = LocalContext.current
    val authRepo = remember { AuthRepository() }
    val scope = rememberCoroutineScope()
    var showPhotoDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        val originalBitmap = BitmapFactory.decodeStream(inputStream)
                        inputStream.close()

                        // Compress and scale to max 512 px on longest side, JPEG quality 80
                        val width = originalBitmap.width
                        val height = originalBitmap.height
                        val maxDim = 512
                        val scale = if (width > height) maxDim.toFloat() / width else maxDim.toFloat() / height
                        val targetWidth = (width * scale).toInt().coerceAtLeast(1)
                        val targetHeight = (height * scale).toInt().coerceAtLeast(1)
                        val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

                        val file = File(context.filesDir, "profile_${System.currentTimeMillis()}.jpg")
                        val outputStream = FileOutputStream(file)
                        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                        outputStream.flush()
                        outputStream.close()

                        val localPath = file.absolutePath
                        val updatedProfile = profile.copy(profilePicturePath = localPath)
                        viewModel.profile = updatedProfile

                        viewModel.showMessage("Profile picture updated successfully")

                        // Upload to Firebase Storage if online
                        if (isNetworkConnected(context)) {
                            try {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid
                                if (uid != null) {
                                    val storageRef = FirebaseStorage.getInstance().reference.child("users/$uid/profile.jpg")
                                    storageRef.putFile(uri).await()
                                    val downloadUrl = storageRef.downloadUrl.await().toString()
                                    FirebaseFirestore.getInstance().collection("users").document(uid).update("profilePictureUrl", downloadUrl).await()
                                }
                            } catch (e: Exception) {
                                // Keep local picture, retry later, do not show error to user
                            }
                        }
                    }
                } catch (e: Exception) {
                    viewModel.showMessage("Could not update profile picture. Please try again.")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Circular avatar / Initials / Picture
                    val bitmap = remember(profile.profilePicturePath) {
                        if (!profile.profilePicturePath.isNullOrBlank() && File(profile.profilePicturePath).exists()) {
                            BitmapFactory.decodeFile(profile.profilePicturePath)
                        } else {
                            null
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { showPhotoDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            val initials = profile.name.split(" ")
                                .mapNotNull { it.firstOrNull()?.uppercase() }
                                .take(2)
                                .joinToString("")
                            Text(
                                text = if (initials.isNotEmpty()) initials else "FB",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = profile.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = profile.phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Badge { Text(text = "${viewModel.seasons.size} Farming Seasons Recorded") }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuButton(
                title = "Settings",
                subtitle = "Notifications, language, units",
                icon = Icons.Default.Settings,
                onClick = onNavigateToSettings
            )
            ProfileMenuButton(
                title = "Help & Guides",
                subtitle = "How to record expenses, sales & profit",
                icon = Icons.Default.Help,
                onClick = onNavigateToHelp
            )
            ProfileMenuButton(
                title = "Logout",
                subtitle = "Sign out of your account",
                icon = Icons.Default.Logout,
                onClick = {
                    scope.launch {
                        authRepo.logout()
                        SyncManager.stopSyncAndClearData(context)
                        SyncManager.clearLocalDatabase(context)
                        viewModel.currentTab = MainTab.HOME
                        viewModel.currentScreen = AppScreen.WELCOME
                    }
                }
            )
        }

        if (showPhotoDialog) {
            AlertDialog(
                onDismissRequest = { showPhotoDialog = false },
                title = { Text("Profile Picture") },
                text = { Text("Choose a photo from your gallery or remove the existing photo.") },
                confirmButton = {
                    Button(onClick = {
                        showPhotoDialog = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }) {
                        Text("Choose photo")
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!profile.profilePicturePath.isNullOrBlank()) {
                            TextButton(onClick = {
                                showPhotoDialog = false
                                viewModel.profile = profile.copy(profilePicturePath = null, profilePictureUrl = null)
                                viewModel.showMessage("Profile picture removed successfully")
                            }) {
                                Text("Remove photo", color = MaterialTheme.colorScheme.error)
                            }
                        }
                        TextButton(onClick = { showPhotoDialog = false }) {
                            Text("Cancel")
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
