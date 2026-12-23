package fr.gemsofrod.encyclopedie.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.data.CertificateInfo
import fr.gemsofrod.encyclopedie.data.CertificatePdfGenerator
import fr.gemsofrod.encyclopedie.data.GemsRepository
import fr.gemsofrod.encyclopedie.ui.components.GemTopBar
import fr.gemsofrod.encyclopedie.ui.components.WholeWordText
import fr.gemsofrod.encyclopedie.ui.localized
import fr.gemsofrod.encyclopedie.ui.shareGeneratedFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CertificateScreen(gemId: String, onBackClick: () -> Unit) {
    val gem = GemsRepository.byId(gemId)?.localized()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val prefs = remember { context.getSharedPreferences("certificate_prefs", Context.MODE_PRIVATE) }
    var emetteur by rememberSaveable { mutableStateOf(prefs.getString(PREF_EMETTEUR, "") ?: "") }
    val exportChooserTitle = stringResource(R.string.certificate_export_chooser)
    var photoUri by remember(gemId) { mutableStateOf<Uri?>(null) }
    var photoBitmap by remember(gemId) { mutableStateOf<Bitmap?>(null) }
    var dimensions by remember(gemId) { mutableStateOf("") }
    var poids by remember(gemId) { mutableStateOf("") }
    var origine by remember(gemId) { mutableStateOf("") }
    var traitement by remember(gemId) { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> photoUri = uri }

    LaunchedEffect(photoUri) {
        val uri = photoUri
        photoBitmap = if (uri == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching { decodeSampledBitmap(context, uri) }.getOrNull()
            }
        }
    }

    Scaffold(
        topBar = {
            GemTopBar(title = stringResource(R.string.certificate_title), onBackClick = onBackClick)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (gem == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column {
                WholeWordText(
                    text = gem.nom,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.certificate_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PhotoPickerBox(
                bitmap = photoBitmap,
                onPickClick = { photoPicker.launch("image/*") }
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CertificateField(
                        label = stringResource(R.string.certificate_field_emitter_label),
                        placeholder = stringResource(R.string.certificate_field_emitter_placeholder),
                        value = emetteur,
                        onValueChange = { emetteur = it }
                    )
                    CertificateField(
                        label = stringResource(R.string.certificate_field_dimensions_label),
                        placeholder = stringResource(R.string.certificate_field_dimensions_placeholder),
                        value = dimensions,
                        onValueChange = { dimensions = it }
                    )
                    CertificateField(
                        label = stringResource(R.string.certificate_field_weight_label),
                        placeholder = stringResource(R.string.certificate_field_weight_placeholder),
                        value = poids,
                        onValueChange = { poids = it }
                    )
                    CertificateField(
                        label = stringResource(R.string.certificate_field_origin_label),
                        placeholder = stringResource(R.string.certificate_field_origin_placeholder),
                        value = origine,
                        onValueChange = { origine = it }
                    )
                    CertificateField(
                        label = stringResource(R.string.certificate_field_treatment_label),
                        placeholder = stringResource(R.string.certificate_field_treatment_placeholder),
                        value = traitement,
                        onValueChange = { traitement = it }
                    )
                }
            }

            Button(
                onClick = {
                    if (isGenerating) return@Button
                    isGenerating = true
                    prefs.edit().putString(PREF_EMETTEUR, emetteur).apply()
                    scope.launch {
                        context.shareGeneratedFile("application/pdf", exportChooserTitle) {
                            CertificatePdfGenerator.generate(
                                context = context,
                                gem = gem,
                                photo = photoBitmap,
                                info = CertificateInfo(
                                    emetteur = emetteur,
                                    dimensions = dimensions,
                                    poids = poids,
                                    origine = origine,
                                    traitement = traitement
                                )
                            )
                        }
                        isGenerating = false
                    }
                },
                enabled = !isGenerating,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        Icons.Filled.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(stringResource(R.string.certificate_generate_button))
                }
            }
        }
    }
}

@Composable
private fun PhotoPickerBox(bitmap: Bitmap?, onPickClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onPickClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.cd_certificate_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Filled.AddAPhoto,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.certificate_photo_picker_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private const val PREF_EMETTEUR = "emetteur"
private const val MAX_PHOTO_DIMENSION = 1600

/**
 * Décode l'image sélectionnée par l'utilisateur en la sous-échantillonnant
 * (les photos prises directement avec l'appareil photo peuvent dépasser
 * 4000px de large et provoquer un OutOfMemoryError si décodées telles
 * quelles) et corrige l'orientation EXIF pour éviter une photo affichée de
 * travers.
 */
private fun decodeSampledBitmap(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    val width = bounds.outWidth
    val height = bounds.outHeight
    if (width <= 0 || height <= 0) return null

    var sampleSize = 1
    while (width / sampleSize > MAX_PHOTO_DIMENSION || height / sampleSize > MAX_PHOTO_DIMENSION) {
        sampleSize *= 2
    }

    val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val bitmap = resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
    } ?: return null

    val orientation = runCatching {
        resolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }
    }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

    val rotationDegrees = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }
    if (rotationDegrees == 0) return bitmap

    val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
    val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    if (rotated !== bitmap) bitmap.recycle()
    return rotated
}

@Composable
private fun CertificateField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
