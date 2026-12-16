package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AdhkarRepository
import com.example.domain.model.DhikrCategory
import com.example.domain.model.DhikrItem
import com.example.ui.components.FajrGlassCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalFajrPalette

@Composable
fun AdhkarScreen(modifier: Modifier = Modifier) {
    val palette = LocalFajrPalette.current
    var selectedCategory by remember { mutableStateOf<DhikrCategory?>(null) }
    val counts = remember { mutableStateMapOf<String, Int>() }

    val itemsToShow = remember(selectedCategory) {
        if (selectedCategory == null) AdhkarRepository.allItems
        else AdhkarRepository.allItems.filter { it.category == selectedCategory }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mosque_horizon),
                        contentDescription = "أذكار الاستيقاظ وصلاة الفجر",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC070F1E))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "أذكار الاستيقاظ والفجر",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "اضغط على الذكر لإتمام العد اليومي",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE5ECF8)
                            )
                        }
                        IconButton(
                            onClick = { counts.clear() }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "إعادة تعيين العداد",
                                tint = palette.goldAccent
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("الكل") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldAccent,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    items(DhikrCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.titleAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldAccent,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            items(itemsToShow, key = { it.id }) { dhikr ->
                val current = counts[dhikr.id] ?: 0
                DhikrCounterCard(
                    item = dhikr,
                    currentCount = current,
                    onTap = {
                        if (current < dhikr.targetCount) {
                            counts[dhikr.id] = current + 1
                        }
                    }
                )
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun DhikrCounterCard(
    item: DhikrItem,
    currentCount: Int,
    onTap: () -> Unit
) {
    val palette = LocalFajrPalette.current
    val completed = currentCount >= item.targetCount
    val progress = (currentCount.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f)

    FajrGlassCard(
        highlightBorder = completed,
        modifier = Modifier.clickable(onClick = onTap)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.goldSoft
            ) {
                Text(
                    text = item.category.titleAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.goldAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (completed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = palette.success,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "$currentCount / ${item.targetCount}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (completed) palette.success else palette.goldAccent
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = item.textAr,
            fontFamily = AmiriFontFamily,
            fontSize = 21.sp,
            lineHeight = 33.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = item.referenceAr,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = if (completed) palette.success else palette.goldAccent,
            trackColor = palette.cardBorder.copy(alpha = 0.4f)
        )
    }
}
