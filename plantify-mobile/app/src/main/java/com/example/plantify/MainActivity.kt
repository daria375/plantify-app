package com.example.plantify

import androidx.compose.ui.draw.clip
import com.example.plantify.ui.theme.PlantifyGreenLight
import com.example.plantify.ui.theme.PlantifyGreenDark
import com.example.plantify.ui.theme.PlantifyBorder
import com.example.plantify.ui.theme.PlantifySurfaceVariant
import com.example.plantify.ui.theme.PlantifySurface
import com.example.plantify.ui.theme.PlantifyBackground
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.layout.ContentScale
import android.os.Bundle
import android.net.Uri
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.plantify.ui.theme.PlantifyTheme
import java.text.DateFormat
import java.util.Date
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import okhttp3.MediaType
import okhttp3.RequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

private enum class PlantifyTab(val title: String) {
    DIAGNOSTICS("Diagnostics"),
    HISTORY("History"),
    CATALOG("My Catalog")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlantifyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PlantifyHomeScreen()
                }
            }
        }
    }
}

@Composable
fun PlantifyHomeScreen() {
    var selectedTab by remember {
        mutableStateOf(PlantifyTab.DIAGNOSTICS)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {

        // Верхній заголовок
        Column(
            modifier = Modifier.padding(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Plantify",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Your little green space",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Основний контент
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                PlantifyTab.DIAGNOSTICS -> PlantDiagnosisScreen()
                PlantifyTab.HISTORY -> PlantDiagnosisHistoryScreen()
                PlantifyTab.CATALOG -> PlantCatalogScreen()
            }
        }

        // Нижня навігація
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                PlantifyTab.values().forEach { tab ->

                    val isSelected = selectedTab == tab

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedTab = tab
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            text = when (tab) {
                                PlantifyTab.DIAGNOSTICS -> "🌿"
                                PlantifyTab.HISTORY -> "📋"
                                PlantifyTab.CATALOG -> "🪴"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlantDiagnosisScreen() {
    val context = LocalContext.current
    val historyRepository = remember(context) { PlantDiagnosisHistoryRepository(context) }
    var plantNameText by remember { mutableStateOf("") }
    var symptomsText by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("The result will appear here after the diagnostics...") }
    var lastSubmittedPlantName by remember { mutableStateOf("") }
    var lastSubmittedSymptoms by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var selectedImagePath by remember { mutableStateOf<String?>(null) }
    var photoLoading by remember { mutableStateOf(false) }
    var photoResult by remember { mutableStateOf("") }
    val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                if (mime !in setOf("image/jpeg", "image/png", "image/webp")) {
                    selectedImagePath = null
                    photoResult = "Only JPEG, PNG, and WEBP photos are supported."
                    return@rememberLauncherForActivityResult
                }
                val ext = when (mime) { "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg" }
                val folder = File(context.filesDir, "diagnosis_photos").apply { mkdirs() }
                val localFile = File(folder, "${UUID.randomUUID()}.$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(localFile).use { output -> input.copyTo(output) }
                } ?: error("Could not open the selected photo.")
                if (localFile.length() > 5L * 1024 * 1024) {
                    localFile.delete()
                    selectedImagePath = null
                    photoResult = "Photo must be 5 MB or smaller."
                } else {
                    selectedImagePath = localFile.absolutePath
                    photoResult = "Photo selected."
                }
            } catch (e: Exception) {
                selectedImagePath = null
                photoResult = e.message ?: "Could not load the photo."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Вступний блок
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Plant health",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Tell us what's happening with your plant, and AI will help you understand the problem.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Форма текстової діагностики
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = PlantifyGreenLight
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Describe your plant",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Enter its name and describe the symptoms.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = plantNameText,
                    onValueChange = { plantNameText = it },
                    label = { Text("Plant name") },
                    placeholder = { Text("e.g. Monstera") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = PlantifyBorder,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = PlantifySurfaceVariant,
                        focusedContainerColor = PlantifySurfaceVariant
                    )
                )

                OutlinedTextField(
                    value = symptomsText,
                    onValueChange = { symptomsText = it },
                    label = { Text("Symptoms") },
                    placeholder = { Text("Describe yellow leaves, spots, wilting...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = MaterialTheme.shapes.large,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = PlantifyBorder,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = PlantifySurfaceVariant,
                        focusedContainerColor = PlantifySurfaceVariant
                    )
                )
            }
        }

        Button(
            onClick = {
                val cleanName = plantNameText.trim()
                val cleanSymptoms = symptomsText.trim()

                if (cleanName.length < 2 || cleanSymptoms.length < 3) {
                    resultText = "Enter a plant name (at least 2 characters) and symptoms (at least 3 characters)."
                } else {
                    try {
                        // Зберігаємо дані останнього запиту для відображення
                        lastSubmittedPlantName = cleanName
                        lastSubmittedSymptoms = cleanSymptoms

                        // Очищаємо поля вводу
                        plantNameText = ""
                        symptomsText = ""

                        // Зберігаємо запит в історії
                        val item = historyRepository.savePendingRequest(
                            cleanName,
                            cleanSymptoms
                        )

                        isLoading = true
                        resultText = "Request saved. Sending it to the AI service..."
                        sendSavedDiagnosis(context, historyRepository, item.id) { updated, message ->
                            isLoading = false
                            resultText = if (updated?.status == DiagnosisStatus.READY) {
                                formatDiagnosisResult(
                                    PlantDiagnosisResponse(
                                        status = "success",
                                        category = updated.category,
                                        severity = updated.severity,
                                        recommendations = updated.recommendations
                                    )
                                ) + "\n\nSaved to diagnosis history."
                            } else {
                                "${message}\n\nThe request remains in diagnosis history. You can retry it there."
                            }
                        }
                    } catch (exception: Exception) {
                        resultText = exception.message ?: "Could not save the request locally."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !isLoading,
            shape = MaterialTheme.shapes.large,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                if (isLoading) "Analyzing your plant..."
                else "Analyze plant",
                style = MaterialTheme.typography.titleMedium
            )
        }

        HorizontalDivider()

// Останній відправлений запит
        if (lastSubmittedPlantName.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = PlantifySurfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Last submitted request",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Plant",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(lastSubmittedPlantName)

                    Text(
                        text = "Symptoms",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(lastSubmittedSymptoms)
                }
            }
        }

// Результат діагностики
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = PlantifyGreenLight
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Diagnosis result",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = resultText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        OutlinedButton(
            onClick = {
                val cleanName = plantNameText.trim()
                val cleanSymptoms = symptomsText.trim()
                if (cleanName.length < 2 || cleanSymptoms.length < 3) {
                    resultText = "Enter a plant name (at least 2 characters) and symptoms (at least 3 characters)."
                } else {
                    try {
                        historyRepository.savePendingRequest(cleanName, cleanSymptoms)
                        resultText = "Request saved as Pending. Open Diagnosis History and tap Send when you are ready."
                    } catch (exception: Exception) {
                        resultText = exception.message ?: "Could not save the request locally."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isLoading,
            shape = MaterialTheme.shapes.large,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                PlantifyBorder
            ),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PlantifyGreenDark
            )
        ) {
            Text("Save for later")
        }

        Text(
            "Use ‘Save for later’ when you do not have internet or want to send the request later.",
            style = MaterialTheme.typography.bodySmall
        )
        HorizontalDivider()

        HorizontalDivider()
        Text("Photo diagnosis", style = MaterialTheme.typography.titleMedium)
        Text("Select a clear photo of the plant or affected leaves. Plant name is optional.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(
            onClick = {
                photoPicker.launch("image/*")
            },
            enabled = !isLoading && !photoLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.large,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                PlantifyBorder
            ),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PlantifyGreenDark
            )
        ) {
            Text(
                if (selectedImagePath == null) "Choose photo"
                else "Choose another photo",
                style = MaterialTheme.typography.titleSmall
            )
        }
        selectedImagePath?.let { path ->
            val bitmap = remember(path) { BitmapFactory.decodeFile(path) }
            bitmap?.let {
                Image(it.asImageBitmap(), "Selected plant photo", modifier = Modifier.fillMaxWidth().height(220.dp))
            }
        }
        Button(
            onClick = {
                val path = selectedImagePath
                if (path == null || !File(path).exists()) {
                    photoResult = "Choose a photo first."
                } else {
                    try {
                        val saved = historyRepository.savePendingImageRequest(plantNameText, path)
                        photoLoading = true
                        photoResult = "Sending photo for analysis..."
                        sendSavedDiagnosis(context, historyRepository, saved.id) { updated, message ->
                            photoLoading = false
                            photoResult = if (updated?.status == DiagnosisStatus.READY) {
                                formatDiagnosisResult(PlantDiagnosisResponse(
                                    status = "success",
                                    category = updated.category,
                                    severity = updated.severity,
                                    recommendations = updated.recommendations,
                                    needs_better_image = updated.needsBetterImage
                                )) + "\n\nSaved to history."
                            } else "$message\n\nYou can retry this photo request from History."
                        }
                    } catch (e: Exception) {
                        photoResult = e.message ?: "Could not save photo request."
                    }
                }
            },
            enabled = selectedImagePath != null && !isLoading && !photoLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) { Text(if (photoLoading) "Analyzing..." else "Analyze photo") }
        if (photoResult.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = PlantifyGreenLight
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Photo diagnosis result",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = photoResult,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

private fun sendSavedDiagnosis(
    context: android.content.Context,
    repository: PlantDiagnosisHistoryRepository,
    itemId: String,
    onStarted: () -> Unit = {},
    onFinished: (PlantDiagnosisHistoryItem?, String) -> Unit
) {
    val sendingItem = try {
        repository.markSending(itemId)
    } catch (exception: Exception) {
        onFinished(null, exception.message ?: "Could not update the request status.")
        return
    }

    // A null result means the item is missing, already sending, or already completed.
    if (sendingItem == null) {
        onFinished(repository.getById(itemId), "This request is already being sent or has already completed.")
        return
    }

    onStarted()
    val request = PlantDiagnosisRequest(
        plant_name = sendingItem.plantName,
        symptoms = sendingItem.symptoms
    )

    try {
        val api = PlantApiService.create()
        val imagePath = sendingItem.imageFilePath
        val call: Call<PlantDiagnosisResponse> = if (!imagePath.isNullOrBlank()) {
            val imageFile = File(imagePath)
            if (!imageFile.exists()) {
                repository.markError(itemId, "The saved photo is no longer available on this device. Choose a new photo.")
                onFinished(repository.getById(itemId), "The saved photo is missing. You cannot retry this image request.")
                return
            }
            val mime = when (imageFile.extension.lowercase()) {
                "png" -> "image/png"
                "webp" -> "image/webp"
                else -> "image/jpeg"
            }
            val imagePart = MultipartBody.Part.createFormData(
                "image", imageFile.name, imageFile.asRequestBody(mime.toMediaTypeOrNull())
            )
            api.diagnosePlantImage(imagePart, sendingItem.plantName.toRequestBody("text/plain".toMediaTypeOrNull()))
        } else {
            api.diagnosePlant(request)
        }
        call.enqueue(object : Callback<PlantDiagnosisResponse> {
            override fun onResponse(
                call: Call<PlantDiagnosisResponse>,
                response: Response<PlantDiagnosisResponse>
            ) {
                val data = response.body()
                val completeSuccess = response.isSuccessful &&
                        data != null &&
                        data.status.equals("success", ignoreCase = true) &&
                        data.category.isNotBlank() &&
                        data.severity.isNotBlank() &&
                        data.recommendations.isNotEmpty() &&
                        data.recommendations.all { it.isNotBlank() }

                try {
                    if (completeSuccess && data != null) {
                        val ready = repository.markReady(itemId, data)
                        onFinished(ready, "Diagnosis completed.")
                    } else {
                        val errorMessage = when {
                            !response.isSuccessful -> when (response.code()) {
                                400 -> "The entered data is invalid. Edit the request or try again."
                                422 -> "Check the plant name and symptom description."
                                502 -> "The AI service returned an invalid response. You can retry."
                                503 -> "The AI service is temporarily unavailable. You can retry later."
                                else -> "Server error: ${response.code()}. You can retry."
                            }
                            else -> "The server returned an incomplete diagnosis. You can retry."
                        }
                        repository.markError(itemId, errorMessage)
                        onFinished(repository.getById(itemId), errorMessage)
                    }
                } catch (exception: Exception) {
                    val message = exception.message ?: "Could not update the saved diagnosis."
                    try { repository.markError(itemId, message) } catch (_: Exception) { }
                    onFinished(repository.getById(itemId), message)
                }
            }

            override fun onFailure(call: Call<PlantDiagnosisResponse>, t: Throwable) {
                val message = "Network error: ${t.localizedMessage ?: "cannot reach the backend"}. You can retry when the connection is available."
                try {
                    repository.markError(itemId, message)
                } catch (exception: Exception) {
                    onFinished(repository.getById(itemId), exception.message ?: message)
                    return
                }
                onFinished(repository.getById(itemId), message)
            }
        })
    } catch (exception: Exception) {
        val message = exception.message ?: "Could not start the request. You can retry."
        try { repository.markError(itemId, message) } catch (_: Exception) { }
        onFinished(repository.getById(itemId), message)
    }
}

private fun formatDiagnosisResult(data: PlantDiagnosisResponse): String {
    val recommendationsText = data.recommendations.joinToString(separator = "\n") { "• $it" }
    val imageNotice = if (data.needs_better_image) "\n\nA clearer photo is needed for a reliable visual assessment." else ""
    return "Category: ${data.category}\nSeverity: ${data.severity}$imageNotice\n\nRecommendations:\n$recommendationsText"
}


private fun statusLabel(status: String): String = when (status) {
    DiagnosisStatus.PENDING -> "Pending"
    DiagnosisStatus.SENDING -> "Sending"
    DiagnosisStatus.READY -> "Ready"
    DiagnosisStatus.ERROR -> "Error - you can retry"
    else -> status
}

@Composable
fun PlantDiagnosisHistoryScreen() {
    val context = LocalContext.current
    val repository = remember(context) { PlantDiagnosisHistoryRepository(context) }
    val history = remember { mutableStateListOf<PlantDiagnosisHistoryItem>() }
    val sendingIds = remember { mutableStateListOf<String>() }
    var isLoaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<PlantDiagnosisHistoryItem?>(null) }
    var itemToDelete by remember { mutableStateOf<PlantDiagnosisHistoryItem?>(null) }
    var showClearConfirmation by remember { mutableStateOf(false) }

    fun reloadHistory() {
        try {
            val items = repository.getAll()
            history.clear()
            history.addAll(items)
            selectedItem = selectedItem?.let { selected -> items.firstOrNull { it.id == selected.id } }
            message = ""
        } catch (exception: Exception) {
            message = exception.message ?: "Could not load diagnosis history."
        } finally {
            isLoaded = true
        }
    }

    fun sendItem(id: String) {
        if (id in sendingIds) return
        sendingIds.add(id)
        reloadHistory()
        sendSavedDiagnosis(context, repository, id, onStarted = { reloadHistory() }) { _, resultMessage ->
            sendingIds.remove(id)
            message = resultMessage
            reloadHistory()
        }
    }

    LaunchedEffect(repository) { reloadHistory() }

    if (itemToDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Delete request?") },
            text = { Text("This request and its saved result will be removed from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    val target = itemToDelete
                    if (target != null) {
                        try {
                            repository.delete(target.id)
                            if (selectedItem?.id == target.id) selectedItem = null
                            reloadHistory()
                            message = "History item deleted."
                        } catch (exception: Exception) {
                            message = exception.message ?: "Could not delete this item."
                        }
                    }
                    itemToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) { Text("Cancel") }
            }
        )
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text("Clear diagnosis history?") },
            text = { Text("All saved requests and results will be permanently removed from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        repository.clear()
                        history.clear()
                        selectedItem = null
                        message = "Diagnosis history cleared."
                    } catch (exception: Exception) {
                        message = exception.message ?: "Could not clear history."
                    }
                    showClearConfirmation = false
                }) { Text("Clear all") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Diagnosis History", style = MaterialTheme.typography.titleLarge)

        if (message.isNotBlank()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (selectedItem != null) {
            val item = selectedItem!!

            Text(
                text = "Request details",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = PlantifySurfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Date",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = formatTimestamp(item.createdAt),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    HorizontalDivider(color = PlantifyBorder)

                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = statusLabel(item.status),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = PlantifySurface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Plant information",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = item.plantName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider(color = PlantifyBorder)

                    Text(
                        text = if (item.imageFilePath != null) "Photo analysis" else "Symptoms",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (item.imageFilePath != null) {
                        val imagePath = item.imageFilePath
                        val imageBitmap = remember(imagePath) {
                            BitmapFactory.decodeFile(imagePath)
                        }

                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap.asImageBitmap(),
                                contentDescription = "Saved photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }
                    } else {
                        Text(
                            text = item.symptoms,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (item.status == DiagnosisStatus.READY) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = PlantifyGreenLight
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Diagnosis result",
                            style = MaterialTheme.typography.titleMedium,
                            color = PlantifyGreenDark
                        )

                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (item.needsBetterImage) {
                            Text(
                                text = "The AI indicates that a clearer photo is needed.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        HorizontalDivider(color = PlantifyBorder)

                        Text(
                            text = "Severity",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = item.severity,
                            style = MaterialTheme.typography.titleMedium,
                            color = PlantifyGreenDark
                        )

                        HorizontalDivider(color = PlantifyBorder)

                        Text(
                            text = "Recommendations",
                            style = MaterialTheme.typography.titleMedium,
                            color = PlantifyGreenDark
                        )

                        item.recommendations.forEach { recommendation ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "•",
                                    color = PlantifyGreenDark
                                )
                                Text(
                                    text = recommendation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            } else {
                Text(item.errorMessage ?: when (item.status) {
                    DiagnosisStatus.PENDING -> "This request is saved locally and has not been sent yet."
                    DiagnosisStatus.SENDING -> "The request is currently being processed."
                    else -> "The request was not completed. You can try sending it again."
                })
            }

            if (item.status == DiagnosisStatus.PENDING || item.status == DiagnosisStatus.ERROR) {
                Button(
                    onClick = { sendItem(item.id) },
                    enabled = item.id !in sendingIds,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        if (item.id in sendingIds) "Sending..." else "Send / Retry",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            OutlinedButton(
                onClick = { selectedItem = null },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = PlantifySurface,
                    contentColor = PlantifyGreenDark
                )
            ) {
                Text(
                    "Back to history",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            OutlinedButton(
                onClick = { itemToDelete = item },
                enabled = item.id !in sendingIds,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = PlantifySurface,
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    "Delete this item",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        } else {
            if (!isLoaded) {
                Text("Loading diagnosis history...")
            } else if (history.isEmpty()) {
                Text("Your diagnosis history is empty. Run a diagnosis or save a request for later.")
            } else {
                Text(
                    "Saved requests and diagnoses (${history.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(
                    onClick = { showClearConfirmation = true },
                    enabled = sendingIds.isEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Clear all history") }

                history.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedItem = item },
                        shape = MaterialTheme.shapes.large,
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = PlantifySurfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(item.plantName, style = MaterialTheme.typography.titleMedium)
                            Text("Status: ${statusLabel(item.status)}")
                            if (item.status == DiagnosisStatus.READY) {
                                Text("${item.category} • ${item.severity}")
                            } else {
                                Text(
                                    item.errorMessage ?: item.symptoms,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Text(
                                if (item.imageFilePath != null) "Photo-based request" else "Symptoms: ${item.symptoms}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                formatTimestamp(item.createdAt),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (item.status == DiagnosisStatus.PENDING || item.status == DiagnosisStatus.ERROR) {
                                    Button(
                                        onClick = { sendItem(item.id) },
                                        enabled = item.id !in sendingIds,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = MaterialTheme.shapes.large,
                                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Text(if (item.id in sendingIds) "Sending..." else "Send / Retry")
                                    }
                                }

                                OutlinedButton(
                                    onClick = { itemToDelete = item },
                                    enabled = item.id !in sendingIds,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

private fun formatTimestamp(timestamp: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(timestamp))

@Composable
fun PlantCatalogScreen() {
    val context = LocalContext.current

    val repository = remember(context) {
        PlantCatalogRepository(context)
    }

    val plants = remember {
        mutableStateListOf<PlantCatalogItem>()
    }

    var plantName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var editingPlantId by remember { mutableStateOf<String?>(null) }

    var selectedPlant by remember {
        mutableStateOf<PlantCatalogItem?>(null)
    }

    // Шлях до фото, яке зараз вибране у формі.
    var selectedPhotoPath by remember { mutableStateOf<String?>(null) }

    // Фото, яке було у рослини до початку редагування.
    // Потрібне, щоб видалити старий файл після успішної заміни.
    var originalPhotoPath by remember { mutableStateOf<String?>(null) }

    var message by remember {
        mutableStateOf("Your plants are saved on this device.")
    }

    var isLoaded by remember { mutableStateOf(false) }

    // Вибір фотографії з галереї.
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        if (uri != null) {
            var newFile: File? = null

            try {
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"

                if (mime !in setOf("image/jpeg", "image/png", "image/webp")) {
                    message = "Only JPEG, PNG, and WEBP photos are supported."
                    return@rememberLauncherForActivityResult
                }

                val extension = when (mime) {
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    else -> "jpg"
                }

                val folder = File(context.filesDir, "catalog_photos")
                if (!folder.exists() && !folder.mkdirs()) {
                    error("Could not create the catalog photo folder.")
                }

                newFile = File(
                    folder,
                    "plant_${UUID.randomUUID()}.$extension"
                )

                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(newFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Could not open the selected photo.")

                if (newFile.length() > 5L * 1024 * 1024) {
                    newFile.delete()
                    message = "Photo must be 5 MB or smaller."
                } else {
                    // Якщо раніше у формі вже було вибране нове фото,
                    // видаляємо його копію, щоб не залишати зайвих файлів.
                    val previousSelected = selectedPhotoPath

                    if (
                        previousSelected != null &&
                        previousSelected != originalPhotoPath
                    ) {
                        File(previousSelected).delete()
                    }

                    selectedPhotoPath = newFile.absolutePath
                    message = "Photo selected."
                }
            } catch (exception: Exception) {
                newFile?.delete()
                message = exception.message ?: "Could not load the photo."
            }
        }
    }

    fun clearForm() {
        // Видаляємо тимчасове нове фото, якщо воно ще не збережене.
        val selected = selectedPhotoPath

        if (selected != null && selected != originalPhotoPath) {
            File(selected).delete()
        }

        plantName = ""
        note = ""
        editingPlantId = null
        selectedPhotoPath = null
        originalPhotoPath = null
    }

    LaunchedEffect(repository) {
        try {
            plants.clear()
            plants.addAll(repository.loadPlants())
            message = "Your plants are saved on this device."
        } catch (exception: Exception) {
            message = exception.message
                ?: "Could not load the catalog. Your saved data may be unavailable."
        } finally {
            isLoaded = true
        }
    }

    if (selectedPlant == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Text(
            text = "My Plant Catalog",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Your personal collection of plants",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = plantName,
            onValueChange = { plantName = it },
            label = { Text("Plant name") },
            placeholder = { Text("e.g. Monstera") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = PlantifyBorder,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedContainerColor = PlantifyBackground,
                focusedContainerColor = PlantifyBackground
            )
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)") },
            placeholder = { Text("Add some details about your plant...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            shape = MaterialTheme.shapes.large,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = PlantifyBorder,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedContainerColor = PlantifyBackground,
                focusedContainerColor = PlantifyBackground
            )
        )

        // Кнопка вибору фото.
        OutlinedButton(
            onClick = { photoPicker.launch("image/*") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.large,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                PlantifyBorder
            ),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                containerColor = PlantifySurface,
                contentColor = PlantifyGreenDark
            )
        ) {
            Text(
                if (selectedPhotoPath == null) "Choose photo"
                else "Choose another photo",
                style = MaterialTheme.typography.titleSmall
            )
        }

        // Попередній перегляд вибраного фото.
        selectedPhotoPath?.let { path ->
            val bitmap = remember(path) {
                BitmapFactory.decodeFile(path)
            }

            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Selected plant photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text("Could not display the selected photo.")
            }

            OutlinedButton(
                onClick = {
                    if (path != originalPhotoPath) {
                        File(path).delete()
                    }
                    selectedPhotoPath = null
                    message = "Photo removed from the form."
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = isLoaded,
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = PlantifySurface,
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    "Remove photo",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        Button(
            onClick = {
                if (plantName.isBlank()) {
                    message = "Please enter a plant name."
                } else {
                    try {
                        val currentEditingId = editingPlantId
                        val oldPhotoPath = originalPhotoPath

                        val updatedPlants =
                            if (currentEditingId == null) {
                                repository.addPlant(
                                    name = plantName,
                                    note = note,
                                    photoPath = selectedPhotoPath
                                )
                            } else {
                                repository.updatePlant(
                                    id = currentEditingId,
                                    name = plantName,
                                    note = note,
                                    photoPath = selectedPhotoPath
                                )
                            }

                        // Після успішного збереження видаляємо старе фото,
                        // якщо користувач його замінив або прибрав.
                        if (
                            oldPhotoPath != null &&
                            oldPhotoPath != selectedPhotoPath
                        ) {
                            File(oldPhotoPath).delete()
                        }

                        plants.clear()
                        plants.addAll(updatedPlants)

                        plantName = ""
                        note = ""
                        editingPlantId = null
                        selectedPhotoPath = null
                        originalPhotoPath = null

                        message = if (currentEditingId == null) {
                            "Plant added to your catalog."
                        } else {
                            "Plant changes saved."
                        }
                    } catch (exception: Exception) {
                        message = exception.message
                            ?: "Could not save this plant."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = isLoaded,
            shape = MaterialTheme.shapes.large,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                if (editingPlantId == null) "Add plant"
                else "Save changes",
                style = MaterialTheme.typography.titleSmall
            )
        }

        if (editingPlantId != null) {
            OutlinedButton(
                onClick = {
                    clearForm()
                    message = "Editing cancelled."
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = isLoaded,
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = PlantifySurface,
                    contentColor = PlantifyGreenDark
                )
            ) {
                Text(
                    "Cancel editing",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = if (
                message.startsWith("Could not") ||
                message.startsWith("Please") ||
                message.startsWith("The saved")
            ) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )

        HorizontalDivider(
            color = PlantifyBorder,
            thickness = 1.dp
        )

        if (!isLoaded) {
            Text("Loading your catalog...")
        } else if (plants.isEmpty()) {
            Text("Your catalog is empty. Add your first plant above.")
        } else {
            Text(
                "Saved plants (${plants.size})",
                style = MaterialTheme.typography.titleMedium
            )

            plants.forEach { plant ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedPlant = plant
                        },
                    shape = MaterialTheme.shapes.large,
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = PlantifySurface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        PlantifyBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Фото збереженої рослини.
                        plant.photoPath?.let { path ->
                            val bitmap = remember(path) {
                                if (File(path).exists()) {
                                    BitmapFactory.decodeFile(path)
                                } else {
                                    null
                                }
                            }

                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "${plant.name} photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(MaterialTheme.shapes.large),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Text(
                            text = plant.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        plant.note
                            ?.takeIf { it.isNotBlank() }
                            ?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Spacer(modifier = Modifier.weight(1f))

                            OutlinedButton(
                                onClick = {
                                    // Якщо у формі було інше тимчасове фото,
                                    // видаляємо його перед переходом до редагування.
                                    val previousSelected = selectedPhotoPath

                                    if (
                                        previousSelected != null &&
                                        previousSelected != originalPhotoPath
                                    ) {
                                        File(previousSelected).delete()
                                    }

                                    plantName = plant.name
                                    note = plant.note.orEmpty()
                                    editingPlantId = plant.id
                                    selectedPhotoPath = plant.photoPath
                                    originalPhotoPath = plant.photoPath
                                    message = "Editing ${plant.name}."
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.large,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    PlantifyBorder
                                ),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    containerColor = PlantifySurface,
                                    contentColor = PlantifyGreenDark
                                )
                            ) {
                                Text(
                                    "Edit",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    try {
                                        val updatedPlants =
                                            repository.deletePlant(plant.id)

                                        // Видаляємо файл фото цієї рослини.
                                        plant.photoPath?.let { path ->
                                            File(path).delete()
                                        }

                                        plants.clear()
                                        plants.addAll(updatedPlants)

                                        if (editingPlantId == plant.id) {
                                            clearForm()
                                        }

                                        message = "Plant deleted."
                                        selectedPlant = null
                                    } catch (exception: Exception) {
                                        message = exception.message
                                            ?: "Could not delete this plant."
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.large,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    PlantifyBorder
                                ),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    containerColor = PlantifySurface,
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text(
                                    "Delete",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                }
            }
        }

            Spacer(modifier = Modifier.height(8.dp))
        }
    } else {
        val plant = selectedPlant!!

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            plant.photoPath?.let { path ->
                val bitmap = remember(path) {
                    if (File(path).exists()) {
                        BitmapFactory.decodeFile(path)
                    } else {
                        null
                    }
                }

                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "${plant.name} photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(MaterialTheme.shapes.large),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Text(
                text = "Plant Details",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = plant.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = plant.note?.takeIf { it.isNotBlank() }
                    ?: "No notes added for this plant yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedButton(
                onClick = {
                    plantName = plant.name
                    note = plant.note ?: ""
                    editingPlantId = plant.id
                    selectedPhotoPath = plant.photoPath
                    originalPhotoPath = plant.photoPath
                    selectedPlant = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = PlantifySurface,
                    contentColor = PlantifyGreenDark
                )
            ) {
                Text(
                    "Edit plant",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            OutlinedButton(
                onClick = {
                    try {
                        val updatedPlants = repository.deletePlant(plant.id)

                        plant.photoPath?.let { path ->
                            File(path).delete()
                        }

                        plants.clear()
                        plants.addAll(updatedPlants)

                        message = "Plant deleted."
                        selectedPlant = null
                    } catch (exception: Exception) {
                        message = exception.message
                            ?: "Could not delete this plant."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = PlantifySurface,
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    "Delete plant",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            OutlinedButton(
                onClick = {
                    selectedPlant = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    PlantifyBorder
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = PlantifySurface,
                    contentColor = PlantifyGreenDark
                )
            ) {
                Text(
                    "Back to catalog",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}