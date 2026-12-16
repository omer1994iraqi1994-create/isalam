package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CityInfo
import com.example.domain.model.SupportedCities
import com.example.ui.theme.LocalFajrPalette

@Composable
fun DawnSkyScaffoldBackground(
    modifier: Modifier = Modifier,
    showDawnArtwork: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalFajrPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.skyTop, palette.skyMid, palette.skyBottom)
                )
            )
    ) {
        if (showDawnArtwork) {
            Image(
                painter = painterResource(id = R.drawable.img_fajr_dawn_sky),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (palette.isDark) 0.24f else 0.08f)
            )
        }

        // Subtle twinkling stars & Islamic geometric top halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                Triple(0.14f, 0.08f, 2.2f),
                Triple(0.28f, 0.14f, 1.7f),
                Triple(0.46f, 0.06f, 2.5f),
                Triple(0.74f, 0.11f, 2.0f),
                Triple(0.86f, 0.18f, 1.6f),
                Triple(0.62f, 0.20f, 1.8f),
                Triple(0.18f, 0.23f, 1.5f)
            )
            stars.forEachIndexed { index, (xFrac, yFrac, radius) ->
                val alphaFactor = if (index % 2 == 0) starPulse else (1.25f - starPulse).coerceIn(0.2f, 0.9f)
                drawCircle(
                    color = palette.goldAccent.copy(alpha = if (palette.isDark) alphaFactor * 0.65f else alphaFactor * 0.25f),
                    radius = radius.dp.toPx(),
                    center = Offset(size.width * xFrac, size.height * yFrac)
                )
            }

            // Delicate faint crescent arc halo at top corner
            val ringCenter = Offset(size.width * 0.85f, size.height * 0.09f)
            drawCircle(
                color = palette.goldAccent.copy(alpha = if (palette.isDark) 0.08f else 0.06f),
                radius = 96.dp.toPx(),
                center = ringCenter,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        content()
    }
}

@Composable
fun FajrGlassCard(
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalFajrPalette.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = palette.cardGlass),
        border = BorderStroke(
            width = if (highlightBorder) 1.5.dp else 1.dp,
            color = if (highlightBorder) palette.goldAccent.copy(alpha = 0.7f) else palette.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (palette.isDark) 0.dp else 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun IslamicCrescentEmblem(
    modifier: Modifier = Modifier,
    tint: Color = LocalFajrPalette.current.goldAccent
) {
    Canvas(modifier = modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(w * 0.12f, h * 0.1f, w * 0.86f, h * 0.88f))
        }
        drawCircle(color = tint, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.52f))
        drawCircle(
            color = Color(0xFF0A1426),
            radius = w * 0.30f,
            center = Offset(w * 0.40f, h * 0.46f)
        )
        drawCircle(color = tint, radius = w * 0.08f, center = Offset(w * 0.25f, h * 0.28f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    selectedCityName: String,
    isDetectingLocation: Boolean,
    onDetectLocation: () -> Unit,
    onSelectCity: (CityInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalFajrPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filteredCities = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            SupportedCities.allCities
        } else {
            SupportedCities.allCities.filter {
                it.nameAr.contains(q) || it.regionAr.contains(q) || it.countryAr.contains(q)
            }
        }
    }
    val iraqCities = filteredCities.filter { it.isIraq }
    val otherCities = filteredCities.filter { !it.isIraq }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "اختيار المدينة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.goldAccent
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            Button(
                onClick = {
                    onDetectLocation()
                    onDismiss()
                },
                enabled = !isDetectingLocation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("detect_gps_city_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.goldAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isDetectingLocation) "جارٍ تحديد الموقع..." else "تحديد موقعي تلقائياً (GPS)",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث عن مدينتك (الموصل، بغداد، أربيل...)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.goldAccent,
                    unfocusedBorderColor = palette.cardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (iraqCities.isNotEmpty()) {
                    item {
                        Text(
                            text = "مدن العراق",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.goldAccent,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(iraqCities, key = { it.id }) { city ->
                        CityRowItem(
                            city = city,
                            isSelected = city.nameAr == selectedCityName,
                            onClick = {
                                onSelectCity(city)
                                onDismiss()
                            }
                        )
                    }
                }

                if (otherCities.isNotEmpty()) {
                    item {
                        Text(
                            text = "مدن إسلامية وعربية",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.goldAccent,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(otherCities, key = { it.id }) { city ->
                        CityRowItem(
                            city = city,
                            isSelected = city.nameAr == selectedCityName,
                            onClick = {
                                onSelectCity(city)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CityRowItem(
    city: CityInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalFajrPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) palette.goldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) palette.goldAccent else palette.cardBorder.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(palette.goldSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = palette.goldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = city.nameAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${city.regionAr} — ${city.countryAr}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "محددة",
                    tint = palette.goldAccent
                )
            }
        }
    }
}
