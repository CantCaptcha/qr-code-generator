package com.qrcodegenerator

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.EnumMap
import java.util.Locale

enum class QRCodeType {
    URL,
    TEXT,
    WIFI
}

enum class WifiSecurityType(val value: String) {
    WEP("WEP"),
    WPA("WPA"),
    WPA2("WPA2"),
    NOPASS("nopass");

    companion object {
        fun fromString(value: String): WifiSecurityType? {
            return entries.firstOrNull { it.value == value }
        }
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QRCodeGeneratorTheme {
                QRCodeGeneratorScreen()
            }
        }
    }
}

@Composable
fun QRCodeGeneratorTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRCodeGeneratorScreen() {
    var qrCodeType by remember { mutableStateOf(QRCodeType.URL) }
    var inputText by remember { mutableStateOf("") }
    var ssid by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var securityType by remember { mutableStateOf(WifiSecurityType.WPA) }
    var isHidden by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf(Color.BLACK) }
    var backgroundColor by remember { mutableStateOf(Color.WHITE) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showSaveSuccess by remember { mutableStateOf(false) }
    var showSaveError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // Check permissions on launch
    LaunchedEffect(Unit) {
        // Initial permission check
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        Text(
            text = "QR Code Generator",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // QR Code Type Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FilterChip(
                selected = qrCodeType == QRCodeType.URL,
                onClick = { 
                    qrCodeType = QRCodeType.URL
                    clearInputs()
                },
                label = { Text("URL/Text") },
                leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) }
            )
            FilterChip(
                selected = qrCodeType == QRCodeType.TEXT,
                onClick = { 
                    qrCodeType = QRCodeType.TEXT
                    clearInputs()
                },
                label = { Text("Text") },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
            )
            FilterChip(
                selected = qrCodeType == QRCodeType.WIFI,
                onClick = { 
                    qrCodeType = QRCodeType.WIFI
                    clearInputs()
                },
                label = { Text("WiFi") },
                leadingIcon = { Icon(Icons.Default.Wifi, contentDescription = null) }
            )
        }

        // Divider
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 16.dp),
            color = MaterialTheme.colorScheme.outline
        )

        // Input Fields based on QR Code Type
        when (qrCodeType) {
            QRCodeType.URL, QRCodeType.TEXT -> {
                // URL/Text Input
                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        showError = false
                        qrBitmap = null
                    },
                    label = { Text(if (qrCodeType == QRCodeType.URL) "Enter URL" else "Enter Text") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    isError = showError,
                    singleLine = qrCodeType == QRCodeType.URL,
                    maxLines = if (qrCodeType == QRCodeType.TEXT) 3 else 1,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (qrCodeType == QRCodeType.URL) {
                            KeyboardType.Uri
                        } else {
                            KeyboardType.Text
                        },
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (inputText.isNotBlank()) {
                                qrBitmap = generateQRCode(inputText, selectedColor, backgroundColor)
                                showError = false
                            } else {
                                showError = true
                                errorMessage = "Please enter valid ${if (qrCodeType == QRCodeType.URL) "URL" else "text"}"
                            }
                        }
                    ),
                    colors = TextFieldDefaults.colors(
                        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                        errorTextColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                )
            }
            QRCodeType.WIFI -> {
                // WiFi Input Fields
                OutlinedTextField(
                    value = ssid,
                    onValueChange = {
                        ssid = it
                        showError = false
                        qrBitmap = null
                    },
                    label = { Text("Network Name (SSID)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    isError = showError && ssid.isBlank(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    leadingIcon = { Icon(Icons.Default.Wifi, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                        errorTextColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        showError = false
                        qrBitmap = null
                    },
                    label = { Text("Password") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                        errorTextColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                )

                // Security Type Dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    value = securityType,
                    onExpandedChange = { expanded = it },
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    label = { Text("Security Type") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    leadingIcon = { Icon(Icons.Default.Security, contentDescription = null) }
                ) {
                    WifiSecurityType.values().forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.name) },
                            onClick = {
                                securityType = type
                                expanded = false
                                qrBitmap = null
                            }
                        )
                    }
                }

                // Hidden Network Checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isHidden,
                        onCheckedChange = { 
                            isHidden = it
                            qrBitmap = null
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hidden Network",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (showError && errorMessage.isNotBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Color Selection
        Text(
            text = "QR Code Color",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                Pair("Black", Color.BLACK),
                Pair("Blue", Color(0xFF2196F3)),
                Pair("Red", Color(0xFFF44336)),
                Pair("Green", Color(0xFF4CAF50))
            ).forEach { (name, color) ->
                ColorButton(
                    color = color,
                    selected = selectedColor == color,
                    onClick = { selectedColor = color }
                )
            }
        }

        // Generate Button
        Button(
            onClick = {
                when (qrCodeType) {
                    QRCodeType.URL, QRCodeType.TEXT -> {
                        if (inputText.isNotBlank()) {
                            qrBitmap = generateQRCode(inputText, selectedColor, backgroundColor)
                            showError = false
                        } else {
                            showError = true
                            errorMessage = "Please enter valid ${if (qrCodeType == QRCodeType.URL) "URL" else "text"}"
                        }
                    }
                    QRCodeType.WIFI -> {
                        if (ssid.isNotBlank()) {
                            qrBitmap = generateWifiQRCode(ssid, password, securityType, isHidden, selectedColor, backgroundColor)
                            showError = false
                        } else {
                            showError = true
                            errorMessage = "Please enter a network name"
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = canGenerate(qrCodeType, inputText, ssid),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Generate QR Code",
                style = MaterialTheme.typography.titleMedium
            )
        }

        // QR Code Preview
        qrBitmap?.let { bitmap ->
            Spacer(modifier = Modifier.height(32.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Generated QR Code",
                        modifier = Modifier.size(250.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val content = when (qrCodeType) {
                                QRCodeType.URL, QRCodeType.TEXT -> inputText
                                QRCodeType.WIFI -> "WiFi: $ssid"
                            }
                            val success = saveQRCode(context, bitmap, content)
                            if (success) {
                                showSaveSuccess = true
                                showSaveError = null
                            } else {
                                showSaveSuccess = false
                                showSaveError = "Failed to save QR code"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Save to Gallery")
                    }
                }
            }
        }

        // Success/Error Messages
        if (showSaveSuccess) {
            Snackbar(
                modifier = Modifier.padding(16.dp),
                action = {
                    TextButton(onClick = { showSaveSuccess = false }) {
                        Text("Dismiss")
                    }
                }
            ) {
                Text("QR Code saved to gallery!")
            }
        }

        showSaveError?.let { error ->
            Snackbar(
                modifier = Modifier.padding(16.dp),
                action = {
                    TextButton(onClick = { showSaveError = null }) {
                        Text("Dismiss")
                    }
                }
            ) {
                Text(error)
            }
        }
    }
}

@Composable
fun ColorButton(color: Color, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.WHITE
        )
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color.WHITE, RoundedCornerShape(50))
            )
        }
    }
}

fun canGenerate(type: QRCodeType, inputText: String, ssid: String): Boolean {
    return when (type) {
        QRCodeType.URL, QRCodeType.TEXT -> inputText.isNotBlank()
        QRCodeType.WIFI -> ssid.isNotBlank()
    }
}

fun clearInputs() {
    // Helper function to clear input state when switching types
}

fun generateQRCode(text: String, foregroundColor: Color, backgroundColor: Color): Bitmap? {
    return try {
        val writer = MultiFormatWriter()
        val hints: Map<EncodeHintType, Any> = EnumMap(EncodeHintType::class.java)
        hints[EncodeHintType.MARGIN] = 1

        val bitMatrix: BitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512, hints)
        val width = bitMatrix.width
        val height = bitMatrix.height

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixelColor = if (bitMatrix[x, y]) {
                    foregroundColor
                } else {
                    backgroundColor
                }
                bitmap.setPixel(x, y, pixelColor.toArgb())
            }
        }
        bitmap
    } catch (e: WriterException) {
        null
    }
}

fun generateWifiQRCode(ssid: String, password: String, securityType: WifiSecurityType, isHidden: Boolean, foregroundColor: Color, backgroundColor: Color): Bitmap? {
    val wifiString = buildString {
        append("WIFI:S:")
        append(ssid)
        append(";T:")
        append(securityType.value)
        append(";P:")
        append(password)
        if (isHidden) {
            append(";H:true")
        }
        append(";;")
    }
    return generateQRCode(wifiString, foregroundColor, backgroundColor)
}

fun saveQRCode(context: Context, bitmap: Bitmap, content: String): Boolean {
    return try {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val sanitizedContent = content.take(50).replace("[^a-zA-Z0-9]".toRegex(), "_")
        val filename = "QRCode_${sanitizedContent}_${timestamp}.png"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ (API 29+) - Use MediaStore
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                put(MediaStore.Images.Media.IS_PENDING, true)
            }

            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { imageUri ->
                resolver.openOutputStream(imageUri).use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }

                // Clear IS_PENDING flag
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, false)
                resolver.update(imageUri, contentValues, null, null)
            } != null
        } else {
            // Android 9 and below - Use File API
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val imageFile = File(picturesDir, filename)

            FileOutputStream(imageFile).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            }

            // Notify MediaScanner
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DATA, imageFile.absolutePath)
            }
            context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            ) != null
        }
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}
