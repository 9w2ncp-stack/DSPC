package com.smarttuning.dsp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Visual soundstage control. Coordinates are a directional preference only;
 * they are not physical cabin measurements and must not be written to DSP hardware.
 */
@Composable
fun SoundstageDragControl(
    focus: Offset,
    onFocusChange: (Offset) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF202A33))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("SMART SOUNDSTAGE DRAG", color = Color.White)
                Button(onClick = onReset) { Text("RESET") }
            }
            Text(
                "Seret titik fokus ke arah bunyi yang anda mahu. Ini pratonton arah, bukan ukuran akustik.",
                color = Color.LightGray
            )
            Canvas(
                Modifier.fillMaxWidth().height(230.dp).pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val x = (change.position.x / size.width).coerceIn(0.08f, 0.92f)
                        val y = (change.position.y / size.height).coerceIn(0.08f, 0.92f)
                        onFocusChange(Offset(x, y))
                    }
                }
            ) {
                val carW = size.width * 0.43f
                val carH = size.height * 0.88f
                val left = (size.width - carW) / 2f
                val top = (size.height - carH) / 2f
                drawRoundRect(
                    color = Color(0xFF8495A2),
                    topLeft = Offset(left, top),
                    size = Size(carW, carH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(54f, 54f),
                    style = Stroke(width = 3f)
                )
                drawRoundRect(
                    color = Color(0xFF344957),
                    topLeft = Offset(left + carW * .13f, top + carH * .15f),
                    size = Size(carW * .74f, carH * .25f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(22f, 22f)
                )
                drawRoundRect(
                    color = Color(0xFF344957),
                    topLeft = Offset(left + carW * .13f, top + carH * .59f),
                    size = Size(carW * .74f, carH * .24f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
                )
                val focusPoint = Offset(focus.x * size.width, focus.y * size.height)
                drawLine(Color(0xFF20B8E8), Offset(size.width / 2f, size.height / 2f), focusPoint, 3f)
                drawCircle(Color(0xFFFFC857), 18f, focusPoint)
                drawCircle(Color.White, 5f, focusPoint)
            }
            val horizontal = when {
                focus.x < 0.43f -> "KIRI"
                focus.x > 0.57f -> "KANAN"
                else -> "TENGAH"
            }
            val vertical = when {
                focus.y < 0.43f -> "HADAPAN"
                focus.y > 0.57f -> "BELAKANG"
                else -> "TENGAH"
            }
            Text("Fokus bunyi: $vertical • $horizontal", color = Color(0xFF42D6A4))
            Text(
                "Seretan hanya mengubah sasaran bunyi pada skrin. Nilai delay fizikal perlu dikalibrasi dan disahkan sebelum digunakan.",
                color = Color(0xFFFFC857)
            )
        }
    }
}

/** Conservative directional preview offsets; never represents calibrated DSP values. */
fun soundstagePreviewOffsets(focus: Offset): List<Float> {
    val horizontal = ((focus.x - 0.5f) * 2f).coerceIn(-1f, 1f)
    val vertical = ((focus.y - 0.5f) * 2f).coerceIn(-1f, 1f)
    val maxPreviewMs = 0.25f
    return listOf(
        (-horizontal - vertical).coerceIn(-1f, 1f) * maxPreviewMs,
        ( horizontal - vertical).coerceIn(-1f, 1f) * maxPreviewMs,
        (-horizontal + vertical).coerceIn(-1f, 1f) * maxPreviewMs,
        ( horizontal + vertical).coerceIn(-1f, 1f) * maxPreviewMs,
        (-horizontal + vertical).coerceIn(-1f, 1f) * maxPreviewMs,
        ( horizontal + vertical).coerceIn(-1f, 1f) * maxPreviewMs,
        (-horizontal + vertical).coerceIn(-1f, 1f) * maxPreviewMs,
        ( horizontal + vertical).coerceIn(-1f, 1f) * maxPreviewMs
    )
}
