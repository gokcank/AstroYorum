package com.gokcank.astroyorum.ui.birthchart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gokcank.astroyorum.data.BirthChartData
import com.gokcank.astroyorum.data.UserProfile
import com.gokcank.astroyorum.data.ZodiacDatabase
import com.gokcank.astroyorum.data.calculateZodiacId
import com.gokcank.astroyorum.theme.*
import com.gokcank.astroyorum.ui.components.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material3.MaterialTheme

@Composable
fun BirthChartScreen(
    userProfile: UserProfile,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    // Basit doğum haritası hesaplama (gerçek uygulamada Swiss Ephemeris kullanılır)
    val chartData = remember(userProfile) { calculateSimpleChart(userProfile) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background)))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = onBack,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Text(
                            text = "← Geri",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "🔯 Doğum Haritası",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${userProfile.name} · ${userProfile.birthDay}/${userProfile.birthMonth}/${userProfile.birthYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ─── Natal Chart SVG/Canvas ──────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                NatalChartCanvas(chartData = chartData)
            }
        }

        // ─── Üçlü Burç Özeti ─────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(
                    Triple("☀️", "Güneş", chartData.sunSign),
                    Triple("🌙", "Ay", chartData.moonSign),
                    Triple("⬆️", "Yükselen", chartData.risingSign)
                ).forEach { (emoji, label, signName) ->
                    AstroCard(
                        modifier = Modifier.weight(1f),
                        gradientColors = listOf(NebulaPurple.copy(0.2f), MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = emoji, fontSize = 24.sp)
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = ZodiacDatabase.signs.find { it.name == signName }?.emoji ?: "⭐",
                                fontSize = 20.sp
                            )
                            Text(
                                text = signName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // ─── Gezegen Konumları ───────────────────────────────────────────
        item {
            AstroCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SectionHeader("🪐 Gezegen Konumları", "Doğum anındaki pozisyonlar")
                Spacer(Modifier.height(12.dp))

                val planets = listOf(
                    Triple("☀️", "Güneş", chartData.sunSign),
                    Triple("🌙", "Ay", chartData.moonSign),
                    Triple("⬆️", "Yükselen", chartData.risingSign),
                    Triple("☿", "Merkür", chartData.mercury),
                    Triple("♀", "Venüs", chartData.venus),
                    Triple("♂", "Mars", chartData.mars),
                    Triple("♃", "Jüpiter", chartData.jupiter),
                    Triple("♄", "Satürn", chartData.saturn),
                    Triple("♅", "Uranüs", chartData.uranus),
                    Triple("♆", "Neptün", chartData.neptune),
                    Triple("♇", "Plüton", chartData.pluto)
                )

                planets.forEach { (symbol, name, sign) ->
                    val zodiac = ZodiacDatabase.signs.find { it.name == sign }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = symbol,
                            fontSize = 16.sp,
                            modifier = Modifier.width(28.dp),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = zodiac?.emoji ?: "⭐", fontSize = 14.sp)
                            Text(
                                text = sign,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (symbol != "♇") {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.4f))
                    }
                }
            }
        }

        // ─── Bilgi notu ───────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp)
            ) {
                Text(
                    text = "ℹ️ Bu harita basitleştirilmiş bir hesaplamadır. Kesin sonuçlar için doğum saati ve şehir bilgisi gereklidir. Eğlence amaçlıdır.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun NatalChartCanvas(chartData: BirthChartData) {
    val placements = remember(chartData) { buildChartPlacements(chartData) }
    val aspects = remember(placements) { computeChartAspects(placements) }
    val textMeasurer = rememberTextMeasurer()

    val outerStrokeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
    val innerRingColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
    val zodiacLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
    val planetLabelColor = MaterialTheme.colorScheme.onSurface
    val highlightSectorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val planetBadgeBg = MaterialTheme.colorScheme.surface
    val centerBgColor = MaterialTheme.colorScheme.surfaceVariant
    val trineColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
    val oppositionColor = loveAccentColor().copy(alpha = 0.65f)
    val squareColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    val majorPlanetTextColor = MaterialTheme.colorScheme.primary

    val chartSize = 310.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(chartSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            NebulaPurple.copy(0.16f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                )
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawNatalChart(
                    placements = placements,
                    aspects = aspects,
                    textMeasurer = textMeasurer,
                    outerStrokeColor = outerStrokeColor,
                    dividerColor = dividerColor,
                    innerRingColor = innerRingColor,
                    zodiacLabelColor = zodiacLabelColor,
                    planetLabelColor = planetLabelColor,
                    majorPlanetTextColor = majorPlanetTextColor,
                    highlightSectorColor = highlightSectorColor,
                    planetBadgeBg = planetBadgeBg,
                    centerBgColor = centerBgColor,
                    trineColor = trineColor,
                    oppositionColor = oppositionColor,
                    squareColor = squareColor
                )
            }

            // Merkez özeti
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val sunEmoji = ZodiacDatabase.signs.find { it.name == chartData.sunSign }?.emoji ?: "🌟"
                Text(text = sunEmoji, fontSize = 20.sp)
                Text(
                    text = chartData.sunSign,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Çember açıklaması
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = squareColor, label = "90° Kare")
            ChartLegendItem(color = trineColor, label = "120° Üçgen")
            ChartLegendItem(color = oppositionColor, label = "180° Karşıt")
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun DrawScope.drawNatalChart(
    placements: List<ChartPlanetPlacement>,
    aspects: List<ChartAspect>,
    textMeasurer: TextMeasurer,
    outerStrokeColor: Color,
    dividerColor: Color,
    innerRingColor: Color,
    zodiacLabelColor: Color,
    planetLabelColor: Color,
    majorPlanetTextColor: Color,
    highlightSectorColor: Color,
    planetBadgeBg: Color,
    centerBgColor: Color,
    trineColor: Color,
    oppositionColor: Color,
    squareColor: Color
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2f
    val outerRadius = maxRadius * 0.94f
    val zodiacInnerRadius = maxRadius * 0.72f
    val planetTrackOuter = maxRadius * 0.62f
    val planetTrackInner = maxRadius * 0.46f
    val aspectRadius = maxRadius * 0.36f
    val coreRadius = maxRadius * 0.19f

    val sectorAngle = 360f / 12f
    val risingSignIndex = placements.firstOrNull { it.isMajor && it.symbol == "ASC" }?.signIndex ?: 0
    val zodiacSigns = ZodiacDatabase.signs

    // Yükseleni sol ufka (180°) yerleştirip burçları saat yönünün tersine sırala
    fun signStartAngle(signIndex: Int): Float {
        val offsetFromRising = (signIndex - risingSignIndex + 12) % 12
        return 180f - (offsetFromRising * sectorAngle)
    }

    val sunSignIndex = placements.firstOrNull { it.symbol == "☉" }?.signIndex

    // 12 burç dilimi, sembolleri ve bölme çizgileri
    for (i in 0 until 12) {
        val startAngle = signStartAngle(i)
        val midAngleDeg = startAngle - sectorAngle / 2f
        val midAngleRad = Math.toRadians(midAngleDeg.toDouble())

        // Güneş burcu dilimini hafifçe vurgula
        if (i == sunSignIndex) {
            drawArc(
                color = highlightSectorColor,
                startAngle = startAngle - sectorAngle,
                sweepAngle = sectorAngle,
                useCenter = true,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2f, outerRadius * 2f)
            )
        }

        val lineRad = Math.toRadians(startAngle.toDouble())
        drawLine(
            color = dividerColor,
            start = Offset(
                center.x + (aspectRadius * cos(lineRad)).toFloat(),
                center.y + (aspectRadius * sin(lineRad)).toFloat()
            ),
            end = Offset(
                center.x + (outerRadius * cos(lineRad)).toFloat(),
                center.y + (outerRadius * sin(lineRad)).toFloat()
            ),
            strokeWidth = 1.dp.toPx()
        )

        val signSymbol = "${zodiacSigns.getOrNull(i)?.symbol ?: ""}\uFE0E"
        val symbolLayout = textMeasurer.measure(
            text = signSymbol,
            style = TextStyle(
                color = zodiacLabelColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        val zodiacLabelRadius = (outerRadius + zodiacInnerRadius) / 2f
        val labelX = center.x + (zodiacLabelRadius * cos(midAngleRad)).toFloat() - symbolLayout.size.width / 2f
        val labelY = center.y + (zodiacLabelRadius * sin(midAngleRad)).toFloat() - symbolLayout.size.height / 2f
        drawText(symbolLayout, topLeft = Offset(labelX, labelY))
    }

    // Daire halkaları
    drawCircle(color = outerStrokeColor, center = center, radius = outerRadius, style = Stroke(width = 1.5.dp.toPx()))
    drawCircle(color = dividerColor, center = center, radius = zodiacInnerRadius, style = Stroke(width = 1.2.dp.toPx()))
    drawCircle(color = innerRingColor, center = center, radius = aspectRadius, style = Stroke(width = 1.2.dp.toPx()))

    // Hesaplanan gezegen pozisyonlarını açılara çevir
    val positionedPlanets = placements.map { placement ->
        val startAngle = signStartAngle(placement.signIndex)
        val angleDeg = startAngle - (placement.slotFraction * sectorAngle)
        val angleRad = Math.toRadians(angleDeg.toDouble())
        val trackRadius = if (placement.radialTier == 0) planetTrackOuter else planetTrackInner
        val badgePos = Offset(
            center.x + (trackRadius * cos(angleRad)).toFloat(),
            center.y + (trackRadius * sin(angleRad)).toFloat()
        )
        val aspectAnchor = Offset(
            center.x + (aspectRadius * cos(angleRad)).toFloat(),
            center.y + (aspectRadius * sin(angleRad)).toFloat()
        )
        Triple(placement, badgePos, aspectAnchor)
    }
    val anchorBySymbol = positionedPlanets.associate { (p, _, anchor) -> p.symbol to anchor }

    // Açı (aspect) çizgileri
    val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
    aspects.forEach { aspect ->
        val from = anchorBySymbol[aspect.fromSymbol] ?: return@forEach
        val to = anchorBySymbol[aspect.toSymbol] ?: return@forEach
        val lineColor = when (aspect.type) {
            AspectType.OPPOSITION -> oppositionColor
            AspectType.TRINE -> trineColor
            AspectType.SQUARE -> squareColor
        }
        drawLine(
            color = lineColor,
            start = from,
            end = to,
            strokeWidth = 1.3.dp.toPx(),
            pathEffect = if (aspect.type == AspectType.SQUARE) dashedEffect else null
        )
    }

    // Merkez dolgu dairesi (açı çizgileri üstüne temiz arka plan)
    drawCircle(color = centerBgColor, center = center, radius = coreRadius)
    drawCircle(color = outerStrokeColor.copy(alpha = 0.5f), center = center, radius = coreRadius, style = Stroke(width = 1.dp.toPx()))

    // Gezegen rozetleri ve sembolleri
    positionedPlanets.forEach { (placement, badgePos, aspectAnchor) ->
        drawLine(
            color = dividerColor.copy(alpha = 0.35f),
            start = aspectAnchor,
            end = badgePos,
            strokeWidth = 0.8.dp.toPx()
        )

        val badgeRadius = if (placement.isMajor) 10.dp.toPx() else 8.dp.toPx()
        drawCircle(
            color = planetBadgeBg,
            center = badgePos,
            radius = badgeRadius
        )
        drawCircle(
            color = if (placement.isMajor) outerStrokeColor else innerRingColor,
            center = badgePos,
            radius = badgeRadius,
            style = Stroke(width = 1.dp.toPx())
        )

        val glyphText = if (placement.symbol == "ASC") placement.symbol else "${placement.symbol}\uFE0E"
        val textLayout = textMeasurer.measure(
            text = glyphText,
            style = TextStyle(
                color = if (placement.isMajor) majorPlanetTextColor else planetLabelColor,
                fontSize = if (placement.isMajor) 9.sp else 8.sp,
                fontWeight = if (placement.isMajor) FontWeight.Bold else FontWeight.Medium
            )
        )
        drawText(
            textLayoutResult = textLayout,
            topLeft = Offset(
                badgePos.x - textLayout.size.width / 2f,
                badgePos.y - textLayout.size.height / 2f
            )
        )
    }
}

enum class AspectType { OPPOSITION, TRINE, SQUARE }

data class ChartPlanetPlacement(
    val symbol: String,
    val signIndex: Int,
    val slotFraction: Float,
    val radialTier: Int,
    val isMajor: Boolean
)

data class ChartAspect(
    val fromSymbol: String,
    val toSymbol: String,
    val type: AspectType
)

/**
 * Maps all calculated natal bodies onto sign sectors, spreading collisions across slots and radial tiers.
 */
fun buildChartPlacements(chartData: BirthChartData): List<ChartPlanetPlacement> {
    val signIndexByName = ZodiacDatabase.signs.associate { it.name to it.id }
    val rawBodies = listOf(
        Triple("☉", chartData.sunSign, true),
        Triple("☽", chartData.moonSign, true),
        Triple("ASC", chartData.risingSign, true),
        Triple("☿", chartData.mercury, false),
        Triple("♀", chartData.venus, false),
        Triple("♂", chartData.mars, false),
        Triple("♃", chartData.jupiter, false),
        Triple("♄", chartData.saturn, false),
        Triple("♅", chartData.uranus, false),
        Triple("♆", chartData.neptune, false),
        Triple("♇", chartData.pluto, false)
    )

    val grouped = rawBodies.groupBy { (_, signName, _) ->
        signIndexByName[signName] ?: 0
    }

    return grouped.flatMap { (signIndex, bodiesInSign) ->
        val count = bodiesInSign.size
        bodiesInSign.mapIndexed { idx, (symbol, _, isMajor) ->
            val fraction = (idx + 1f) / (count + 1f)
            val tier = idx % 2
            ChartPlanetPlacement(
                symbol = symbol,
                signIndex = signIndex,
                slotFraction = fraction,
                radialTier = if (count > 2) tier else 0,
                isMajor = isMajor
            )
        }
    }
}

/**
 * Computes classic sign-based aspects (square, trine, opposition) among major lights and inner planets.
 */
fun computeChartAspects(placements: List<ChartPlanetPlacement>): List<ChartAspect> {
    val coreSymbols = setOf("☉", "☽", "ASC", "☿", "♀", "♂")
    val core = placements.filter { it.symbol in coreSymbols }
    val aspects = mutableListOf<ChartAspect>()

    for (i in core.indices) {
        for (j in i + 1 until core.size) {
            val a = core[i]
            val b = core[j]
            val rawDiff = abs(a.signIndex - b.signIndex)
            val signDistance = minOf(rawDiff, 12 - rawDiff)
            val type = when (signDistance) {
                6 -> AspectType.OPPOSITION
                4 -> AspectType.TRINE
                3 -> AspectType.SQUARE
                else -> null
            }
            if (type != null) {
                aspects.add(ChartAspect(fromSymbol = a.symbol, toSymbol = b.symbol, type = type))
            }
        }
    }
    return aspects
}

// Basitleştirilmiş doğum haritası hesaplama
fun calculateSimpleChart(profile: UserProfile): BirthChartData {
    return try {
        val signs = listOf("Koç", "Boğa", "İkizler", "Yengeç", "Aslan", "Başak",
            "Terazi", "Akrep", "Yay", "Oğlak", "Kova", "Balık")

        val safeDay = profile.birthDay.coerceIn(1, 31)
        val safeMonth = profile.birthMonth.coerceIn(1, 12)
        val sunId = calculateZodiacId(safeDay, safeMonth).coerceIn(0, 11)
        val birthHour = profile.birthHour.coerceAtLeast(0)
        val birthYear = profile.birthYear.coerceAtLeast(0)

        val moonId = (sunId + birthHour / 2) % 12
        val risingId = (sunId + birthHour / 2 + 3) % 12
        val mercuryId = (sunId + 1) % 12
        val venusId = (sunId + 2) % 12
        val marsId = (sunId + birthYear % 2 + 4) % 12
        val jupiterId = (sunId + birthYear % 12) % 12
        val saturnId = (sunId + birthYear % 8 + 3) % 12
        val uranusId = (sunId + 7) % 12
        val neptuneId = (sunId + 10) % 12
        val plutoId = (sunId + 5) % 12

        BirthChartData(
            sunSign = signs[sunId],
            moonSign = signs[moonId],
            risingSign = signs[risingId],
            mercury = signs[mercuryId],
            venus = signs[venusId],
            mars = signs[marsId],
            jupiter = signs[jupiterId],
            saturn = signs[saturnId],
            uranus = signs[uranusId],
            neptune = signs[neptuneId],
            pluto = signs[plutoId]
        )
    } catch (e: Exception) {
        // Hata durumunda varsayılan harita döndür
        BirthChartData(
            sunSign = "Koç", moonSign = "Koç", risingSign = "Koç",
            mercury = "Koç", venus = "Koç", mars = "Koç", jupiter = "Koç",
            saturn = "Koç", uranus = "Koç", neptune = "Koç", pluto = "Koç"
        )
    }
}

