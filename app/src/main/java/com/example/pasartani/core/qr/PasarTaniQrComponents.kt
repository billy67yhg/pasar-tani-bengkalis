package com.example.pasartani.core.qr

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.EnumMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Hasil Validasi Payload QR Pasar Tani Bengkalis
 */
sealed class QrParseResult {
    data class Valid(
        val pin: String,
        val orderId: String,
        val orderNumber: String,
        val trackingNumber: String
    ) : QrParseResult()

    data class WrongOrder(
        val scannedOrderNumber: String
    ) : QrParseResult()

    data class Invalid(
        val message: String
    ) : QrParseResult()
}

/**
 * Codec Pembuat & Pembaca Payload Tiket QR Resmi Pasar Tani Bengkalis
 */
object PasarTaniQrCodec {
    private const val PREFIX = "PTB_QR_V1"

    fun buildPayload(
        orderId: String,
        orderNumber: String,
        trackingNumber: String,
        pickupPin: String
    ): String {
        return "$PREFIX|${orderId.trim()}|${orderNumber.trim()}|${trackingNumber.trim()}|${pickupPin.trim()}"
    }

    fun parsePayload(rawText: String, expectedOrderId: String = ""): QrParseResult {
        val clean = rawText.trim()
        if (clean.startsWith("$PREFIX|")) {
            val parts = clean.split("|")
            if (parts.size >= 5) {
                val scannedOrderId = parts[1].trim()
                val scannedOrderNo = parts[2].trim()
                val scannedTracking = parts[3].trim()
                val scannedPin = parts[4].trim()

                if (expectedOrderId.isNotBlank() && scannedOrderId.isNotBlank() && scannedOrderId != expectedOrderId) {
                    return QrParseResult.WrongOrder(scannedOrderNo.ifBlank { scannedOrderId })
                }
                if (scannedPin.length == 6 && scannedPin.all { it.isDigit() }) {
                    return QrParseResult.Valid(
                        pin = scannedPin,
                        orderId = scannedOrderId,
                        orderNumber = scannedOrderNo,
                        trackingNumber = scannedTracking
                    )
                }
            }
            return QrParseResult.Invalid("Format Tiket QR rusak atau PIN tidak lengkap.")
        }

        // Fallback jika QR hanya berisi 6 digit PIN murni
        if (clean.length == 6 && clean.all { it.isDigit() }) {
            return QrParseResult.Valid(
                pin = clean,
                orderId = expectedOrderId,
                orderNumber = "",
                trackingNumber = ""
            )
        }

        return QrParseResult.Invalid("QR Code bukan tiket resmi Pasar Tani Bengkalis.")
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
                put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M)
                put(EncodeHintType.MARGIN, 1)
            }
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            val black = android.graphics.Color.BLACK
            val white = android.graphics.Color.WHITE

            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) black else white
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun decodeQrFromBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return null

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        val source = RGBLuminanceSource(width, height, pixels)

        val reader = createQrReader()
        try {
            return reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
        } catch (_: Exception) {
            reader.reset()
        }

        return try {
            reader.decodeWithState(BinaryBitmap(GlobalHistogramBinarizer(source))).text
        } catch (_: Exception) {
            null
        } finally {
            reader.reset()
        }
    }

    fun decodeQrFromUri(context: Context, uri: Uri): String? {
        return try {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            var sampleSize = 1
            val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
            while (maxDim / sampleSize > 1200) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return null

            val result = decodeQrFromBitmap(bitmap)
            bitmap.recycle()
            result
        } catch (_: Exception) {
            null
        }
    }

    internal fun createQrReader(): MultiFormatReader {
        val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply {
            put(DecodeHintType.POSSIBLE_FORMATS, listOf(BarcodeFormat.QR_CODE))
            put(DecodeHintType.TRY_HARDER, true)
            put(DecodeHintType.CHARACTER_SET, "UTF-8")
        }
        return MultiFormatReader().apply { setHints(hints) }
    }
}

/**
 * Komponen Gambar QR Code Asli (ISO/IEC 18004 via ZXing)
 */
@Composable
fun RealQrCodeView(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 170.dp,
    borderColor: Color = Color(0xFF0F766E)
) {
    var qrBitmap by remember(payload) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(payload) {
        qrBitmap = withContext(Dispatchers.Default) {
            PasarTaniQrCodec.generateQrBitmap(payload, sizePx = 512)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(2.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        val bmp = qrBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "QR Code Tiket Resmi Pasar Tani",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularProgressIndicator(
                color = borderColor,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

/**
 * Modal Kamera Pemindai QR Code Real-Time (CameraX + ZXing + Pilihan Gambar Galeri)
 */
@Composable
fun LiveQrScannerDialog(
    orderTitle: String,
    accentColor: Color = Color(0xFF15803D),
    onQrDecoded: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isTorchOn by remember { mutableStateOf(false) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var galleryError by remember { mutableStateOf<String?>(null) }
    val hasScannedLock = remember { AtomicBoolean(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            galleryError = null
            coroutineScope.launch {
                val decoded = withContext(Dispatchers.Default) {
                    PasarTaniQrCodec.decodeQrFromUri(context, uri)
                }
                if (decoded != null) {
                    if (hasScannedLock.compareAndSet(false, true)) {
                        onQrDecoded(decoded)
                    }
                } else {
                    galleryError = "Tidak ditemukan QR Code yang terbaca pada gambar tersebut."
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Scanner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pemindai QR Serah Terima",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = orderTitle,
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (hasCameraPermission && activeCamera?.cameraInfo?.hasFlashUnit() == true) {
                            IconButton(
                                onClick = {
                                    val nextTorch = !isTorchOn
                                    isTorchOn = nextTorch
                                    activeCamera?.cameraControl?.enableTorch(nextTorch)
                                }
                            ) {
                                Icon(
                                    imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                    contentDescription = "Senter",
                                    tint = if (isTorchOn) Color(0xFFFACC15) else Color.White
                                )
                            }
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Area Viewfinder Kamera
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

                        DisposableEffect(lifecycleOwner) {
                            onDispose {
                                try {
                                    ProcessCameraProvider.getInstance(context).get().unbindAll()
                                } catch (_: Exception) {}
                                analysisExecutor.shutdown()
                            }
                        }

                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx).apply {
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                }

                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    try {
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }

                                        val qrAnalyzer = ZxingQrImageAnalyzer { scannedText ->
                                            if (hasScannedLock.compareAndSet(false, true)) {
                                                previewView.post {
                                                    onQrDecoded(scannedText)
                                                }
                                            }
                                        }

                                        val imageAnalysis = ImageAnalysis.Builder()
                                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                            .build()
                                            .also {
                                                it.setAnalyzer(analysisExecutor, qrAnalyzer)
                                            }

                                        cameraProvider.unbindAll()
                                        activeCamera = cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_BACK_CAMERA,
                                            preview,
                                            imageAnalysis
                                        )
                                    } catch (_: Exception) {}
                                }, ContextCompat.getMainExecutor(ctx))

                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Bingkai Bidik Sudut Hijau (Targeting Reticle)
                        Canvas(modifier = Modifier.size(200.dp)) {
                            val stroke = 4.dp.toPx()
                            val corner = 32.dp.toPx()
                            val w = size.width
                            val h = size.height
                            val col = Color(0xFF4ADE80)

                            // Kiri Atas
                            drawLine(col, Offset(0f, 0f), Offset(corner, 0f), stroke)
                            drawLine(col, Offset(0f, 0f), Offset(0f, corner), stroke)
                            // Kanan Atas
                            drawLine(col, Offset(w - corner, 0f), Offset(w, 0f), stroke)
                            drawLine(col, Offset(w, 0f), Offset(w, corner), stroke)
                            // Kiri Bawah
                            drawLine(col, Offset(0f, h - corner), Offset(0f, h), stroke)
                            drawLine(col, Offset(0f, h), Offset(corner, h), stroke)
                            // Kanan Bawah
                            drawLine(col, Offset(w - corner, h), Offset(w, h), stroke)
                            drawLine(col, Offset(w, h - corner), Offset(w, h), stroke)
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                                }
                            }
                            Text(
                                text = "Izin kamera diperlukan untuk memindai QR Code tiket pengemudi secara langsung.",
                                fontSize = 12.sp,
                                color = Color(0xFFCBD5E1),
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Izinkan Akses Kamera", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                Text(
                    text = "Arahkan kamera ke Tiket QR di ponsel Pengemudi / Distributor, atau pindai dari tangkapan layar (screenshot).",
                    fontSize = 11.sp,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )

                if (galleryError != null) {
                    Text(
                        text = galleryError ?: "",
                        fontSize = 11.sp,
                        color = Color(0xFFF87171),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                // Tombol Alternatif Pindai Gambar QR dari Galeri / Screenshot (Praktis untuk uji 1 HP!)
                Button(
                    onClick = { galleryPickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pindai Gambar QR dari Galeri / Screenshot",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * ImageAnalysis.Analyzer khusus membaca frame YUV_420_888 CameraX secara aman dari rowStride padding
 */
private class ZxingQrImageAnalyzer(
    private val onQrFound: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val reader = PasarTaniQrCodec.createQrReader()
    private var yDataBuffer = ByteArray(0)

    override fun analyze(image: ImageProxy) {
        try {
            val planes = image.planes
            if (planes.isEmpty()) return

            val yPlane = planes[0]
            val yBuffer = yPlane.buffer
            val rowStride = yPlane.rowStride
            val pixelStride = yPlane.pixelStride
            val width = image.width
            val height = image.height

            val neededSize = width * height
            if (yDataBuffer.size != neededSize) {
                yDataBuffer = ByteArray(neededSize)
            }

            yBuffer.rewind()
            if (rowStride == width && pixelStride == 1) {
                yBuffer.get(yDataBuffer, 0, neededSize)
            } else {
                val rowTemp = ByteArray(rowStride)
                for (y in 0 until height) {
                    val rowStart = y * rowStride
                    if (rowStart >= yBuffer.limit()) break
                    yBuffer.position(rowStart)
                    val bytesToRead = minOf(rowStride, yBuffer.remaining())
                    yBuffer.get(rowTemp, 0, bytesToRead)
                    if (pixelStride == 1) {
                        System.arraycopy(rowTemp, 0, yDataBuffer, y * width, minOf(width, bytesToRead))
                    } else {
                        val destOffset = y * width
                        for (x in 0 until width) {
                            val srcIdx = x * pixelStride
                            if (srcIdx < bytesToRead) {
                                yDataBuffer[destOffset + x] = rowTemp[srcIdx]
                            }
                        }
                    }
                }
            }

            // Fokus pada 80% area tengah frame untuk kecepatan decode maksimal
            val cropW = (width * 0.8f).toInt()
            val cropH = (height * 0.8f).toInt()
            val left = (width - cropW) / 2
            val top = (height - cropH) / 2

            val source = PlanarYUVLuminanceSource(
                yDataBuffer,
                width,
                height,
                left,
                top,
                cropW,
                cropH,
                false
            )

            val result = try {
                reader.decodeWithState(BinaryBitmap(HybridBinarizer(source)))
            } catch (_: Exception) {
                reader.reset()
                null
            }

            if (result != null && result.text.isNotBlank()) {
                onQrFound(result.text)
            }
        } catch (_: Exception) {
            reader.reset()
        } finally {
            image.close()
        }
    }
}
