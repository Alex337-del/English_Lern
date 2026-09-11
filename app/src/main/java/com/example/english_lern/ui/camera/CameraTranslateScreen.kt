package com.example.english_lern.ui.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.english_lern.data.SelectedStudyWord
import com.example.english_lern.domain.CaptureViewfinder
import com.example.english_lern.ui.theme.English_LernTheme
import com.example.english_lern.viewModels.CameraTranslateEvent
import com.example.english_lern.viewModels.CameraTranslateUiState
import com.example.english_lern.viewModels.CameraTranslateViewModel
import com.example.english_lern.viewModels.TranslatorStatus

@Composable
fun CameraTranslateScreen(
    viewModel: CameraTranslateViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CameraTranslateEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        CameraTranslateContent(
            uiState = uiState,
            onCapture = viewModel::recognizeSnapshot,
            onBeginCapture = viewModel::beginCapture,
            onAbortCapture = viewModel::abortCapture,
            onCaptureUnavailable = viewModel::onCaptureUnavailable,
            onRetake = viewModel::retake,
            onWordTapped = viewModel::onWordTapped,
            onRemoveSelected = viewModel::removeSelected,
            onClearSelection = viewModel::clearSelection,
            onAddSelected = viewModel::addSelected,
            onRetryTranslator = viewModel::retryTranslator,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun CameraTranslateContent(
    uiState: CameraTranslateUiState,
    onCapture: (Bitmap, Int, Int) -> Unit,
    onBeginCapture: () -> Unit,
    onAbortCapture: () -> Unit,
    onCaptureUnavailable: () -> Unit,
    onRetake: () -> Unit,
    onWordTapped: (Int) -> Unit,
    onRemoveSelected: (String) -> Unit,
    onClearSelection: () -> Unit,
    onAddSelected: () -> Unit,
    onRetryTranslator: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var cameraController by remember { mutableStateOf<LifecycleCameraController?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }
    val mainExecutor = remember { ContextCompat.getMainExecutor(context) }

    LaunchedEffect(lifecycleState) {
        if (lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
            permissionGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!permissionGranted) {
        CameraPermissionPane(
            onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onOpenSettings = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null),
                    ),
                )
            },
            modifier = modifier.fillMaxSize(),
        )
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val snapshot = uiState.snapshot
        val viewfinderWidth = maxWidth * (CaptureViewfinder.RIGHT - CaptureViewfinder.LEFT)
        val viewfinderHeight = maxHeight * (CaptureViewfinder.BOTTOM - CaptureViewfinder.TOP)
        val viewfinderOffsetX = maxWidth * CaptureViewfinder.LEFT
        val viewfinderOffsetY = maxHeight * CaptureViewfinder.TOP

        if (snapshot != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF111111)),
            )
            Box(
                modifier = Modifier
                    .offset(x = viewfinderOffsetX, y = viewfinderOffsetY)
                    .size(viewfinderWidth, viewfinderHeight)
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                Image(
                    bitmap = snapshot.asImageBitmap(),
                    contentDescription = "Снимок текста",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )
                CameraWordOverlay(
                    words = uiState.words,
                    selectedIds = uiState.selected.map { it.boxId }.toSet(),
                    capturedBox = uiState.textBox,
                    imageAspect = uiState.imageAspect,
                    enabled = true,
                    onWordTapped = onWordTapped,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            CameraPreview(
                torchEnabled = torchEnabled,
                onControllerReady = { cameraController = it },
                onPreviewViewReady = { previewView = it },
                modifier = Modifier.fillMaxSize(),
            )
            CaptureViewfinderOverlay(modifier = Modifier.fillMaxSize())
        }
        Text(
            text = when {
                uiState.isRecognizing -> "Распознаю текст в рамке…"
                snapshot != null -> "Зелёный квадрат — захваченный текст. Нажмите слово, чтобы добавить его."
                else -> "Держите слово целиком в белой рамке — по центру, крупно"
            },
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0x99000000))
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )
        if (uiState.isRecognizing) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp),
            )
        }
        TranslationPanel(
            uiState = uiState,
            torchEnabled = torchEnabled && snapshot == null,
            onToggleTorch = { torchEnabled = !torchEnabled },
            onCaptureClick = capture@{
                if (uiState.isRecognizing) {
                    return@capture
                }
                if (snapshot != null) {
                    onRetake()
                } else {
                    val preview = previewView
                    val controller = cameraController
                    if (preview == null || preview.width <= 0 || preview.height <= 0 || controller == null) {
                        onCaptureUnavailable()
                    } else {
                        onBeginCapture()
                        captureStillImage(
                            controller = controller,
                            previewView = preview,
                            executor = mainExecutor,
                            onSuccess = { bitmap ->
                                onCapture(bitmap, preview.width, preview.height)
                            },
                            onError = {
                                val fallback = preview.bitmap
                                if (fallback != null) {
                                    onCapture(fallback, preview.width, preview.height)
                                } else {
                                    onAbortCapture()
                                    onCaptureUnavailable()
                                }
                            },
                        )
                    }
                }
            },
            onRemoveSelected = onRemoveSelected,
            onClearSelection = onClearSelection,
            onAddSelected = onAddSelected,
            onRetryTranslator = onRetryTranslator,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
        )
    }
}

@Composable
private fun CameraPermissionPane(
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "📷", fontSize = 42.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Нужна камера",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Чтобы распознать английский текст и перевести его, разрешите доступ к камере.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onRequest, shape = RoundedCornerShape(16.dp)) {
            Text("Разрешить камеру")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onOpenSettings, shape = RoundedCornerShape(16.dp)) {
            Text("Открыть настройки")
        }
    }
}

@Composable
private fun TranslationPanel(
    uiState: CameraTranslateUiState,
    torchEnabled: Boolean,
    onToggleTorch: () -> Unit,
    onCaptureClick: () -> Unit,
    onRemoveSelected: (String) -> Unit,
    onClearSelection: () -> Unit,
    onAddSelected: () -> Unit,
    onRetryTranslator: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!uiState.hasSnapshot) {
                Text(
                    text = "Поместите слово в рамку по центру, крупно. Переведётся то, что ближе к середине окна.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (uiState.translatorStatus == TranslatorStatus.Loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        text = "Скачиваем переводчик EN→RU. Снимок можно сделать уже сейчас.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (uiState.translatorStatus == TranslatorStatus.Unavailable) {
                    Text(
                        text = "Переводчик недоступен. Нужен интернет для первой загрузки модели.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = onRetryTranslator, shape = RoundedCornerShape(14.dp)) {
                        Text("Повторить")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onToggleTorch) {
                        Icon(
                            imageVector = if (torchEnabled) {
                                Icons.Default.FlashlightOn
                            } else {
                                Icons.Default.FlashlightOff
                            },
                            contentDescription = if (torchEnabled) "Выключить фонарик" else "Включить фонарик",
                        )
                    }
                    Button(
                        onClick = onCaptureClick,
                        enabled = !uiState.isRecognizing,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Text("  Снять текст")
                    }
                }
            } else {
                if (uiState.translatorStatus == TranslatorStatus.Loading) {
                    Text("Готовим переводчик…", style = MaterialTheme.typography.labelLarge)
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (uiState.translatorStatus == TranslatorStatus.Unavailable) {
                    Text(
                        text = "Переводчик недоступен. Нужен интернет для первой загрузки модели.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = onRetryTranslator, shape = RoundedCornerShape(14.dp)) {
                        Text("Повторить")
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = uiState.recognizedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (uiState.isTranslatingFullText) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Text(
                        text = uiState.translatedText.ifBlank {
                            when {
                                uiState.translatorStatus == TranslatorStatus.Loading ||
                                    uiState.isTranslatingFullText -> "Переводим…"
                                uiState.translatorStatus == TranslatorStatus.Unavailable ->
                                    "Сначала загрузите переводчик"
                                else -> "Не удалось перевести снимок"
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val focused = uiState.selected.lastOrNull()
                    if (focused != null) {
                        Text(
                            text = "${focused.english} — " + when {
                                focused.alreadyInDictionary -> "уже в словаре"
                                focused.isTranslating -> "перевод…"
                                focused.translation.isBlank() -> "нет перевода"
                                else -> focused.translation
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onCaptureClick,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Новый снимок")
                }
            }
            if (uiState.selected.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    uiState.selected.forEach { word ->
                        SelectedWordChip(
                            word = word,
                            onRemove = { onRemoveSelected(word.selectionKey) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onClearSelection,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Сбросить")
                    }
                    val canAdd = uiState.selected.any {
                        !it.alreadyInDictionary && it.translation.isNotBlank()
                    }
                    Button(
                        onClick = onAddSelected,
                        enabled = canAdd,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                        ),
                        modifier = Modifier.weight(1.4f),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("  В словарь")
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedWordChip(
    word: SelectedStudyWord,
    onRemove: () -> Unit,
) {
    FilterChip(
        selected = !word.alreadyInDictionary,
        onClick = onRemove,
        label = {
            Column {
                Text(word.english, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = when {
                        word.alreadyInDictionary -> "уже в словаре"
                        word.isTranslating -> "перевод…"
                        word.translation.isBlank() -> "нет перевода"
                        else -> word.translation
                    },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Убрать ${word.english}",
                modifier = Modifier.size(16.dp),
            )
        },
        shape = RoundedCornerShape(16.dp),
    )
}

@Preview(showBackground = true)
@Composable
private fun CameraPermissionPreview() {
    English_LernTheme {
        CameraPermissionPane(onRequest = {}, onOpenSettings = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TranslationPanelPreview() {
    English_LernTheme {
        TranslationPanel(
            uiState = CameraTranslateUiState(
                translatorStatus = TranslatorStatus.Ready,
                selected = listOf(
                    SelectedStudyWord(
                        boxId = 0,
                        english = "cat",
                        selectionKey = "cat",
                        translation = "кот",
                    ),
                    SelectedStudyWord(
                        boxId = 1,
                        english = "mat",
                        selectionKey = "mat",
                        alreadyInDictionary = true,
                    ),
                ),
            ),
            onCaptureClick = {},
            torchEnabled = false,
            onToggleTorch = {},
            onRemoveSelected = {},
            onClearSelection = {},
            onAddSelected = {},
            onRetryTranslator = {},
        )
    }
}
